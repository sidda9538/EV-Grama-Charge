package com.evgrama.charge.repositories

import com.evgrama.charge.firebase.FirebaseService
import com.google.firebase.auth.AuthResult
import kotlinx.coroutines.tasks.await

class AuthRepository {
    suspend fun login(email: String, password: String): Result<AuthResult> {
        return runCatching {
            FirebaseService.auth.signInWithEmailAndPassword(email, password).await()
        }
    }

    suspend fun register(email: String, password: String): Result<AuthResult> {
        return runCatching {
            FirebaseService.auth.createUserWithEmailAndPassword(email, password).await()
        }
    }

    fun logout() {
        FirebaseService.auth.signOut()
    }

    fun currentUid(): String? = FirebaseService.auth.currentUser?.uid
}
