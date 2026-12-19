package com.example.agrisenseai.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.core.content.FileProvider
import com.example.agrisenseai.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

class LocalImageManager(private val context: Context) {

    private val plantImagesDir: File
        get() = File(context.filesDir, DIR_PLANT_IMAGES).apply {
            if (!exists()) mkdirs()
        }

    private val cameraCacheDir: File
        get() = File(context.cacheDir, DIR_CAMERA_TEMP).apply {
            if (!exists()) mkdirs()
        }

    /**
     * Membuat URI sementara yang aman via FileProvider untuk ActivityResultContracts.TakePicture().
     */
    fun createTempCameraUri(): Uri {
        val tempFile = File(cameraCacheDir, "capture_${System.currentTimeMillis()}.jpg")
        val authority = "${BuildConfig.APPLICATION_ID}.fileprovider"
        return FileProvider.getUriForFile(context, authority, tempFile)
    }

    /**
     * Menyimpan salinan gambar (dikompresi agar hemat ruang) ke Local File Storage (context.filesDir)
     * dan mengembalikan path absolut berkas tersebut untuk disimpan di kolom local_image_path.
     */
    suspend fun saveImageToInternalStorage(sourceUri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val bitmap = decodeSampledBitmap(sourceUri, MAX_STORED_DIMENSION) ?: return@withContext null
            val destFile = File(plantImagesDir, "plant_${System.currentTimeMillis()}.jpg")
            FileOutputStream(destFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY_STORAGE, out)
            }
            bitmap.recycle()
            destFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Menghapus berkas foto lokal saat data tanaman dihapus atau fotonya diganti (REQ-08, REQ-09).
     */
    suspend fun deleteLocalImage(filePath: String?): Boolean = withContext(Dispatchers.IO) {
        if (filePath.isNullOrBlank()) return@withContext false
        try {
            val file = File(filePath)
            if (file.exists() && file.canonicalPath.startsWith(context.filesDir.canonicalPath)) {
                file.delete()
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Mengubah gambar dari URI menjadi string Base64 JPEG yang sudah di-resize (max 1024px)
     * agar cepat diunggah dan aman di bawah limit payload 10MB backend Express.
     */
    suspend fun encodeUriToBase64(sourceUri: Uri): Pair<String, String>? = withContext(Dispatchers.IO) {
        try {
            val bitmap = decodeSampledBitmap(sourceUri, MAX_AI_DIMENSION) ?: return@withContext null
            val outputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY_AI, outputStream)
            bitmap.recycle()

            val bytes = outputStream.toByteArray()
            val base64String = Base64.encodeToString(bytes, Base64.NO_WRAP)
            base64String to MIME_TYPE_JPEG
        } catch (_: Exception) {
            null
        }
    }


}