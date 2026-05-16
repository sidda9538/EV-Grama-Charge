package com.evgrama.charge.repositories

import com.evgrama.charge.firebase.FirebaseService
import com.evgrama.charge.models.Booking
import com.evgrama.charge.models.ChargingPoint
import com.evgrama.charge.utils.Constants
import com.google.firebase.Timestamp
import kotlinx.coroutines.tasks.await

class BookingRepository {
    suspend fun createOneHourBooking(userId: String, point: ChargingPoint): Result<String> {
        return runCatching {
            val db = FirebaseService.db
            val pointRef = db.collection(Constants.COLLECTION_CHARGING_POINTS).document(point.pointId)
            val bookingRef = db.collection(Constants.COLLECTION_BOOKINGS).document()

            db.runTransaction { txn ->
                val pointSnap = txn.get(pointRef)
                val current = pointSnap.toObject(ChargingPoint::class.java)
                    ?: throw IllegalStateException("Charging point missing")
                if (!current.available) throw IllegalStateException("Charging point is busy")

                val now = Timestamp.now()
                val end = Timestamp(now.seconds + 3600, now.nanoseconds)
                val booking = Booking(
                    bookingId = bookingRef.id,
                    userId = userId,
                    pointId = point.pointId,
                    hostId = point.hostId,
                    hostName = point.hostName,
                    pointHostName = point.hostName,
                    bookingTime = now,
                    slotStartTime = now,
                    slotEndTime = end
                )
                txn.set(bookingRef, booking)
                txn.update(pointRef, "available", false)
                bookingRef.id
            }.await()
        }
    }

    suspend fun listUserBookings(userId: String): Result<List<Booking>> {
        return runCatching {
            val snaps = FirebaseService.db.collection(Constants.COLLECTION_BOOKINGS)
                .whereEqualTo("userId", userId)
                .get()
                .await()
            snaps.documents.mapNotNull { it.toObject(Booking::class.java)?.copy(bookingId = it.id) }
                .sortedByDescending { it.bookingTime?.seconds ?: 0 }
        }
    }

    suspend fun listHostBookings(hostId: String): Result<List<Booking>> {
        return runCatching {
            val snaps = FirebaseService.db.collection(Constants.COLLECTION_BOOKINGS)
                .whereEqualTo("hostId", hostId)
                .get()
                .await()
            snaps.documents.mapNotNull { it.toObject(Booking::class.java)?.copy(bookingId = it.id) }
                .sortedByDescending { it.bookingTime?.seconds ?: 0 }
        }
    }
}
