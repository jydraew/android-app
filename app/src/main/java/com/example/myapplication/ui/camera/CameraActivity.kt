package com.example.myapplication.ui.camera

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.exifinterface.media.ExifInterface
import com.example.myapplication.BuildConfig
import com.example.myapplication.databinding.ActivityCameraBinding
import com.example.myapplication.ui.result.ResultActivity
import com.example.myapplication.util.toast
import dagger.hilt.android.AndroidEntryPoint
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream

@AndroidEntryPoint
class CameraActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCameraBinding
    private val viewModel: CameraViewModel by viewModels()
    private var imageCapture: ImageCapture? = null
    private var cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startCamera()
        } else {
            toast("카메라 권한이 필요합니다")
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCameraBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupButtons()
        observeState()

        if (BuildConfig.AI_API_KEY.isBlank()) {
            showApiKeyMissingDialog()
            return
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
        ) {
            startCamera()
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun showApiKeyMissingDialog() {
        AlertDialog.Builder(this)
            .setTitle("AI API 키가 설정되지 않았어요")
            .setMessage(
                "음식 분석을 위해 OpenAI API 키가 필요합니다.\n\n" +
                "1) https://platform.openai.com/api-keys 에서 키 발급\n" +
                "2) 프로젝트의 local.properties 파일을 열고\n" +
                "   AI_API_KEY=sk-... 형식으로 입력\n" +
                "3) 앱을 다시 빌드해주세요."
            )
            .setCancelable(false)
            .setPositiveButton("확인") { _, _ -> finish() }
            .show()
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(binding.previewView.surfaceProvider)
            }
            imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()
            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture)
            } catch (e: Exception) {
                toast("카메라를 시작할 수 없습니다: ${e.message}")
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun setupButtons() {
        binding.btnCapture.setOnClickListener { takePhoto() }
        binding.btnBack.setOnClickListener { finish() }
        binding.btnFlipCamera.setOnClickListener {
            cameraSelector = if (cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA)
                CameraSelector.DEFAULT_FRONT_CAMERA
            else CameraSelector.DEFAULT_BACK_CAMERA
            startCamera()
        }
    }

    private fun takePhoto() {
        val imageCapture = imageCapture ?: return
        val photoFile = File(cacheDir, "food_${System.currentTimeMillis()}.jpg")
        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    val imageUri = Uri.fromFile(photoFile).toString()
                    val base64 = encodeToBase64(photoFile)
                    viewModel.analyzeFood(base64, imageUri)
                }

                override fun onError(e: ImageCaptureException) {
                    toast("사진 촬영 실패: ${e.message}")
                }
            }
        )
    }

    private fun encodeToBase64(file: File): String {
        // 1) EXIF 회전값 읽기
        val exif = ExifInterface(file.absolutePath)
        val orientation = exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )

        // 2) 큰 사진은 다운샘플링하여 디코드 (긴 변 ~1024px 목표)
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        FileInputStream(file).use { BitmapFactory.decodeStream(it, null, bounds) }
        val maxDim = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
        var inSample = 1
        while (maxDim / inSample > 1024) inSample *= 2

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = inSample }
        var bitmap = FileInputStream(file).use {
            BitmapFactory.decodeStream(it, null, decodeOpts)
        } ?: run {
            // 디코딩 실패 시 원본 그대로 인코딩 (fallback)
            val bytes = FileInputStream(file).readBytes()
            return Base64.encodeToString(bytes, Base64.NO_WRAP)
        }

        // 3) 정확히 1024px로 축소
        val longSide = maxOf(bitmap.width, bitmap.height)
        if (longSide > 1024) {
            val scale = 1024f / longSide
            val w = (bitmap.width * scale).toInt().coerceAtLeast(1)
            val h = (bitmap.height * scale).toInt().coerceAtLeast(1)
            val scaled = Bitmap.createScaledBitmap(bitmap, w, h, true)
            if (scaled != bitmap) bitmap.recycle()
            bitmap = scaled
        }

        // 4) EXIF 기반 회전 적용
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
        }
        if (!matrix.isIdentity) {
            val rotated = Bitmap.createBitmap(
                bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true
            )
            if (rotated != bitmap) bitmap.recycle()
            bitmap = rotated
        }

        // 5) JPEG 압축 → base64
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, baos)
        bitmap.recycle()
        return Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
    }

    private fun observeState() {
        viewModel.uiState.observe(this) { state ->
            when (state) {
                is CameraUiState.Idle -> {
                    binding.analyzingOverlay.visibility = View.GONE
                    binding.btnCapture.isEnabled = true
                }
                is CameraUiState.Analyzing -> {
                    binding.analyzingOverlay.visibility = View.VISIBLE
                    binding.btnCapture.isEnabled = false
                }
                is CameraUiState.Success -> {
                    binding.analyzingOverlay.visibility = View.GONE
                    val intent = Intent(this, ResultActivity::class.java).apply {
                        putExtra(ResultActivity.EXTRA_FOOD_NAME, state.response.foodName)
                        putExtra(ResultActivity.EXTRA_CALORIES, state.response.calories)
                        putExtra(ResultActivity.EXTRA_CARBS, state.response.nutrients.carbs)
                        putExtra(ResultActivity.EXTRA_PROTEIN, state.response.nutrients.protein)
                        putExtra(ResultActivity.EXTRA_FAT, state.response.nutrients.fat)
                        putExtra(ResultActivity.EXTRA_IMAGE_URI, state.imageUri)
                        putExtra(ResultActivity.EXTRA_CONFIDENCE, state.response.confidence)
                    }
                    startActivity(intent)
                    finish()
                }
                is CameraUiState.Error -> {
                    binding.analyzingOverlay.visibility = View.GONE
                    binding.btnCapture.isEnabled = true
                    toast(state.message)
                }
            }
        }
    }
}

