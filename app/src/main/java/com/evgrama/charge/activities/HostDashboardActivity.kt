package com.evgrama.charge.activities

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.evgrama.charge.adapters.BookingAdapter
import com.evgrama.charge.adapters.ChargingPointAdapter
import com.evgrama.charge.databinding.ActivityHostDashboardBinding
import com.evgrama.charge.fragments.AddEditChargingPointDialogFragment
import com.evgrama.charge.models.ChargingPoint
import com.evgrama.charge.repositories.AuthRepository
import com.evgrama.charge.repositories.BookingRepository
import com.evgrama.charge.repositories.ChargingPointRepository
import com.evgrama.charge.repositories.UserRepository
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.launch

class HostDashboardActivity : AppCompatActivity(), AddEditChargingPointDialogFragment.Callback {
    private lateinit var binding: ActivityHostDashboardBinding

    private val authRepo = AuthRepository()
    private val pointRepo = ChargingPointRepository()
    private val bookingRepo = BookingRepository()
    private val userRepo = UserRepository()

    private lateinit var pointsAdapter: ChargingPointAdapter
    private val requestsAdapter = BookingAdapter()

    private var pendingEdit: ChargingPoint? = null
    private var hostName: String = "Host"

    private val requestLocationPermission = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        // Re-attempt add if user was trying
        if (pendingEdit == null) {
            openAddDialog()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHostDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        pointsAdapter = ChargingPointAdapter(
            onClick = { point -> showPointActions(point) }
        )

        binding.rvMyPoints.layoutManager = LinearLayoutManager(this)
        binding.rvMyPoints.adapter = pointsAdapter

        binding.rvRequests.layoutManager = LinearLayoutManager(this)
        binding.rvRequests.adapter = requestsAdapter

        binding.toggleMode.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            val showPoints = checkedId == binding.btnMyPoints.id
            binding.rvMyPoints.visibility = if (showPoints) View.VISIBLE else View.GONE
            binding.rvRequests.visibility = if (showPoints) View.GONE else View.VISIBLE
            binding.fabAdd.visibility = if (showPoints) View.VISIBLE else View.GONE
        }
        
        // Explicitly set initial state to be safe
        binding.toggleMode.check(binding.btnMyPoints.id)
        binding.fabAdd.visibility = View.VISIBLE 
        binding.rvMyPoints.visibility = View.VISIBLE
        binding.rvRequests.visibility = View.GONE

        binding.fabAdd.setOnClickListener { openAddDialog() }

        loadHostName()
        loadData()
    }

    private fun loadHostName() {
        val uid = authRepo.currentUid() ?: return
        lifecycleScope.launch {
            val profile = userRepo.getProfile(uid).getOrNull()
            if (profile != null && profile.name.isNotBlank()) hostName = profile.name
        }
    }

    private fun loadData() {
        val uid = authRepo.currentUid() ?: run {
            finish();
            return
        }

        binding.progress.visibility = View.VISIBLE
        lifecycleScope.launch {
            val pointsRes = pointRepo.listHostPoints(uid)
            val bookingsRes = bookingRepo.listHostBookings(uid)

            binding.progress.visibility = View.GONE
            pointsRes.onSuccess { pointsAdapter.submitList(it) }
            pointsRes.onFailure { Toast.makeText(this@HostDashboardActivity, it.message ?: "Failed", Toast.LENGTH_SHORT).show() }

            bookingsRes.onSuccess { requestsAdapter.submitList(it) }
        }
    }

    private fun openAddDialog() {
        pendingEdit = null
        if (!hasLocationPermission()) {
            requestLocationPermission.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
            return
        }
        AddEditChargingPointDialogFragment.newInstance(null)
            .show(supportFragmentManager, "add_point")
    }

    private fun openEditDialog(point: ChargingPoint) {
        AddEditChargingPointDialogFragment.newInstance(point)
            .show(supportFragmentManager, "edit_point")
    }

    private fun toggleAvailability(point: ChargingPoint) {
        lifecycleScope.launch {
            val res = pointRepo.setAvailability(point.pointId, !point.available)
            res.onSuccess { loadData() }
                .onFailure { Toast.makeText(this@HostDashboardActivity, it.message ?: "Failed", Toast.LENGTH_SHORT).show() }
        }
    }

    private fun showPointActions(point: ChargingPoint) {
        val options = arrayOf(
            if (point.available) "Mark Busy" else "Mark Available",
            "Edit",
            "Delete"
        )
        AlertDialog.Builder(this)
            .setTitle(point.hostName)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> toggleAvailability(point)
                    1 -> {
                        pendingEdit = point
                        openEditDialog(point)
                    }
                    2 -> confirmDelete(point)
                }
            }
            .show()
    }

    private fun confirmDelete(point: ChargingPoint) {
        AlertDialog.Builder(this)
            .setTitle("Delete charging point?")
            .setMessage("This will remove ${point.hostName}'s point.")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    pointRepo.deletePoint(point.pointId)
                    loadData()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun hasLocationPermission(): Boolean {
        return ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }

    override fun onSubmit(socketType: String, pricePerHour: Double, editingPoint: ChargingPoint?) {
        val uid = authRepo.currentUid() ?: return
        if (!hasLocationPermission()) {
            Toast.makeText(this, "Location permission required", Toast.LENGTH_SHORT).show()
            return
        }

        val fused = LocationServices.getFusedLocationProviderClient(this)
        fused.lastLocation.addOnSuccessListener { loc ->
            if (loc == null) {
                Toast.makeText(this, "Turn on GPS to add point", Toast.LENGTH_SHORT).show()
                return@addOnSuccessListener
            }
            lifecycleScope.launch {
                val point = (editingPoint ?: ChargingPoint()).copy(
                    pointId = editingPoint?.pointId ?: "",
                    hostId = uid,
                    hostName = hostName,
                    latitude = loc.latitude,
                    longitude = loc.longitude,
                    socketType = socketType,
                    pricePerHour = pricePerHour,
                    available = editingPoint?.available ?: true
                )

                val res = if (editingPoint == null) pointRepo.addPoint(point) else pointRepo.updatePoint(point)
                res.onSuccess {
                    Toast.makeText(this@HostDashboardActivity, "Saved!", Toast.LENGTH_SHORT).show()
                    loadData()
                }.onFailure {
                    Toast.makeText(this@HostDashboardActivity, it.message ?: "Failed", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
