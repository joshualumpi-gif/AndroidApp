package com.example.weather.network

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

// Gleiche IP wie bei den anderen Services (.92)
private const val CUSTOM_BASE_URL = "http://192.168.178.80:8083/api/"
private val json = Json {
    ignoreUnknownKeys = true
    isLenient = true
}

private val loggingInterceptor = HttpLoggingInterceptor().apply {
    level = HttpLoggingInterceptor.Level.BODY
}

private val httpClient = OkHttpClient.Builder()
    .addInterceptor(loggingInterceptor)
    .build()

private val customRetrofit: Retrofit = Retrofit.Builder()
    .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
    .baseUrl(CUSTOM_BASE_URL)
    .client(httpClient)
    .build()
