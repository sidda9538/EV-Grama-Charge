package com.evgrama.charge.models

import com.google.firebase.Timestamp

data class Booking(
    val bookingId: String = "",
    val userId: String = "",
    val pointId: String = "",
    val hostId: String = "",
    val hostName: String = "",
    val pointHostName: String = "",
    val bookingTime: Timestamp? = null,
    val slotStartTime: Timestamp? = null,
    val slotEndTime: Timestamp? = null
)
