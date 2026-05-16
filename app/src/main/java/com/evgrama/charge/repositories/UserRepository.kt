package com.evgrama.charge.repositories

import com.evgrama.charge.firebase.FirebaseService
import com.evgrama.charge.models.UserProfile
import com.evgrama.charge.utils.Constants
import kotlinx.coroutines.tasks.await

class UserRepository {
    suspend fun saveProfile(profile: UserProfile): Result<Unit> {
        return runCatching {
            FirebaseService.db.collection(Constants.COLLECTION_USERS)
                .document(profile.uid)
                .set(profile)
                .await()
        }
    }

    suspend fun getProfile(uid: String): Result<UserProfile> {
        return runCatching {
            // Force fetch from server to check if we are actually online
            val snap = FirebaseService.db.collection(Constants.COLLECTION_USERS)
                .document(uid)
                .get(com.google.firebase.firestore.Source.DEFAULT)
                .await()
            
            if (!snap.exists()) {
                UserProfile(uid = uid)
            } else {
                snap.toObject(UserProfile::class.java) ?: UserProfile(uid = uid)
            }
        }.onFailure {
            it.printStackTrace()
        }
    }
}
