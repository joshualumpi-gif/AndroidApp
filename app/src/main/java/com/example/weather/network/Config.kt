package com.example.weather.network

object Config {
    // Die EINZIGE Definition deiner URL
    const val BASE_URL = "http://192.168.178.80:8083"
    const val TEST_URL = "http://192.168.178.80:8083"

    fun getImageUrl(fileName: String?): String? {
        return if (!fileName.isNullOrEmpty()) {
            "${BASE_URL}/api/custom/images/$fileName"
        } else {
            null
        }
    }
}