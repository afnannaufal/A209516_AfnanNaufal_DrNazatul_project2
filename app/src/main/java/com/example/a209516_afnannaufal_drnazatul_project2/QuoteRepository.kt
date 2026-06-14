package com.example.a209516_afnannaufal_drnazatul_project2

class QuoteRepository {
    suspend fun getRandomQuote(): QuoteResponse? {
        return try {
            val result = RetrofitInstance.api.getRandomQuote()
            result.firstOrNull()
        } catch (e: Exception) {
            null
        }
    }
}