package com.example.myfirstkmp.data.daos

import androidx.room.Dao
import androidx.room.Query
import com.example.myfirstkmp.data.models.Category
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories")
    fun getAllCategories(): Flow<List<Category>>
}