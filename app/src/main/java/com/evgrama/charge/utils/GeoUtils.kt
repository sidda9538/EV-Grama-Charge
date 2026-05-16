package com.evgrama.charge.utils

import android.location.Location

object GeoUtils {
    fun distanceKm(fromLat: Double, fromLng: Double, toLat: Double, toLng: Double): Double {
        val results = FloatArray(1)
        Location.distanceBetween(fromLat, fromLng, toLat, toLng, results)
        return (results[0] / 1000.0)
    }
}
