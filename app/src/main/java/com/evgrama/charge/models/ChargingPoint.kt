package com.evgrama.charge.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ChargingPoint(
    val pointId: String = "",
    val hostId: String = "",
    val hostName: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val socketType: String = "15A",
    val pricePerHour: Double = 0.0,
    val available: Boolean = true
) : Parcelable
