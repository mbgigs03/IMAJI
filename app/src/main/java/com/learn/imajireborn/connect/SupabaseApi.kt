package com.learn.imajireborn.connect

import com.learn.imajireborn.models.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface SupabaseApi {

    @GET("rest/v1/notifications")
    suspend fun getNotifications(
        @Query("user_id") userId: String,
        @Query("order") order: String = "created_at.desc"
    ): List<Notification>

    @PATCH("rest/v1/notifications")
    suspend fun markAsRead(
        @Query("id") id: String,
        @Body body: Map<String, Any>
    ): Response<Unit>

    // 🔹 AUTH
    @POST("auth/v1/signup")
    suspend fun registerUser(@Body request: RegisterRequest): LoginResponse

    @POST("auth/v1/token?grant_type=password")
    suspend fun loginUser(@Body request: LoginRequest): LoginResponse

    // 🔹 TEMPLATES & STEPS
    @GET("rest/v1/template_gambar?select=*")
    suspend fun getTemplates(): List<TemplateGambar>

    @GET("rest/v1/step?select=*")
    suspend fun getStepsByTemplate(
        @Query("template_name") templateName: String  // contoh: eq.kucing
    ): List<StepResponse>

    @Multipart
    @POST("functions/v1/upload-image")
    suspend fun uploadImageViaEdgeFunction(
        @Part file: MultipartBody.Part,
        @Part("user_id") userId: RequestBody,
        @Part("file_name") fileName: RequestBody
    ): Response<UploadImageResponse>

    @GET("rest/v1/latihan_result")
    suspend fun getGalleryImagesByUser(
        @Query("user_id") userId: String,
        @Query("select") select: String = "id, image_url, created_at",
        @Query("order") order: String = "created_at.desc"
    ): List<LatihanResult>


    @Multipart
    @POST("storage/v1/object/{bucket}/{path}")
    suspend fun uploadTemplateToStorage(
        @Path("bucket") bucket: String,
        @Path("path", encoded = true) path: String,
        @Part file: MultipartBody.Part
    ): Response<ResponseBody>

    // 🔹 CUSTOM TABLES
    @POST("rest/v1/user_profile")
    suspend fun createUserProfile(@Body profile: UserProfile): Response<Unit>

    @POST("rest/v1/latihan_result")
    suspend fun saveLatihanResult(@Body result: List<LatihanResult>): Response<ResponseBody>

    @POST("rest/v1/notifications")
    suspend fun postNotification(@Body data: Notification): Response<Void>

    @POST("upload-template") // ganti sesuai nama edge function-mu
    suspend fun uploadTemplate(@Body request: TemplateUploadRequest): Response<ResponseBody>

    @POST("rest/v1/templates")
    suspend fun createTemplate(@Body template: TemplateGambar): Response<Void>

}

data class StepResponse(
    val step_number: Int,
    val description: String,
    val file_step: String
)
