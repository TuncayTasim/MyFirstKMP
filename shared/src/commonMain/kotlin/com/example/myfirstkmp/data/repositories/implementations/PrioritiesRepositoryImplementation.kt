package com.example.myfirstkmp.data.repositories.implementations

import com.example.myfirstkmp.data.daos.PriorityDao
import com.example.myfirstkmp.data.models.Priority
import com.example.myfirstkmp.data.repositories.interfaces.PrioritiesRepository
import kotlinx.coroutines.flow.Flow

class PrioritiesRepositoryImplementation(private  val priorityDao: PriorityDao) :
    PrioritiesRepository {
    override fun getAllPriorities(): Flow<List<Priority>> {
        return priorityDao.getAllPriorities()
    }
}