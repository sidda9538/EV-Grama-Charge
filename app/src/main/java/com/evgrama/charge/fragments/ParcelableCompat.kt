package com.evgrama.charge.fragments

import android.os.Build
import android.os.Bundle
import android.os.Parcelable

// Helper to keep code beginner-friendly across API levels.
inline fun <reified T : Parcelable> Bundle.getParcelableCompat(key: String): T? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        getParcelable(key, T::class.java)
    } else {
        @Suppress("DEPRECATION")
        getParcelable(key)
    }
}

fun Bundle.putParcelableCompat(key: String, value: Parcelable?) {
    putParcelable(key, value)
}
