package com.learn.imajireborn.fragments

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.learn.imajireborn.R
import com.learn.imajireborn.connect.RetrofitClient
import com.learn.imajireborn.models.TemplateGambar
import com.learn.imajireborn.models.TemplateUploadRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.*

class UploadTemplateFragment : Fragment() {

    private lateinit var imagePreview: ImageView
    private lateinit var inputNama: EditText
    private lateinit var inputDeskripsi: EditText
    private lateinit var inputKategori: EditText
    private lateinit var btnPilihGambar: Button
    private lateinit var btnUpload: Button

    private var selectedImageUri: Uri? = null
    private val PICK_IMAGE_REQUEST = 1001

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_upload_template, container, false)

        imagePreview = view.findViewById(R.id.imagePreview)
        inputNama = view.findViewById(R.id.inputNama)               // ✅ FIXED
        inputDeskripsi = view.findViewById(R.id.inputDeskripsi)
        inputKategori = view.findViewById(R.id.inputKategori)
        btnPilihGambar = view.findViewById(R.id.btnPilihGambar)
        btnUpload = view.findViewById(R.id.btnUpload)

        btnPilihGambar.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "image/*"
            startActivityForResult(intent, PICK_IMAGE_REQUEST)
        }

        btnUpload.setOnClickListener {
            val nama = inputNama.text.toString().trim()
            val deskripsi = inputDeskripsi.text.toString().trim()
            val kategori = inputKategori.text.toString().trim()

            if (selectedImageUri != null && nama.isNotEmpty() && deskripsi.isNotEmpty() && kategori.isNotEmpty()) {
                uploadTemplate(nama, deskripsi, kategori, selectedImageUri!!)
            } else {
                Toast.makeText(context, "Lengkapi semua data", Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK) {
            selectedImageUri = data?.data
            imagePreview.setImageURI(selectedImageUri)
        }
    }

    private fun uploadTemplate(nama: String, deskripsi: String, kategori: String, imageUri: Uri) {
        lifecycleScope.launch {
            try {
                val inputStream = requireContext().contentResolver.openInputStream(imageUri)
                val bytes = inputStream?.readBytes() ?: return@launch
                val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                val fileName = "template_${UUID.randomUUID()}.jpg"

                val request = TemplateUploadRequest(
                    fileBase64 = base64,
                    fileName = fileName,
                    templateName = nama,
                    category = kategori,
                    step = 0,
                    description = deskripsi
                )

                val response = RetrofitClient.api.uploadTemplate(request)

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        val imageUrl =
                            "https://egjrnxyyzfebtsijkgzy.supabase.co/storage/v1/object/public/template_images/$fileName"
                        val template = TemplateGambar(
                            nama_template = nama,
                            deskripsi = deskripsi,
                            file_template = imageUrl
                        )
                        RetrofitClient.api.createTemplate(template)
                        Toast.makeText(requireContext(), "Template berhasil diupload", Toast.LENGTH_SHORT).show()
                        requireActivity().onBackPressed() // Kembali ke monitoring
                    } else {
                        Toast.makeText(requireContext(), "Upload gagal: ${response.errorBody()?.string()}", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
