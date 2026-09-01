package com.example.myfirstkmp.data.daos

import androidx.room.Dao
import androidx.room.Query
import com.example.myfirstkmp.data.models.Priority
import kotlinx.coroutines.flow.Flow

@Dao
interface PriorityDao {
    @Query("SELECT * FROM priorities")
    fun getAllPriorities(): Flow<List<Priority>>
}