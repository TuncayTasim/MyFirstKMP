package com.example.myfirstkmp.data.repositories.interfaces

import dev.gitlive.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow

sealed interface AuthError {
    data object InvalidCredentials : AuthError
    data object NetworkIssue : AuthError
    data class Unknown(val exception: Throwable) : AuthError
}

sealed interface AuthResult {
    data object Success : AuthResult
    data class Failure(val error: AuthError) : AuthResult
}

interface AuthRepository {
    val currentUser: FirebaseUser?
    val authState: Flow<FirebaseUser?>
    suspend fun signIn(email: String, password: String): AuthResult
    suspend fun signUp(email: String, password: String): AuthResult
    suspend fun signOut()
}
