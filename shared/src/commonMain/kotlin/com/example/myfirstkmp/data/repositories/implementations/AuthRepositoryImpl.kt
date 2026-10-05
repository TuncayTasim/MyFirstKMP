package com.example.myfirstkmp.data.repositories.implementations

import com.example.myfirstkmp.data.repositories.interfaces.AuthError
import com.example.myfirstkmp.data.repositories.interfaces.AuthRepository
import com.example.myfirstkmp.data.repositories.interfaces.AuthResult
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.FirebaseUser
import dev.gitlive.firebase.auth.auth
import kotlinx.coroutines.flow.Flow

class AuthRepositoryImpl : AuthRepository {

    private val auth = Firebase.auth

    override val currentUser: FirebaseUser?
        get() = auth.currentUser

    override val authState: Flow<FirebaseUser?>
        get() = auth.authStateChanged

    override suspend fun signIn(email: String, password: String): AuthResult {
        return try {
            auth.signInWithEmailAndPassword(email, password)
            AuthResult.Success
        } catch (e: Exception) {
            AuthResult.Failure(parseAuthError(e))
        }
    }

    override suspend fun signUp(email: String, password: String): AuthResult {
        return try {
            auth.createUserWithEmailAndPassword(email, password)
            AuthResult.Success
        } catch (e: Exception) {
            AuthResult.Failure(parseAuthError(e))
        }
    }

    override suspend fun signOut() {
        auth.signOut()
    }

    private fun parseAuthError(e: Exception): AuthError {
        val message = e.message?.lowercase() ?: ""
        return when {
            message.contains("invalid") || message.contains("password") || message.contains("user not found") -> AuthError.InvalidCredentials
            message.contains("network") || message.contains("offline") -> AuthError.NetworkIssue
            else -> AuthError.Unknown(e)
        }
    }
}
