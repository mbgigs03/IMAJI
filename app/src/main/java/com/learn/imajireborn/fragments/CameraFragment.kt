package com.learn.imajireborn.fragments

import android.annotation.SuppressLint
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.*
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.google.ar.core.HitResult
import com.google.ar.core.TrackingState
import com.google.ar.sceneform.AnchorNode
import com.google.ar.sceneform.math.Vector3
import com.google.ar.sceneform.rendering.MaterialFactory
import com.google.ar.sceneform.rendering.ShapeFactory
import com.google.ar.sceneform.rendering.Texture
import com.google.ar.sceneform.ux.ArFragment
import com.google.ar.sceneform.ux.TransformableNode
import com.learn.imajireborn.R
import com.learn.imajireborn.connect.RetrofitClient
import com.learn.imajireborn.connect.StepResponse
import com.learn.imajireborn.databinding.FragmentCameraBinding
import kotlinx.coroutines.*
import android.graphics.Bitmap
import android.app.AlertDialog
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Looper
import android.widget.Button
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.ar.sceneform.rendering.ViewRenderable
import com.learn.imajireborn.models.LatihanResult
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.common.FileUtil
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.pow

class CameraFragment : Fragment() {

    private val args: CameraFragmentArgs by navArgs()
    private var _binding: FragmentCameraBinding? = null
    private val binding get() = _binding!!

    // State untuk AR & gambar
    private var isPlaneVisible = false
    private var isImagePlaced = false
    private var isManualLocked = false
    private var useManualOverlay = false
    private var isLocked = false

    // Komponen AR
    private lateinit var arFragment: ArFragment
    private var currentAnchorNode: AnchorNode? = null
    private var currentNode: TransformableNode? = null
    private var imageNode: TransformableNode? = null

    // Data template
    private lateinit var templateName: String
    private var currentStep = 1
    private val maxStep = 4
    private var currentOpacity: Float = 0.6f
    private var currentMaterial: com.google.ar.sceneform.rendering.Material? = null

    // Model AI
    private lateinit var tflite: Interpreter
    private val labelList = listOf(
        "Anjing_step1", "Anjing_step2", "Anjing_step3", "Anjing_step4",
        "Ikan_step1", "Ikan_step2", "Ikan_step3", "Ikan_step4",
        "Kucing_step1", "Kucing_step2", "Kucing_step3", "Kucing_step4"
    )

    private val SCALE_FACTOR = 0.002f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Load TFLite model saat fragment dibuat
        val model = FileUtil.loadMappedFile(requireContext(), "model_sketsa.tflite")
        val options = Interpreter.Options()
        tflite = Interpreter(model, options)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCameraBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inisialisasi binding
        _binding = FragmentCameraBinding.bind(view)

        // Ambil template dari argument
        templateName = args.templateName

        // Ambil ArFragment
        arFragment = childFragmentManager.findFragmentById(R.id.arFragmentContainer) as ArFragment

        // Jika panduan belum dilihat, arahkan ke GuideFragment
        if (!hasSeenGuide(templateName)) {
            setSeenGuide(templateName)
            val action = CameraFragmentDirections.actionCameraFragmentToGuideFragment(templateName)
            findNavController().navigate(action)
            return
        }

        showGuideDialogIfFirstTime(savedInstanceState)

        // Load langkah pertama
        loadStepImage(templateName, currentStep)
        updateStepButtons()
        updateLockButton()

        // Sembunyikan AR Plane setelah view siap
        lifecycleScope.launch {
            while (arFragment.arSceneView == null || arFragment.arSceneView.scene == null) {
                delay(50)
            }
            hidePlaneVisualization()
        }

