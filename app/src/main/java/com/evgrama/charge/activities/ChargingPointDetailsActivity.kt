package com.evgrama.charge.activities

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.evgrama.charge.databinding.ActivityPointDetailsBinding
import com.evgrama.charge.repositories.AuthRepository
import com.evgrama.charge.repositories.BookingRepository
import com.evgrama.charge.repositories.ChargingPointRepository
import com.evgrama.charge.utils.Constants
import com.evgrama.charge.utils.GeoUtils
import com.evgrama.charge.workers.SlotReminderWorker
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class ChargingPointDetailsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPointDetailsBinding

    private val chargingRepo = ChargingPointRepository()
    private val bookingRepo = BookingRepository()
    private val authRepo = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPointDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val pointId = intent.getStringExtra(Constants.EXTRA_POINT_ID)
        if (pointId.isNullOrBlank()) {
            finish()
            return
        }

        binding.progress.visibility = View.VISIBLE
        lifecycleScope.launch {
            val pointRes = chargingRepo.getPoint(pointId)
            binding.progress.visibility = View.GONE

            pointRes.onFailure {
                Toast.makeText(this@ChargingPointDetailsActivity, it.message ?: "Failed", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }
            val point = pointRes.getOrThrow()
            binding.tvHost.text = point.hostName
            binding.tvSocket.text = "Socket: ${point.socketType}"
            binding.tvPrice.text = "Price: ₹${point.pricePerHour}/hr"

            binding.tvAvailability.text = if (point.available) "Available" else "Busy"
            binding.tvAvailability.setBackgroundResource(
                if (point.available) com.evgrama.charge.R.drawable.bg_badge_available else com.evgrama.charge.R.drawable.bg_badge_busy
            )

            binding.tvSpeed.text = when (point.socketType.trim().uppercase()) {
                "5A" -> "Estimated speed: Slow (household socket)"
                else -> "Estimated speed: Medium (15A socket)"
            }

            // Distance from current location (best-effort)
            runCatching {
                val fused = LocationServices.getFusedLocationProviderClient(this@ChargingPointDetailsActivity)
                fused.lastLocation.addOnSuccessListener { loc ->
                    if (loc != null) {
                        val km = GeoUtils.distanceKm(loc.latitude, loc.longitude, point.latitude, point.longitude)
                        binding.tvDistance.text = "Distance: ${String.format("%.2f", km)} km"
                    }
                }
            }

            binding.btnReserve.isEnabled = point.available
            binding.btnReserve.setOnClickListener {
                val uid = authRepo.currentUid()
                if (uid.isNullOrBlank()) {
                    Toast.makeText(this@ChargingPointDetailsActivity, "Please login again", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                reserve(uid, pointId)
            }
        }
    }

    private fun reserve(uid: String, pointId: String) {
        binding.progress.visibility = View.VISIBLE
        binding.btnReserve.isEnabled = false

        lifecycleScope.launch {
            val pointRes = chargingRepo.getPoint(pointId)
            if (pointRes.isFailure) {
                binding.progress.visibility = View.GONE
                binding.btnReserve.isEnabled = true
                Toast.makeText(this@ChargingPointDetailsActivity, pointRes.exceptionOrNull()?.message ?: "Failed", Toast.LENGTH_SHORT).show()
                return@launch
            }

            val bookingRes = bookingRepo.createOneHourBooking(uid, pointRes.getOrThrow())
            binding.progress.visibility = View.GONE

            bookingRes.onSuccess {
                Toast.makeText(this@ChargingPointDetailsActivity, "Booked 1-hour slot!", Toast.LENGTH_SHORT).show()
                scheduleReminder()
                finish()
            }.onFailure {
                binding.btnReserve.isEnabled = true
                Toast.makeText(this@ChargingPointDetailsActivity, it.message ?: "Booking failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun scheduleReminder() {
        // Simulation: schedule a notification 10 minutes from now
        val data = Data.Builder()
            .putString("message", "Your charging slot starts in 10 minutes")
            .build()

        val request = OneTimeWorkRequestBuilder<SlotReminderWorker>()
            .setInputData(data)
            .setInitialDelay(10, TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(this).enqueue(request)
    }
}
