package com.example.myfirstkmp.data.repositories.interfaces

import com.example.myfirstkmp.data.models.Quote

interface QuoteRepository {
    suspend fun getQuoteOfTheDay(): Result<Quote>
}
