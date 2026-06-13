package com.example.weather.network

import com.example.weather.data.CustomPage
import com.example.weather.data.GenericItem
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Retrofit
import retrofit2.http.*

interface CustomPageApiService {

    // --- SEITEN ---
    @GET("pages")
    suspend fun getAllPages(): List<CustomPage>

    @Multipart
    @POST("pages")
    suspend fun createPage(
        @Part("page") pageJson: RequestBody,
        @Part image: MultipartBody.Part?
    ): CustomPage

    @DELETE("pages/{id}")
    suspend fun deletePage(@Path("id") id: Long)

    // --- ITEMS ---
    @GET("pages/{pageId}/items")
    suspend fun getItemsForPage(@Path("pageId") pageId: Long?): List<GenericItem>

    @POST("items")
    suspend fun addItem(@Body item: GenericItem): GenericItem

    @PUT("items/{id}")
    suspend fun updateItem(@Path("id") id: Long, @Body item: GenericItem): GenericItem

    @DELETE("items/{id}")
    suspend fun deleteItem(@Path("id") id: Long)

    // --- KORRIGIERT: "custom/" entfernt, da es schon in der BASE_URL ist ---
    @PUT("pages/{id}")
    suspend fun updatePage(@Path("id") id: Long, @Body page: CustomPage): CustomPage
}

object CustomPageApi {
    // Sicherstellen, dass die IP stimmt und der Pfad auf /api/custom/ endet
    private const val BASE_URL = "http://192.168.178.80:8083/api/custom/"

    // JSON Konfiguration, die unbekannte Felder ignoriert (WICHTIG!)
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    val service: CustomPageApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(CustomPageApiService::class.java)
    }
}