package com.example.myfirstkmp.di

import com.example.myfirstkmp.data.repositories.implementations.AuthRepositoryImpl
import com.example.myfirstkmp.data.repositories.interfaces.AuthRepository
import com.example.myfirstkmp.viewModels.AuthViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val AuthModule = module {
    singleOf(:: AuthRepositoryImpl) bind AuthRepository::class

    viewModelOf(::AuthViewModel)
}