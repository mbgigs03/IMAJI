package com.learn.imajireborn.connect

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val BASE_URL = "https://egjrnxyyzfebtsijkgzy.supabase.co/"
    private const val API_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImVnanJueHl5emZlYnRzaWprZ3p5Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NDE3NDk0MjksImV4cCI6MjA1NzMyNTQyOX0.-5-WzEzUNrugyRp6FCaRpQwO54gMIF6Rmi3bJ0dPexI"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)     // ⏱ waktu tunggu koneksi
        .readTimeout(60, TimeUnit.SECONDS)        // ⏱ waktu baca respons
        .writeTimeout(60, TimeUnit.SECONDS)       // ⏱ waktu kirim data (upload besar)
        .addInterceptor { chain ->
            val request = chain.request()
            val builder = request.newBuilder()
                .addHeader("apikey", API_KEY)
                .addHeader("Authorization", "Bearer $API_KEY")

            // Hanya tambahkan Content-Type JSON jika bukan multipart
            val contentType = request.body?.contentType()?.toString()
            if (contentType == null || !contentType.contains("multipart")) {
                builder.addHeader("Content-Type", "application/json")
            }

            chain.proceed(builder.build())
        }
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    val api: SupabaseApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .client(client)
        .build()
        .create(SupabaseApi::class.java)

    val storage: SupabaseApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SupabaseApi::class.java)
    }
}
