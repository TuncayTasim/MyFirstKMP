package com.example.myfirstkmp.data.repositories.interfaces

import com.example.myfirstkmp.data.models.Category
import kotlinx.coroutines.flow.Flow

interface CategoriesRepository {
    fun getAllCategories(): Flow<List<Category>>
}