package com.example.bystudents4students

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.common.FileUtil
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * NSFW детектор - Binary classification (UINT8 квантизовани модел)
 */
class NSFWDetector(context: Context) {

    private var interpreter: Interpreter? = null

    init {
        try {
            Log.d("NSFWDetector", "Покушавам да учитам модел...")

            val modelFile = FileUtil.loadMappedFile(context, "NSFW.tflite")
            Log.d("NSFWDetector", "Модел учитан, величина: ${modelFile.capacity()} bytes")

            val options = Interpreter.Options().apply {
                setNumThreads(4)
            }
            interpreter = Interpreter(modelFile, options)

            val inputTensor = interpreter?.getInputTensor(0)
            val outputTensor = interpreter?.getOutputTensor(0)

            Log.d("NSFWDetector", "Input shape: ${inputTensor?.shape()?.contentToString()}")
            Log.d("NSFWDetector", "Input data type: ${inputTensor?.dataType()}")
            Log.d("NSFWDetector", "Output shape: ${outputTensor?.shape()?.contentToString()}")
            Log.d("NSFWDetector", "Output data type: ${outputTensor?.dataType()}")
            Log.d("NSFWDetector", "Модел успешно иницијализован!")

        } catch (e: Exception) {
            Log.e("NSFWDetector", "Грешка при иницијализацији модела", e)
            e.printStackTrace()
        }
    }

    fun classifyImage(bitmap: Bitmap): NSFWResult? {
        try {
            Log.d("NSFWDetector", "Почетак класификације слике...")

            val interpreter = this.interpreter ?: return null

            // Припреми слику (224x224 RGB)
            val resizedBitmap = Bitmap.createScaledBitmap(bitmap, 224, 224, true)
            val inputBuffer = convertBitmapToByteBuffer(resizedBitmap)

            // Output је ByteBuffer за UINT8: [1, 2]
            val outputBuffer = ByteBuffer.allocateDirect(2)
            outputBuffer.order(ByteOrder.nativeOrder())

            Log.d("NSFWDetector", "Покрећем inference...")
            interpreter.run(inputBuffer, outputBuffer)
            Log.d("NSFWDetector", "Inference завршен!")

            // Прочитај UINT8 резултате и конвертуј у вероватноће
            outputBuffer.rewind()
            val safeScoreRaw = outputBuffer.get().toInt() and 0xFF  // 0-255
            val nsfwScoreRaw = outputBuffer.get().toInt() and 0xFF  // 0-255

            // Нормализуј на [0, 1]
            val safeScore = safeScoreRaw / 255.0f
            val nsfwScore = nsfwScoreRaw / 255.0f

            Log.d("NSFWDetector", "Резултати (raw): safe=$safeScoreRaw, nsfw=$nsfwScoreRaw")
            Log.d("NSFWDetector", "Резултати (normalized): safe=$safeScore, nsfw=$nsfwScore")

            val result = NSFWResult(
                safeScore = safeScore,
                nsfwScore = nsfwScore
            )

            Log.d("NSFWDetector", "Резултат: $result")
            return result

        } catch (e: Exception) {
            Log.e("NSFWDetector", "Грешка при класификацији", e)
            e.printStackTrace()
            return null
        }
    }

    fun isSafeForProfile(bitmap: Bitmap): Pair<Boolean, String?> {
        Log.d("NSFWDetector", "Провера безбедности слике...")

        val result = classifyImage(bitmap)

        if (result == null) {
            Log.e("NSFWDetector", "classifyImage вратио null!")
            return Pair(false, "Грешка при анализи слике")
        }

        // Threshold: ако је nsfwScore > 0.5, одбијамо
        val nsfwThreshold = 0.5f

        Log.d("NSFWDetector", """
            Threshold провера:
            - Safe: ${result.safeScore * 100}%
            - NSFW: ${result.nsfwScore * 100}%
            - Threshold: ${nsfwThreshold * 100}%
        """.trimIndent())

        return if (result.nsfwScore > nsfwThreshold) {
            Log.w("NSFWDetector", "Одбијено: NSFW садржај детектован")
            Pair(false, "Слика садржи неприкладан садржај. Користите професионалну профилну фотографију.")
        } else {
            Log.i("NSFWDetector", "Слика прошла валидацију!")
            Pair(true, null)
        }
    }

    private fun convertBitmapToByteBuffer(bitmap: Bitmap): ByteBuffer {
        val imageWidth = 224
        val imageHeight = 224
        val pixelSize = 3  // RGB

        // ByteBuffer за UINT8: 224 * 224 * 3 = 150,528 bytes
        val byteBuffer = ByteBuffer.allocateDirect(imageWidth * imageHeight * pixelSize)
        byteBuffer.order(ByteOrder.nativeOrder())

        val intValues = IntArray(imageWidth * imageHeight)
        bitmap.getPixels(intValues, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)

        // Попуни ByteBuffer са UINT8 вредностима (0-255)
        for (pixelValue in intValues) {
            // Екстрактуј RGB компоненте (0-255)
            byteBuffer.put(((pixelValue shr 16) and 0xFF).toByte())  // R
            byteBuffer.put(((pixelValue shr 8) and 0xFF).toByte())   // G
            byteBuffer.put((pixelValue and 0xFF).toByte())           // B
        }

        byteBuffer.rewind()
        return byteBuffer
    }

    fun close() {
        Log.d("NSFWDetector", "Затварам interpreter...")
        interpreter?.close()
    }
}

/**
 * Резултат NSFW класификације (Binary)
 */
data class NSFWResult(
    val safeScore: Float,    // Вероватноћа да је слика safe [0, 1]
    val nsfwScore: Float     // Вероватноћа да је слика NSFW [0, 1]
) {
    val isSafe: Boolean
        get() = nsfwScore <= 0.5f

    override fun toString(): String {
        return """
            NSFW Detection:
            - Safe: ${(safeScore * 100).toInt()}%
            - NSFW: ${(nsfwScore * 100).toInt()}%
            Is Safe: $isSafe
        """.trimIndent()
    }
}