package com.learn.imajireborn.utils

import android.content.Context
import android.net.Uri
import com.learn.imajireborn.connect.RetrofitClient
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

object SupabaseUploader {
    suspend fun uploadTemplateImageToStorage(
        context: Context,
        imageUri: Uri,
        fileName: String,
        userId: String // tambahkan argumen userId untuk keperluan fungsi
    ): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(imageUri)
            val imageBytes = inputStream?.readBytes() ?: return null

            val requestBody = imageBytes.toRequestBody("image/jpeg".toMediaTypeOrNull())
            val multipartBody = MultipartBody.Part.createFormData("file", fileName, requestBody)

            val userIdBody = userId.toRequestBody("text/plain".toMediaTypeOrNull())
            val fileNameBody = fileName.toRequestBody("text/plain".toMediaTypeOrNull())

            val response = RetrofitClient.api.uploadImageViaEdgeFunction(
                file = multipartBody,
                userId = userIdBody,
                fileName = fileNameBody
            )

            if (response.isSuccessful) {
                // URL dari edge function bisa saja dikembalikan di body, cek formatnya
                response.body()?.url
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

}
