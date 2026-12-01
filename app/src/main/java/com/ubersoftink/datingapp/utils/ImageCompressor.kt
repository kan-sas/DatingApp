package com.ubersoftink.datingapp.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import javax.inject.Inject

class ImageCompressor @Inject constructor(
    @ApplicationContext private val context: Context
) {
    suspend fun compressToWebP(uri: Uri, maxDimension: Int = 1080, quality: Int = 82): File? =
        withContext(Dispatchers.IO) {
            try {
                // 1. Декодируем Uri в Bitmap
                val originalBitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val source = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                        decoder.isMutableRequired = true
                    }
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }

                // 2. Вычисляем новые размеры с сохранением пропорций
                val ratio = minOf(
                    maxDimension.toFloat() / originalBitmap.width,
                    maxDimension.toFloat() / originalBitmap.height
                )
                val finalBitmap = if (ratio < 1f) {
                    val width = (originalBitmap.width * ratio).toInt()
                    val height = (originalBitmap.height * ratio).toInt()
                    Bitmap.createScaledBitmap(originalBitmap, width, height, true)
                } else {
                    originalBitmap
                }

                // 3. Сохраняем во временный файл в формате WebP
                val tempFile = File(context.cacheDir, "avatar_${UUID.randomUUID()}.webp")
                FileOutputStream(tempFile).use { out ->
                    val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        Bitmap.CompressFormat.WEBP_LOSSY
                    } else {
                        @Suppress("DEPRECATION")
                        Bitmap.CompressFormat.WEBP
                    }
                    finalBitmap.compress(format, quality, out)
                }

                if (finalBitmap != originalBitmap) originalBitmap.recycle()
                originalBitmap.recycle()

                tempFile
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
}