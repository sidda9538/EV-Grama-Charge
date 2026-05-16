package com.evgrama.charge.repositories

import com.evgrama.charge.firebase.FirebaseService
import com.evgrama.charge.models.ChargingPoint
import com.evgrama.charge.utils.Constants
import kotlinx.coroutines.tasks.await

class ChargingPointRepository {
    suspend fun addPoint(point: ChargingPoint): Result<String> {
        return runCatching {
            val ref = FirebaseService.db.collection(Constants.COLLECTION_CHARGING_POINTS).document()
            val data = point.copy(pointId = ref.id)
            ref.set(data).await()
            ref.id
        }
    }

    suspend fun updatePoint(point: ChargingPoint): Result<Unit> {
        return runCatching {
            FirebaseService.db.collection(Constants.COLLECTION_CHARGING_POINTS)
                .document(point.pointId)
                .set(point)
                .await()
        }
    }

    suspend fun deletePoint(pointId: String): Result<Unit> {
        return runCatching {
            FirebaseService.db.collection(Constants.COLLECTION_CHARGING_POINTS)
                .document(pointId)
                .delete()
                .await()
        }
    }

    suspend fun getPoint(pointId: String): Result<ChargingPoint> {
        return runCatching {
            val snap = FirebaseService.db.collection(Constants.COLLECTION_CHARGING_POINTS)
                .document(pointId)
                .get()
                .await()
            snap.toObject(ChargingPoint::class.java)
                ?.copy(pointId = pointId)
                ?: throw IllegalStateException("Charging point not found")
        }
    }

    suspend fun listAllPoints(): Result<List<ChargingPoint>> {
        return runCatching {
            val snaps = FirebaseService.db.collection(Constants.COLLECTION_CHARGING_POINTS)
                .get()
                .await()
            snaps.documents.mapNotNull { it.toObject(ChargingPoint::class.java)?.copy(pointId = it.id) }
        }
    }

    suspend fun listHostPoints(hostId: String): Result<List<ChargingPoint>> {
        return runCatching {
            val snaps = FirebaseService.db.collection(Constants.COLLECTION_CHARGING_POINTS)
                .whereEqualTo("hostId", hostId)
                .get()
                .await()
            snaps.documents.mapNotNull { it.toObject(ChargingPoint::class.java)?.copy(pointId = it.id) }
        }
    }

    suspend fun setAvailability(pointId: String, available: Boolean): Result<Unit> {
        return runCatching {
            FirebaseService.db.collection(Constants.COLLECTION_CHARGING_POINTS)
                .document(pointId)
                .update("available", available)
                .await()
        }
    }
}
