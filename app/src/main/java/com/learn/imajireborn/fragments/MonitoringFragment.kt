package com.learn.imajireborn.fragments

import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.view.*
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.learn.imajireborn.R
import com.learn.imajireborn.connect.RetrofitClient
import com.learn.imajireborn.models.TemplateGambar
import com.learn.imajireborn.models.TemplateUploadRequest
import com.learn.imajireborn.ui.TemplateAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.*

class MonitoringFragment : Fragment() {

    private lateinit var adapter: TemplateAdapter
    private val templateList = mutableListOf<TemplateGambar>()
    private var selectedImageUri: Uri? = null

    private lateinit var progressBar: ProgressBar
    private lateinit var rvTemplates: RecyclerView
    private lateinit var btnUpload: Button
    private lateinit var rootLayout: View

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        selectedImageUri = uri
        // Auto update preview image if already inflated
        previewImageView?.setImageURI(uri)
    }

    private var previewImageView: ImageView? = null // untuk preview saat dialog muncul

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = inflater.inflate(R.layout.fragment_monitoring, container, false)
        rootLayout = view
        progressBar = view.findViewById(R.id.progressBar)
        rvTemplates = view.findViewById(R.id.rvTemplates)
        btnUpload = view.findViewById(R.id.btnUploadTemplate)

        setupRecyclerView()
        setupUploadButton()
        fetchTemplates()
        return view
    }

    private fun setupRecyclerView() {
        adapter = TemplateAdapter(templateList) {}
        rvTemplates.layoutManager = LinearLayoutManager(requireContext())
        rvTemplates.adapter = adapter
    }

    private fun setupUploadButton() {
        btnUpload.setOnClickListener {
            showUploadDialog()
        }
    }

    private fun showUploadDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_upload_template, null)
        val etNama = dialogView.findViewById<EditText>(R.id.etNamaTemplate)
        val etDeskripsi = dialogView.findViewById<EditText>(R.id.etDeskripsi)
        val btnPilihGambar = dialogView.findViewById<Button>(R.id.btnPilihGambar)
        val ivPreview = dialogView.findViewById<ImageView>(R.id.ivPreviewImage)
        previewImageView = ivPreview

        selectedImageUri = null
        ivPreview.setImageDrawable(null)

        btnPilihGambar.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setTitle("Upload Template Baru")
            .setPositiveButton("Upload", null)
            .setNegativeButton("Batal", null)
            .create()

        dialog.setOnShowListener {
            val button = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            button.setOnClickListener {
                val nama = etNama.text.toString().trim()
                val deskripsi = etDeskripsi.text.toString().trim()

                when {
                    nama.length < 3 -> etNama.error = "Nama terlalu pendek"
                    deskripsi.length < 5 -> etDeskripsi.error = "Deskripsi terlalu singkat"
                    selectedImageUri == null -> Snackbar.make(rootLayout, "Pilih gambar terlebih dahulu", Snackbar.LENGTH_SHORT).show()
                    else -> {
                        dialog.dismiss()
                        uploadTemplate(nama, deskripsi, selectedImageUri!!, "umum")
                    }
                }
            }
        }

        dialog.show()
    }

    private fun uploadTemplate(nama: String, deskripsi: String, imageUri: Uri, kategori: String) {
        showLoading(true)
        lifecycleScope.launch {
            try {
                val inputStream = requireContext().contentResolver.openInputStream(imageUri)
                val bytes = inputStream?.readBytes() ?: throw Exception("Gagal membaca gambar")
                val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                val fileName = "template_${UUID.randomUUID()}.jpg"

                val request = TemplateUploadRequest(
                    fileBase64 = base64,
                    fileName = fileName,
                    templateName = nama,
                    category = kategori,
                    step = 0, // bisa diubah jadi input jika mau multi-step
                    description = deskripsi
                )

                val response = RetrofitClient.api.uploadTemplate(request)

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        val imageUrl = "https://egjrnxyyzfebtsijkgzy.supabase.co/storage/v1/object/public/template_images/$fileName"
                        val template = TemplateGambar(
                            nama_template = nama,
                            deskripsi = deskripsi,
                            file_template = imageUrl
                        )
                        val saveResult = RetrofitClient.api.createTemplate(template)

                        if (saveResult.isSuccessful) {
                            Snackbar.make(rootLayout, "Template berhasil di-upload", Snackbar.LENGTH_LONG).show()
                            fetchTemplates()
                        } else {
                            Snackbar.make(rootLayout, "Gagal simpan metadata: ${saveResult.message()}", Snackbar.LENGTH_LONG).show()
                        }
                    } else {
                        Snackbar.make(rootLayout, "Gagal upload: ${response.errorBody()?.string()}", Snackbar.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Snackbar.make(rootLayout, "Error: ${e.localizedMessage}", Snackbar.LENGTH_LONG).show()
                }
            } finally {
                withContext(Dispatchers.Main) {
                    showLoading(false)
                }
            }
        }
    }

    private fun fetchTemplates() {
        showLoading(true)
        lifecycleScope.launch {
            try {
                val templates = RetrofitClient.api.getTemplates()
                templateList.clear()
                templateList.addAll(templates)
                withContext(Dispatchers.Main) {
                    adapter.notifyDataSetChanged()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Snackbar.make(rootLayout, "Gagal memuat template", Snackbar.LENGTH_SHORT).show()
            } finally {
                showLoading(false)
            }
        }
    }

    private fun showLoading(state: Boolean) {
        progressBar.isVisible = state
        rvTemplates.isVisible = !state
        btnUpload.isEnabled = !state
    }
}
