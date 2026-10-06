package com.example.myfirstkmp.di

import com.example.myfirstkmp.data.ReminderDatabase
import com.example.myfirstkmp.data.repositories.implementations.CategoriesRepositoryImplementation
import com.example.myfirstkmp.data.repositories.implementations.PrioritiesRepositoryImplementation
import com.example.myfirstkmp.data.repositories.implementations.RemindersRepositoryImplementation
import com.example.myfirstkmp.data.repositories.interfaces.CategoriesRepository
import com.example.myfirstkmp.data.repositories.interfaces.PrioritiesRepository
import com.example.myfirstkmp.data.repositories.interfaces.RemindersRepository
import com.example.myfirstkmp.viewModels.AddReminderViewModel
import com.example.myfirstkmp.viewModels.RemindersViewModel
import com.example.myfirstkmp.viewModels.UpdateReminderViewModel
import com.example.myfirstkmp.data.repositories.implementations.QuoteRepositoryImplementation
import com.example.myfirstkmp.data.repositories.interfaces.QuoteRepository
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

fun RemindersModule(database: ReminderDatabase) = module {
    singleOf(:: RemindersRepositoryImplementation) bind RemindersRepository::class
    singleOf(:: CategoriesRepositoryImplementation) bind CategoriesRepository::class
    singleOf(:: PrioritiesRepositoryImplementation) bind PrioritiesRepository::class
    singleOf(:: QuoteRepositoryImplementation) bind QuoteRepository::class

    single { database.reminderDao() }
    single { database.categoryDao() }
    single { database.priorityDao() }

    viewModelOf(::RemindersViewModel)
    viewModelOf(::AddReminderViewModel)
    viewModelOf(::UpdateReminderViewModel)
}