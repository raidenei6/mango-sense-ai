package com.example.mangosenseai.network

import com.google.gson.GsonBuilder
import okhttp3.Interceptor
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import java.io.IOException
import java.util.concurrent.TimeUnit

interface ApiService {
    @Multipart
    @POST("upload-image")
    suspend fun uploadImage(
        @Part file: MultipartBody.Part
    ): UploadResponse

    @Multipart
    @POST("classify-image")
    suspend fun classifyImage(
        @Part file: MultipartBody.Part
    ): ClassifyResponse

    companion object {
        private const val BASE_URL = "https://fastapi-raiden-ei.vercel.app/"

        fun create(): ApiService {
            val logger = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }

            val htmlCheckInterceptor = Interceptor { chain ->
                val response = chain.proceed(chain.request())
                val contentType = response.body?.contentType()?.toString()?.lowercase() ?: ""
                if (contentType.contains("text/html")) {
                    throw IOException("Server returned HTML page instead of JSON. Please disable Vercel Deployment Protection in Vercel project settings.")
                }
                response
            }

            val client = OkHttpClient.Builder()
                .addInterceptor(htmlCheckInterceptor)
                .addInterceptor(logger)
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build()

            val gson = GsonBuilder()
                .setLenient()
                .create()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()
                .create(ApiService::class.java)
        }
    }
}
