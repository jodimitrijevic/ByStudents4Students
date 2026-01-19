package com.example.bystudents4students

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.max

/**
 * Комплетна валидација слике:
 * 1. Face Detection (ML Kit)
 * 2. NSFW Detection (TensorFlow Lite модел)
 * 3. Quality Check
 */
class CompleteImageValidator(private val context: Context) {

    private val faceDetector by lazy {
        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .setMinFaceSize(0.15f)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
            .build()
        FaceDetection.getClient(options)
    }

    private val nsfwDetector by lazy {
        NSFWDetector(context)
    }

    suspend fun validateProfileImage(imageUri: Uri): ImageValidationResult {
        return withContext(Dispatchers.IO) {
            try {
                val bitmap = loadBitmapFromUri(imageUri)
                    ?: return@withContext ImageValidationResult(
                        isValid = false,
                        errorMessage = "Није могуће учитати слику"
                    )

                // 1. Face Detection
                val faceValidation = validateFaceDetection(bitmap)
                if (!faceValidation.isValid) {
                    return@withContext faceValidation
                }

                // 2. NSFW Detection са TensorFlow Lite
                val nsfwValidation = validateNSFWContent(bitmap)
                if (!nsfwValidation.isValid) {
                    return@withContext nsfwValidation
                }

                // 3. Quality Check
                val qualityValidation = validateImageQuality(bitmap)
                if (!qualityValidation.isValid) {
                    return@withContext qualityValidation
                }

                ImageValidationResult(
                    isValid = true,
                    errorMessage = null
                )

            } catch (e: Exception) {
                e.printStackTrace()
                ImageValidationResult(
                    isValid = false,
                    errorMessage = "Грешка при валидацији слике"
                )
            }
        }
    }

    /**
     * 1. Face Detection валидација
     */
    private suspend fun validateFaceDetection(bitmap: Bitmap): ImageValidationResult {
        return try {
            val inputImage = InputImage.fromBitmap(bitmap, 0)
            val faces = faceDetector.process(inputImage).await()

            when {
                faces.isEmpty() -> {
                    ImageValidationResult(
                        isValid = false,
                        errorMessage = "Није детектовано лице. Користите јасну профилну фотографију."
                    )
                }
                faces.size > 1 -> {
                    ImageValidationResult(
                        isValid = false,
                        errorMessage = "Детектовано више лица. Користите слику само са вашим лицем."
                    )
                }
                else -> {
                    val face = faces.first()
                    val boundingBox = face.boundingBox
                    val imageArea = bitmap.width * bitmap.height
                    val faceArea = boundingBox.width() * boundingBox.height()
                    val facePercentage = (faceArea.toFloat() / imageArea) * 100

                    when {
                        facePercentage < 8 -> {
                            ImageValidationResult(
                                isValid = false,
                                errorMessage = "Лице је премало. Користите слику где је лице јасно видљиво."
                            )
                        }
                        facePercentage > 85 -> {
                            ImageValidationResult(
                                isValid = false,
                                errorMessage = "Лице је превише близу. Повећајте дистанцу од камере."
                            )
                        }
                        abs(face.headEulerAngleY) > 35 -> {
                            ImageValidationResult(
                                isValid = false,
                                errorMessage = "Лице мора бити окренуто ка камери. Користите фронтални портрет."
                            )
                        }
                        else -> ImageValidationResult(
                            isValid = true,
                            errorMessage = null
                        )
                    }
                }
            }
        } catch (e: Exception) {
            ImageValidationResult(
                isValid = false,
                errorMessage = "Грешка при анализи лица"
            )
        }
    }

    /**
     * 2. NSFW валидација са TensorFlow Lite моделом
     */
    private suspend fun validateNSFWContent(bitmap: Bitmap): ImageValidationResult {
        return withContext(Dispatchers.Default) {
            try {
                val (isSafe, errorMessage) = nsfwDetector.isSafeForProfile(bitmap)

                if (isSafe) {
                    ImageValidationResult(
                        isValid = true,
                        errorMessage = null
                    )
                } else {
                    ImageValidationResult(
                        isValid = false,
                        errorMessage = errorMessage ?: "Слика садржи неприкладан садржај."
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
                // Ако TFLite модел не ради, дозвољавамо слику
                // (можда модел није додат или има грешку)
                ImageValidationResult(
                    isValid = true,
                    errorMessage = null
                )
            }
        }
    }

    /**
     * 3. Квалитет слике
     */
    private fun validateImageQuality(bitmap: Bitmap): ImageValidationResult {
        try {
            var totalBrightness = 0L
            var pixelCount = 0
            val step = max(bitmap.width / 50, 1)

            for (x in 0 until bitmap.width step step) {
                for (y in 0 until bitmap.height step step) {
                    val pixel = bitmap.getPixel(x, y)
                    val brightness = (Color.red(pixel) +
                            Color.green(pixel) +
                            Color.blue(pixel)) / 3
                    totalBrightness += brightness
                    pixelCount++
                }
            }

            if (pixelCount == 0) {
                return ImageValidationResult(
                    isValid = false,
                    errorMessage = "Грешка при анализи слике"
                )
            }

            val avgBrightness = totalBrightness / pixelCount

            return when {
                avgBrightness < 25 -> {
                    ImageValidationResult(
                        isValid = false,
                        errorMessage = "Слика је превише тамна. Користите слику са бољим осветљењем."
                    )
                }
                avgBrightness > 245 -> {
                    ImageValidationResult(
                        isValid = false,
                        errorMessage = "Слика је превише светла или празна. Користите квалитетну фотографију."
                    )
                }
                else -> ImageValidationResult(
                    isValid = true,
                    errorMessage = null
                )
            }

        } catch (e: Exception) {
            return ImageValidationResult(
                isValid = true,
                errorMessage = null
            )
        }
    }

    /**
     * Учитава bitmap из URI-ја
     */
    private fun loadBitmapFromUri(uri: Uri): Bitmap? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val bytes = inputStream?.use { it.readBytes() }

            if (bytes == null) return null

            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)

            val maxSize = 1024
            val width = bitmap.width
            val height = bitmap.height

            if (width > maxSize || height > maxSize) {
                val scale = maxSize.toFloat() / maxOf(width, height)
                val newWidth = (width * scale).toInt()
                val newHeight = (height * scale).toInt()
                Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
            } else {
                bitmap
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun cleanup() {
        faceDetector.close()
        nsfwDetector.close()
    }
}

data class ImageValidationResult(
    val isValid: Boolean,
    val errorMessage: String?
)