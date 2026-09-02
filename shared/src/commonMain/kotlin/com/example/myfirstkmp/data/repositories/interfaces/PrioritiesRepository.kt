package com.example.myfirstkmp.data.repositories.interfaces

import com.example.myfirstkmp.data.models.Priority
import kotlinx.coroutines.flow.Flow

interface PrioritiesRepository {
    fun getAllPriorities(): Flow<List<Priority>>
}