package com.palmettodentalstudio.smile.core.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.core.net.toUri
import androidx.exifinterface.media.ExifInterface
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Normalizes a captured/picked smile photo before it is queued for upload:
 * corrects orientation from EXIF, compresses to a bounded max dimension and
 * JPEG quality (configurable), and writes the result to a fresh file that
 * carries no EXIF metadata at all (avoids re-leaking GPS/device data — see
 * product spec section 13, "strip unnecessary EXIF metadata").
 */
@Singleton
class ImageProcessor @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun process(sourceUri: Uri, config: ProcessingConfig = ProcessingConfig()): ProcessedImage =
        withContext(Dispatchers.IO) {
            val mimeType = context.contentResolver.getType(sourceUri)
            if (mimeType != null && mimeType !in SUPPORTED_PHOTO_MIME_TYPES) {
                throw UnsupportedPhotoTypeException()
            }

            val bytes = context.contentResolver.openInputStream(sourceUri)?.use { it.readBytes() }
                ?: error("Unable to read photo")

            if (bytes.size > config.maxSourceBytes) {
                throw PhotoTooLargeException()
            }

            val orientation = readOrientation(bytes)
            val decoded = decodeSampled(bytes, config.maxDimensionPx)
            val rotated = applyOrientation(decoded, orientation)

            val outputDir = File(context.cacheDir, "smile_photos").apply { mkdirs() }
            val outputFile = File(outputDir, "smile_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outputFile).use { stream ->
                rotated.compress(Bitmap.CompressFormat.JPEG, config.jpegQuality, stream)
            }
            if (rotated !== decoded) decoded.recycle()
            rotated.recycle()

            ProcessedImage(uri = outputFile.toUri(), sizeBytes = outputFile.length())
        }

    fun deleteProcessedFile(uri: Uri) {
        uri.path?.let { File(it).takeIf { file -> file.exists() }?.delete() }
    }

    private fun readOrientation(bytes: ByteArray): Int =
        runCatching {
            ExifInterface(bytes.inputStream()).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

    private fun decodeSampled(bytes: ByteArray, maxDimensionPx: Int): Bitmap {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)

        var sampleSize = 1
        while (bounds.outWidth / sampleSize > maxDimensionPx || bounds.outHeight / sampleSize > maxDimensionPx) {
            sampleSize *= 2
        }

        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
            ?: error("Unable to decode photo")
    }

    private fun applyOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}

data class ProcessingConfig(
    val maxDimensionPx: Int = 1600,
    val jpegQuality: Int = 85,
    val maxSourceBytes: Long = MAX_SOURCE_PHOTO_BYTES,
)

data class ProcessedImage(
    val uri: Uri,
    val sizeBytes: Long,
)

class UnsupportedPhotoTypeException : Exception("Unsupported photo file type")
class PhotoTooLargeException : Exception("Photo exceeds the maximum allowed size")

/** Configurable ceiling enforced before compression is even attempted (product spec: "Configurable maximum file size"). */
const val MAX_SOURCE_PHOTO_BYTES: Long = 25L * 1024 * 1024

val SUPPORTED_PHOTO_MIME_TYPES = setOf(
    "image/jpeg",
    "image/png",
    "image/heic",
    "image/heif",
    "image/webp",
)
