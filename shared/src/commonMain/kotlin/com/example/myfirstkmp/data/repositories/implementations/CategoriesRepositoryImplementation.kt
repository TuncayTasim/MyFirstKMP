package com.example.myfirstkmp.data.repositories.implementations

import com.example.myfirstkmp.data.daos.CategoryDao
import com.example.myfirstkmp.data.models.Category
import com.example.myfirstkmp.data.repositories.interfaces.CategoriesRepository
import kotlinx.coroutines.flow.Flow

class CategoriesRepositoryImplementation(private  val categoryDao: CategoryDao) :
    CategoriesRepository {
    override fun getAllCategories(): Flow<List<Category>> {
        return categoryDao.getAllCategories()
    }
}