package com.example.weather.ui.custom

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weather.data.CustomPage
import com.example.weather.network.CustomPageApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream

class CustomPageViewModel : ViewModel() {
    private val api = CustomPageApi.service

    // Eigene Json-Instanz für die Serialisierung (vermeidet Zugriffsfehler)
    private val json = Json { ignoreUnknownKeys = true }

    // Die Liste aller Seiten (Dynamisch aus der DB!)
    private val _pages = MutableStateFlow<List<CustomPage>>(emptyList())
    val visiblePages = _pages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    init {
        loadPages()
    }

    fun loadPages() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Holt ALLES aus der DB: Kühlschrank, Gewürze, Werkzeug...
                val result = api.getAllPages()
                _pages.value = result
            } catch (e: Exception) {
                Log.e("CustomPageVM", "Error loading pages", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Seite erstellen (JSON + Bild Upload)
    fun createPage(page: CustomPage, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                // FIX: Wir nutzen hier direkt die lokale Json-Instanz
                val pageJson = json.encodeToString(page)

                val pagePart = pageJson.toRequestBody("application/json".toMediaTypeOrNull())

                var imagePart: MultipartBody.Part? = null
                if (page.localImageUploadPath != null) {
                    val file = File(page.localImageUploadPath!!)
                    // Prüfen, ob Datei existiert
                    if (file.exists()) {
                        val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                        imagePart = MultipartBody.Part.createFormData("image", file.name, requestFile)
                    }
                }

                api.createPage(pagePart, imagePart)
                loadPages() // Liste aktualisieren
                onSuccess()
            } catch (e: Exception) {
                Log.e("CustomPageVM", "Error creating page", e)
            }
        }
    }

    // Hilfsfunktion: Bild temporär speichern für Upload
    fun saveImageToCache(context: Context, uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val file = File(context.cacheDir, "temp_upload_${System.currentTimeMillis()}.jpg")
            val outputStream = FileOutputStream(file)
            inputStream?.copyTo(outputStream)
            file.absolutePath
        } catch (e: Exception) {
            Log.e("CustomPageVM", "Error saving image to cache", e)
            null
        }
    }

    fun updatePage(page: CustomPage) {
        viewModelScope.launch {
            try {
                // Wir senden einfach das aktualisierte Page-Objekt als JSON
                api.updatePage(page.id, page)
                loadPages() // Liste neu laden, damit Änderungen sofort sichtbar sind
            } catch (e: Exception) {
                Log.e("CustomPageVM", "Error updating page", e)
            }
        }
    }
}