        // Tap plane untuk tempatkan gambar
        arFragment.setOnTapArPlaneListener { hitResult, _, _ ->
            if (isImagePlaced) {
                Toast.makeText(requireContext(), "Gambar sudah dikunci.", Toast.LENGTH_SHORT).show()
                return@setOnTapArPlaneListener
            }

            if (arFragment.arSceneView.arFrame?.camera?.trackingState != TrackingState.TRACKING) {
                Toast.makeText(requireContext(), "Tunggu sampai AR stabil...", Toast.LENGTH_SHORT).show()
                return@setOnTapArPlaneListener
            }

            val imageUrl = getImageUrl(templateName, currentStep)
            Glide.with(requireContext()).asBitmap().load(imageUrl)
                .into(object : CustomTarget<Bitmap>() {
                    override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                        placeImageOnPlane(hitResult, resource)
                        isImagePlaced = true
                        Toast.makeText(requireContext(), "Gambar dikunci.", Toast.LENGTH_SHORT).show()
                    }

                    override fun onLoadCleared(placeholder: Drawable?) {}
                })
        }

        // Reset posisi gambar
        binding.btnReset.setOnClickListener {
            currentNode?.setParent(null)
            currentAnchorNode?.anchor?.detach()
            currentAnchorNode?.setParent(null)
            isImagePlaced = false
            Toast.makeText(requireContext(), "Posisi direset. Tap ulang permukaan.", Toast.LENGTH_SHORT).show()
        }

        // Tombol navigasi langkah
        binding.btnNextStep.setOnClickListener {
            if (currentStep < maxStep) {
                currentStep++
                loadStepImage(templateName, currentStep)
                updateStepButtons()
                updateNodeTexture(templateName, currentStep)
            }
        }

        binding.btnPrevStep.setOnClickListener {
            if (currentStep > 1) {
                currentStep--
                loadStepImage(templateName, currentStep)
                updateStepButtons()
                updateNodeTexture(templateName, currentStep)
            }
        }

        // Slider transparansi
        binding.opacitySeekBar.progress = (currentOpacity * 100).toInt()
        binding.opacitySeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                currentOpacity = progress / 100f
                binding.textOpacity.text = "opc: $progress%"
                currentNode?.let { updateNodeTexture(templateName, currentStep) }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Tombol kembali
        binding.btnBack.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        // Tombol bantuan panduan
        binding.btnHelp.setOnClickListener {
            lifecycleScope.launch {
                val steps = fetchStepsFromSupabase(templateName)
                if (steps.isNotEmpty()) {
                    showGuideDialogWithImages(templateName, steps)
                } else {
                    showFallbackGuideDialog()
                }
            }
        }

        // Transform overlay untuk mode manual
        binding.transformOverlay.apply {
            visibility = View.GONE
            setLocked(false)
            isEnabled = true
        }

        // Tombol kunci manual
        binding.btnLock.setOnClickListener {
            val locked = !binding.transformOverlay.isEnabled
            binding.transformOverlay.setLocked(locked)
            updateLockButton()
        }
        binding.btnCheckDrawing.setOnClickListener {
            if (arFragment.arSceneView.arFrame?.camera?.trackingState != TrackingState.TRACKING) {
                Toast.makeText(requireContext(), "Tunggu sampai AR aktif...", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            takeArScreenshotWithPixelCopy { bitmap ->
                if (bitmap == null) {
                    Toast.makeText(requireContext(), "Gagal mengambil gambar.", Toast.LENGTH_SHORT).show()
                    return@takeArScreenshotWithPixelCopy
                }

                val inputSize = 224 // Sesuaikan dengan ukuran input model TFLite
                val inputBitmap = Bitmap.createScaledBitmap(bitmap, inputSize, inputSize, true)

                lifecycleScope.launch(Dispatchers.Default) {
                    val inputBuffer = convertBitmapToByteBuffer(inputBitmap, inputSize)

                    val result = Array(1) { FloatArray(labelList.size) }
                    tflite.run(inputBuffer, result)

                    val maxIdx = result[0].indices.maxByOrNull { result[0][it] } ?: -1
                    val predictedLabel = if (maxIdx != -1) labelList[maxIdx] else ""
                    val confidence = result[0][maxIdx]

                    val templateBitmap = loadTemplateBitmap(templateName, currentStep)
                    val templateResized = Bitmap.createScaledBitmap(templateBitmap, inputSize, inputSize, true)
                    val mse = calculateMSE(templateResized, inputBitmap)
                    val similarityPercent = ((1.0 - mse) * 100).coerceIn(0.0, 100.0)

                    val feedback = when {
                        mse < 0.02 -> "Hebat! Gambar Anda sangat mirip contoh."
                        mse < 0.05 -> "Proporsi sudah baik, bisa sedikit dirapikan."
                        else -> "Perhatikan bentuk dan garis agar lebih sesuai contoh."
                    }

                    withContext(Dispatchers.Main) {
                        showFeedbackBottomSheet(
                            predictedLabel = predictedLabel,
                            confidence = confidence,
                            mse = mse,
                            feedbackText = feedback,
                            isLastStep = currentStep >= maxStep,
                            bitmap = inputBitmap // pakai yang sudah pasti ukurannya benar
                        )
                    }
                }
            }
        }


        // Tombol ganti ke mode manual
        binding.btnSwitchToManual.setOnClickListener {
            useManualOverlay = true
            switchToManualOverlay()
        }

        // Cek jika tracking gagal → tampilkan tombol manual
        if (!useManualOverlay) {
            setupAR()
            lifecycleScope.launch {
                delay(10000)
                if (arFragment.arSceneView.arFrame?.camera?.trackingState != TrackingState.TRACKING) {
                    binding.btnSwitchToManual.visibility = View.VISIBLE
                    Toast.makeText(requireContext(), "Tracking gagal, coba Mode Manual", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            switchToManualOverlay()
        }

        // Tombol tampil/sembunyi plane
        binding.btnTogglePlane.setOnClickListener {
            isPlaneVisible = !isPlaneVisible
            setPlaneVisibility(isPlaneVisible)

            val msg = if (isPlaneVisible) "AR plane ditampilkan" else "AR plane disembunyikan"
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()

            binding.btnTogglePlane.setImageResource(
                if (isPlaneVisible) R.drawable.ic_grid else R.drawable.ic_grid_off
            )
        }
    }

    private fun setupAR() {
        loadStepImage(templateName, currentStep)
        updateStepButtons()
        updateLockButton()

        lifecycleScope.launch {
            while (arFragment.arSceneView == null || arFragment.arSceneView.scene == null) delay(50)
            hidePlaneVisualization()
        }

        arFragment.setOnTapArPlaneListener { hitResult, _, _ ->
            if (isImagePlaced) {
                Toast.makeText(requireContext(), "Gambar sudah dikunci.", Toast.LENGTH_SHORT).show()
                return@setOnTapArPlaneListener
            }

            if (arFragment.arSceneView.arFrame?.camera?.trackingState != TrackingState.TRACKING) {
                Toast.makeText(requireContext(), "Tunggu sampai AR stabil...", Toast.LENGTH_SHORT)
                    .show()
                return@setOnTapArPlaneListener
            }

            val imageUrl = getImageUrl(templateName, currentStep)
            Glide.with(requireContext())
                .asBitmap()
                .load(imageUrl)
                .into(object : CustomTarget<Bitmap>() {
                    override fun onResourceReady(bmp: Bitmap, tr: Transition<in Bitmap>?) {
                        placeImageOnPlane(hitResult, bmp)
                        isImagePlaced = true
                        Toast.makeText(requireContext(), "Gambar dikunci.", Toast.LENGTH_SHORT)
                            .show()
                    }

                    override fun onLoadFailed(errorDrawable: Drawable?) {
                        Log.e("AR", "Gagal memuat gambar: $imageUrl")
                    }

                    override fun onLoadCleared(placeholder: Drawable?) {}
                })
        }

        binding.btnCheckDrawing.setOnClickListener {
            if (arFragment.arSceneView.arFrame?.camera?.trackingState != TrackingState.TRACKING) {
                Toast.makeText(requireContext(), "Tunggu sampai AR aktif...", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }

            takeArScreenshotWithPixelCopy { bitmap ->
                if (bitmap == null) {
                    Toast.makeText(requireContext(), "Gagal mengambil gambar.", Toast.LENGTH_SHORT)
                        .show()
                    return@takeArScreenshotWithPixelCopy
                }

                val resizedBitmap = bitmap.safeResize(512)

                lifecycleScope.launch(Dispatchers.Default) {
                    val inputSize = 224
                    val inputBitmap =
                        Bitmap.createScaledBitmap(resizedBitmap, inputSize, inputSize, true)
                    val inputBuffer = convertBitmapToByteBuffer(inputBitmap, inputSize)

                    val result = Array(1) { FloatArray(labelList.size) }
                    tflite.run(inputBuffer, result)

                    val maxIdx = result[0].indices.maxByOrNull { result[0][it] } ?: -1
                    val predictedLabel = if (maxIdx != -1) labelList[maxIdx] else ""
                    val confidence = result[0][maxIdx]

                    val templateBitmap = loadTemplateBitmap(templateName, currentStep)
                    val mse = calculateMSE(templateBitmap, inputBitmap)
                    val similarityPercent = ((1.0 - mse) * 100).coerceIn(0.0, 100.0)
                    val similarityFormatted = String.format("%.2f", similarityPercent)

                    val feedback = when {
                        mse < 0.02 -> "Hebat! Gambar Anda sangat mirip contoh."
                        mse < 0.05 -> "Proporsi sudah baik, bisa sedikit dirapikan."
                        else -> "Perhatikan bentuk dan garis agar lebih sesuai contoh."
                    }

                    withContext(Dispatchers.Main) {
                        showFeedbackBottomSheet(
                            predictedLabel = predictedLabel,
                            confidence = confidence,
                            mse = mse,
                            feedbackText = feedback,
                            isLastStep = currentStep >= maxStep,
                            bitmap = resizedBitmap
                        )
                    }
                }
            }
        }
    }

    private fun switchToManualOverlay() {
        Toast.makeText(requireContext(), "Menggunakan mode manual (tanpa AR)", Toast.LENGTH_SHORT)
            .show()

        // Nonaktifkan AR interaction
        arFragment.setOnTapArPlaneListener(null)
        arFragment.arSceneView.scene.removeOnUpdateListener { }

        // Tampilkan transformOverlay untuk mode manual
        binding.transformOverlay.visibility = View.VISIBLE
        binding.transformOverlay.bringToFront()

        // Load gambar template ke transformOverlay
        Glide.with(this)
            .asBitmap()
            .load(getImageUrl(templateName, currentStep))
            .into(object : CustomTarget<Bitmap>() {
                override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                    binding.transformOverlay.setBitmap(resource)
                    binding.transformOverlay.setLocked(isManualLocked)
                }

                override fun onLoadCleared(placeholder: Drawable?) {}
            })

        // Aktifkan listener untuk tombol cek gambar
        setManualCheckDrawingListener()
    }

    private fun takeScreenshotManualOverlay(callback: (Bitmap?) -> Unit) {
        try {
            val view = requireActivity().window.decorView.rootView
            view.isDrawingCacheEnabled = true
            val bitmap = Bitmap.createBitmap(view.drawingCache)
            view.isDrawingCacheEnabled = false
            callback(bitmap)
        } catch (e: Exception) {
            Log.e("CameraFragment", "Gagal screenshot manual: ${e.localizedMessage}")
            callback(null)
        }
    }

    private fun Bitmap.safeResize(maxSize: Int): Bitmap {
        return if (width > maxSize || height > maxSize) {
            val scaleFactor = maxSize / maxOf(width, height).toFloat()
            Bitmap.createScaledBitmap(
                this,
                (width * scaleFactor).toInt(),
                (height * scaleFactor).toInt(),
                true
            )
        } else {
            this
        }
    }

    private fun showFeedbackBottomSheet(
        predictedLabel: String,
        confidence: Float,
        mse: Double,
        feedbackText: String,
        isLastStep: Boolean,
        bitmap: Bitmap
    ) {
        val view = layoutInflater.inflate(R.layout.feedback_bottom_sheet, null)
        val dialog = BottomSheetDialog(requireContext(), R.style.BottomSheetDialogTheme)
        val confidenceFormatted = String.format("%.1f", confidence * 100)
        val similarityPercent = ((1.0 - mse) * 100).coerceIn(0.0, 100.0)
        val similarityFormatted = String.format("%.2f", similarityPercent)

        dialog.setContentView(view)

        view.findViewById<TextView>(R.id.tvPredictedLabel).text = "Prediksi: $predictedLabel"
        view.findViewById<TextView>(R.id.tvConfidence).text = "Confidence: $confidenceFormatted%"
        view.findViewById<TextView>(R.id.tvMse).text = "Kemiripan: $similarityFormatted%"
        view.findViewById<TextView>(R.id.tvFeedback).text = feedbackText

        view.findViewById<Button>(R.id.btnLanjut).setOnClickListener {
            dialog.dismiss()
            if (isLastStep) {
                finishDrawing(bitmap, mse)
            } else {
                currentStep++
                loadStepImage(templateName, currentStep)
                updateStepButtons()
                updateNodeTexture(templateName, currentStep)
            }
        }

        dialog.show()
    }

    private fun showFallbackGuideDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Panduan")
            .setMessage("Panduan belum tersedia.\n\nKetuk permukaan datar untuk mulai menggambar di AR.")
            .setPositiveButton("Mengerti") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun applyOpacityToBitmap(original: Bitmap, alpha: Float): Bitmap {
        val result = Bitmap.createBitmap(original.width, original.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        val paint = Paint().apply { this.alpha = (alpha * 255).toInt() }
        canvas.drawBitmap(original, 0f, 0f, paint)
        return result
    }

    private fun showGuideDialogWithImages(templateName: String, steps: List<StepResponse>) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_guide, null)
        val container = dialogView.findViewById<LinearLayout>(R.id.stepsContainer)

        steps.forEach { step ->
            val title = TextView(requireContext()).apply {
                text = "Step ${step.step_number}"
                textSize = 18f
                setPadding(0, 16, 0, 8)
            }
            val image = ImageView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 500
                ).apply { bottomMargin = 8 }
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            Glide.with(this)
                .load(step.file_step)
                .into(image)
            val desc = TextView(requireContext()).apply {
                text = step.description
                textSize = 16f
                setPadding(0, 0, 0, 24)
            }

            container.addView(title)
            container.addView(image)
            container.addView(desc)
        }

        val tip = TextView(requireContext()).apply {
            text =
                "Ketuk permukaan datar untuk mulai menggambar di AR.\nGunakan tombol kunci untuk mengunci posisi gambar."
            setPadding(0, 16, 0, 0)
        }
        container.addView(tip)

        AlertDialog.Builder(requireContext())
            .setTitle("Panduan Template: ${templateName.replaceFirstChar { it.uppercase() }}")
            .setView(dialogView)
            .setPositiveButton("Mengerti") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun showGuideDialogIfFirstTime(savedInstanceState: Bundle?) {
        if (savedInstanceState != null) return

        lifecycleScope.launch {
            val steps = fetchStepsFromSupabase(templateName)
            if (steps.isNotEmpty()) {
                showGuideDialogWithImages(templateName, steps)
            } else {
                showFallbackGuideDialog()
            }
        }
    }

    private suspend fun fetchStepsFromSupabase(templateName: String): List<StepResponse> {
        return try {
            RetrofitClient.api.getStepsByTemplate("eq.$templateName")
                .sortedBy { it.step_number }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    private fun placeImageOnPlane(hit: HitResult, bmp: Bitmap) {
        // Hapus node sebelumnya jika ada
        currentNode?.setParent(null)
        currentAnchorNode?.apply {
            anchor?.detach()
            setParent(null)
        }

        val adjustedBitmap = applyOpacityToBitmap(bmp, currentOpacity)

        Texture.builder().setSource(adjustedBitmap).build()
            .thenCompose { texture ->
                MaterialFactory.makeTransparentWithTexture(requireContext(), texture)
            }
            .thenAccept { material ->
                currentMaterial = material

                val width = bmp.width * SCALE_FACTOR
                val height = bmp.height * SCALE_FACTOR
                val renderable = ShapeFactory.makeCube(
                    Vector3(width, 0.01f, height),
                    Vector3.zero(), material
                )

                val anchor = hit.createAnchor()
                val anchorNode = AnchorNode(anchor).apply {
                    setParent(arFragment.arSceneView.scene)
                }

                val node = TransformableNode(arFragment.transformationSystem).apply {
                    this.renderable = renderable
                    scaleController.minScale = 0.05f
                    scaleController.maxScale = 10f
                    scaleController.isEnabled = !isLocked
                    translationController.isEnabled = !isLocked
                    rotationController.isEnabled = !isLocked
                    setParent(anchorNode)
                    select()
                }

                currentNode = node
                currentAnchorNode = anchorNode
            }
    }

    private fun updateNodeTexture(template: String, step: Int) {
        val imageUrl = getImageUrl(template, step)
        Glide.with(requireContext())
            .asBitmap()
            .load(imageUrl)
            .into(object : CustomTarget<Bitmap>() {
                override fun onResourceReady(bmp: Bitmap, tr: Transition<in Bitmap>?) {
                    val adjustedBitmap = applyOpacityToBitmap(bmp, currentOpacity)

                    Texture.builder().setSource(adjustedBitmap).build()
                        .thenCompose { tex ->
                            MaterialFactory.makeTransparentWithTexture(requireContext(), tex)
                        }
                        .thenAccept { mat ->
                            currentMaterial = mat
                            currentNode?.renderable?.material = mat
                        }
                }

                override fun onLoadCleared(placeholder: Drawable?) {}
            })
    }

    private fun hidePlaneVisualization() {
        arFragment.arSceneView.planeRenderer.isVisible = false
        arFragment.arSceneView.scene.addOnUpdateListener {
            arFragment.arSceneView.arFrame?.acquirePointCloud()?.release()
        }
    }

    private fun updateLockButton() {
        binding.btnLock.setImageResource(
            if (isLocked) R.drawable.ic_lock else R.drawable.ic_unlock
        )
    }

    private fun getImageUrl(template: String, step: Int): String {
        return "https://egjrnxyyzfebtsijkgzy.supabase.co/storage/v1/object/public/templates/$template/step$step.png"
    }

    private fun loadStepImage(template: String, step: Int) {
        binding.textProgress.text = "langkah $step/$maxStep"
        repeat(binding.progressBarGroup.childCount) { i ->
            binding.progressBarGroup.getChildAt(i)
                .setBackgroundResource(if (i < step) R.color.blue_medium else R.color.blue_lighter)
        }
    }

    private fun updateStepButtons() {
        binding.textProgress.text = "Langkah $currentStep/$maxStep"
        updateProgressBar()
        loadTemplateImage(templateName, currentStep)
        binding.btnPrevStep.isEnabled = currentStep > 1
        binding.btnNextStep.isEnabled = currentStep < maxStep
    }

    private fun hasSeenGuide(templateName: String): Boolean {
        val prefs = requireContext().getSharedPreferences("guide_prefs", 0)
        return prefs.getBoolean("seen_$templateName", false)
    }

    private fun setSeenGuide(templateName: String) {
        val prefs = requireContext().getSharedPreferences("guide_prefs", 0)
        prefs.edit().putBoolean("seen_$templateName", true).apply()
    }

    @SuppressLint("NewApi")
    fun takeArScreenshotWithPixelCopy(callback: (Bitmap?) -> Unit) {
        val view = arFragment.arSceneView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)

        PixelCopy.request(view, bitmap, { result ->
            if (result == PixelCopy.SUCCESS) {
                callback(bitmap)
            } else {
                callback(null)
            }
        }, Handler(Looper.getMainLooper()))
    }

    private fun convertBitmapToByteBuffer(bitmap: Bitmap, inputSize: Int): ByteBuffer {
        val byteBuffer = ByteBuffer.allocateDirect(4 * inputSize * inputSize * 3)
        byteBuffer.order(ByteOrder.nativeOrder())

        val intValues = IntArray(inputSize * inputSize)
        bitmap.getPixels(intValues, 0, inputSize, 0, 0, inputSize, inputSize)

        for (pixel in intValues) {
            byteBuffer.putFloat(((pixel shr 16) and 0xFF) / 255.0f)
            byteBuffer.putFloat(((pixel shr 8) and 0xFF) / 255.0f)
            byteBuffer.putFloat((pixel and 0xFF) / 255.0f)
        }

        return byteBuffer
    }

    private fun updateProgressBar() {
        repeat(binding.progressBarGroup.childCount) { i ->
            val view = binding.progressBarGroup.getChildAt(i)
            view.setBackgroundResource(if (i < currentStep) R.color.blue_medium else R.color.blue_lighter)
        }
    }

    private fun loadTemplateImage(template: String, step: Int) {
        val url = getImageUrl(template, step)

        if (useManualOverlay) {
            Glide.with(this)
                .asBitmap()
                .load(url)
                .into(object : CustomTarget<Bitmap>() {
                    override fun onResourceReady(
                        resource: Bitmap,
                        transition: Transition<in Bitmap>?
                    ) {
                        binding.transformOverlay.setBitmap(resource)
                        binding.transformOverlay.setLocked(isManualLocked)
                    }

                    override fun onLoadCleared(placeholder: Drawable?) {}
                })
        } else {
            loadImageRenderable(url) { renderable ->
                imageNode?.renderable = renderable
            }
        }
    }

    private fun loadImageRenderable(imageUrl: String, onLoaded: (ViewRenderable) -> Unit) {
        val imageView = ImageView(requireContext()).apply {
            layoutParams = ViewGroup.LayoutParams(300, 300)
            scaleType = ImageView.ScaleType.FIT_CENTER
            setBackgroundColor(android.graphics.Color.TRANSPARENT)

            Glide.with(this)
                .load(imageUrl)
                .into(this)
        }

        ViewRenderable.builder()
            .setView(requireContext(), imageView)
            .build()
            .thenAccept { renderable ->
                onLoaded(renderable)
            }
            .exceptionally { throwable ->
                Toast.makeText(requireContext(), "Gagal memuat gambar AR.", Toast.LENGTH_SHORT)
                    .show()
                Log.e("Renderable", "Load error: ${throwable.message}")
                null
            }
    }

    private fun setArCheckDrawingListener() {
        binding.btnCheckDrawing.setOnClickListener {
            if (arFragment.arSceneView.arFrame?.camera?.trackingState != TrackingState.TRACKING) {
                Toast.makeText(requireContext(), "Tunggu sampai AR aktif...", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }

            takeArScreenshotWithPixelCopy { bitmap ->
                if (bitmap == null) {
                    Toast.makeText(
                        requireContext(),
                        "Gagal mengambil screenshot AR.",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@takeArScreenshotWithPixelCopy
                }

                val resizedBitmap = bitmap.safeResize(512)

                lifecycleScope.launch(Dispatchers.Default) {
                    try {
                        val inputSize = 256
                        val inputBitmap =
                            Bitmap.createScaledBitmap(resizedBitmap, inputSize, inputSize, true)
                        val inputBuffer = convertBitmapToByteBuffer(inputBitmap, inputSize)

                        val result = Array(1) { FloatArray(labelList.size) }
                        tflite.run(inputBuffer, result)

                        val maxIdx = result[0].indices.maxByOrNull { result[0][it] } ?: -1
                        val predictedLabel = if (maxIdx != -1) labelList[maxIdx] else ""
                        val confidence = result[0][maxIdx]

                        val templateBitmap = loadTemplateBitmap(templateName, currentStep)
                        val mse = calculateMSE(templateBitmap, inputBitmap)
                        val similarityPercent = ((1.0 - mse) * 100).coerceIn(0.0, 100.0)
                        val similarityFormatted = String.format("%.2f", similarityPercent)


                        val feedback = when {
                            mse < 0.02 -> "Hebat! Gambar Anda sangat mirip contoh."
                            mse < 0.05 -> "Proporsi sudah baik, bisa sedikit dirapikan."
                            else -> "Perhatikan bentuk dan garis agar lebih sesuai contoh."
                        }

                        withContext(Dispatchers.Main) {
                            showFeedbackBottomSheet(
                                predictedLabel = predictedLabel,
                                confidence = confidence,
                                mse = mse,
                                feedbackText = feedback,
                                isLastStep = currentStep >= maxStep,
                                bitmap = resizedBitmap
                            )
                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(
                                requireContext(),
                                "Terjadi kesalahan saat evaluasi gambar.",
                                Toast.LENGTH_SHORT
                            ).show()
                            Log.e("CheckDrawingAR", "Error: ${e.message}", e)
                        }
                    }
                }
            }
        }
    }

    private fun setManualCheckDrawingListener() {
        binding.btnCheckDrawing.setOnClickListener {
            val view = binding.transformOverlay

            if (view.width == 0 || view.height == 0) {
                Toast.makeText(
                    requireContext(),
                    "Gambar belum siap, coba lagi.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (!view.hasBitmap()) {
                Toast.makeText(requireContext(), "Template belum dimuat.", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }

            val bmp = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            view.draw(canvas)

            val resizedBitmap = bmp.safeResize(512)

            lifecycleScope.launch(Dispatchers.Default) {
                val inputSize = 256
                val inputBitmap =
                    Bitmap.createScaledBitmap(resizedBitmap, inputSize, inputSize, true)
                val inputBuffer = convertBitmapToByteBuffer(inputBitmap, inputSize)

                val result = Array(1) { FloatArray(labelList.size) }
                tflite.run(inputBuffer, result)

                val maxIdx = result[0].indices.maxByOrNull { result[0][it] } ?: -1
                val predictedLabel = if (maxIdx != -1) labelList[maxIdx] else ""
                val confidence = result[0][maxIdx]

                val templateBitmap = loadTemplateBitmap(templateName, currentStep)
                val mse = calculateMSE(templateBitmap, inputBitmap)

                val feedback = when {
                    mse < 0.02 -> "Hebat! Gambar Anda sangat mirip contoh."
                    mse < 0.05 -> "Proporsi sudah baik, bisa sedikit dirapikan."
                    else -> "Perhatikan bentuk dan garis agar lebih sesuai contoh."
                }

                withContext(Dispatchers.Main) {
                    showFeedbackBottomSheet(
                        predictedLabel = predictedLabel,
                        confidence = confidence,
                        mse = mse,
                        feedbackText = feedback,
                        isLastStep = currentStep >= maxStep,
                        bitmap = resizedBitmap
                    )
                }
            }
        }
    }

    private fun showResultDialog(prediksi: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hasil Gambar")
            .setMessage("Gambarmu terdeteksi sebagai: $prediksi")
            .setPositiveButton("OK", null)
            .show()
    }

    private suspend fun loadTemplateBitmap(templateName: String, step: Int): Bitmap {
        val url = getImageUrl(templateName, step)
        return withContext(Dispatchers.IO) {
            Glide.with(requireContext()).asBitmap().load(url).submit().get()
        }
    }

    // Hitung MSE antara dua bitmap (normalized 0.0 - 1.0)
    private fun calculateMSE(img1: Bitmap, img2: Bitmap): Double {
        var bmp1 = img1
        var bmp2 = img2

        if (bmp1.width != bmp2.width || bmp1.height != bmp2.height) {
            bmp2 = Bitmap.createScaledBitmap(bmp2, bmp1.width, bmp1.height, true)
        }

        val w = bmp1.width
        val h = bmp1.height
        val size = w * h

        val pixels1 = IntArray(size)
        val pixels2 = IntArray(size)
        bmp1.getPixels(pixels1, 0, w, 0, 0, w, h)
        bmp2.getPixels(pixels2, 0, w, 0, 0, w, h)

        var sum = 0.0
        for (i in 0 until size) {
            val r1 = (pixels1[i] shr 16) and 0xFF
            val g1 = (pixels1[i] shr 8) and 0xFF
            val b1 = pixels1[i] and 0xFF

            val r2 = (pixels2[i] shr 16) and 0xFF
            val g2 = (pixels2[i] shr 8) and 0xFF
            val b2 = pixels2[i] and 0xFF

            sum += (r1 - r2).toDouble().pow(2) + (g1 - g2).toDouble().pow(2) + (b1 - b2).toDouble().pow(2)
        }

        val maxSquaredError = 255.0 * 255.0  // 65025
        val normalizedMSE = sum / (size * 3 * maxSquaredError)
        return normalizedMSE
    }

    // Ubah MSE menjadi kemiripan dalam persentase
    private fun calculateSimilarityFromMSE(mse: Double): Int {
        val similarity = (1.0 - mse).coerceIn(0.0, 1.0)
        return (similarity * 100).toInt()
    }



    private fun setPlaneVisibility(visible: Boolean) {
        arFragment.arSceneView.planeRenderer.isVisible = visible
        if (!visible) {
            arFragment.arSceneView.scene.addOnUpdateListener {
                arFragment.arSceneView.arFrame?.acquirePointCloud()?.release()
            }
        }
    }

    private fun finishDrawing(originalBitmap: Bitmap, mse: Double) {
        val prefs = context?.getSharedPreferences("user_session", Context.MODE_PRIVATE)
        val userId = prefs?.getString("user_id", null)

        if (userId == null) {
            Toast.makeText(requireContext(), "User tidak ditemukan", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val scaledBitmap = Bitmap.createScaledBitmap(originalBitmap, 512, 512, true)
                val imageUrl = uploadImageToSupabase(scaledBitmap, userId)

                if (imageUrl == null) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(requireContext(), "Gagal upload gambar", Toast.LENGTH_SHORT)
                            .show()
                    }
                    return@launch
                }

                val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
                formatter.timeZone = TimeZone.getTimeZone("UTC")
                val currentTime = formatter.format(Date())

                val result = LatihanResult(
                    user_id = userId,
                    template_name = templateName,
                    step = currentStep,
                    score = mse,
                    image_url = imageUrl,
                    created_at = currentTime
                )

                val response = RetrofitClient.api.saveLatihanResult(listOf(result))

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        val action = CameraFragmentDirections.actionCameraFragmentToResultFragment(
                            imageUrl = imageUrl,
                            mse = mse.toFloat(),
                            templateName = templateName
                        )
                        findNavController().navigate(action)
                    } else {
                        val errorBody = response.errorBody()?.string()
                        Log.e(
                            "FinishDrawing",
                            "Gagal simpan ke DB: ${response.code()} - $errorBody"
                        )
                        Toast.makeText(
                            requireContext(),
                            "Gagal simpan hasil ke database",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

            } catch (e: Exception) {
                Log.e("FinishDrawing", "Error saat proses kirim: ${e.localizedMessage}")
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Terjadi kesalahan", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private suspend fun uploadImageToSupabase(bitmap: Bitmap, userId: String): String? {
        return try {
            val bos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, bos)
            val requestBody = bos.toByteArray().toRequestBody("image/png".toMediaTypeOrNull())

            val fileName =
                "latihan_${templateName}_step${currentStep}_${System.currentTimeMillis()}.png"
            val userIdBody = userId.toRequestBody("text/plain".toMediaTypeOrNull())
            val fileNameBody = fileName.toRequestBody("text/plain".toMediaTypeOrNull())

            val filePart = MultipartBody.Part.createFormData(
                name = "file",
                filename = fileName,
                body = requestBody
            )

            val response =
                RetrofitClient.api.uploadImageViaEdgeFunction(filePart, userIdBody, fileNameBody)

            if (response.isSuccessful) {
                response.body()?.url
            } else {
                Log.e(
                    "UploadImage",
                    "Upload gagal: ${response.code()} - ${response.errorBody()?.string()}"
                )
                null
            }
        } catch (e: Exception) {
            Log.e("UploadImage", "Exception: ${e.localizedMessage}")
            null
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}