package com.evgrama.charge.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object FirebaseService {
    val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    val db: FirebaseFirestore by lazy {
        val instance = FirebaseFirestore.getInstance()
        // Try to force connection
        instance.enableNetwork()
        instance
    }
}
