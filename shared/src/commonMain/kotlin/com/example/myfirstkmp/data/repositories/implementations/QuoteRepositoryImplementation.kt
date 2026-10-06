package com.example.myfirstkmp.data.repositories.implementations

import com.example.myfirstkmp.data.models.Quote
import com.example.myfirstkmp.data.repositories.interfaces.QuoteRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class QuoteRepositoryImplementation : QuoteRepository {
    
    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
    }

    override suspend fun getQuoteOfTheDay(): Result<Quote> {
        return try {
            val response: List<Quote> = client.get("https://zenquotes.io/api/today").body()
            if (response.isNotEmpty()) {
                Result.success(response.first())
            } else {
                Result.failure(Exception("No quotes returned"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
