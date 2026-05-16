package com.evgrama.charge.fragments

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.evgrama.charge.R
import com.evgrama.charge.activities.ChargingPointDetailsActivity
import com.evgrama.charge.activities.HostDashboardActivity
import com.evgrama.charge.adapters.ChargingPointAdapter
import com.evgrama.charge.databinding.FragmentHomeMapBinding
import com.evgrama.charge.models.ChargingPoint
import com.evgrama.charge.repositories.AuthRepository
import com.evgrama.charge.repositories.ChargingPointRepository
import com.evgrama.charge.repositories.UserRepository
import com.evgrama.charge.utils.Constants
import com.evgrama.charge.utils.GeoUtils
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import kotlinx.coroutines.launch

class HomeMapFragment : Fragment(), OnMapReadyCallback {
    private var _binding: FragmentHomeMapBinding? = null
    private val binding get() = _binding!!

    private var map: GoogleMap? = null
    private val authRepo = AuthRepository()
    private val userRepo = UserRepository()
    private val pointRepo = ChargingPointRepository()

    private lateinit var adapter: ChargingPointAdapter

    private var allPoints: List<ChargingPoint> = emptyList()
    private var currentLat: Double? = null
    private var currentLng: Double? = null

    private var showOnlyAvailable: Boolean = true

    private val requestLocationPermission = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        fetchLocationAndLoad()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = ChargingPointAdapter(onClick = { point ->
            val intent = Intent(requireContext(), ChargingPointDetailsActivity::class.java)
            intent.putExtra(Constants.EXTRA_POINT_ID, point.pointId)
            startActivity(intent)
        })
        binding.rvPoints.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPoints.adapter = adapter

        binding.toggleFilters.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            showOnlyAvailable = checkedId == binding.btnFilterAvailable.id
            renderPoints()
        }
        binding.toggleFilters.check(binding.btnFilterAvailable.id)

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                renderPoints()
            }
        })

        val mapFragment = SupportMapFragment.newInstance()
        childFragmentManager.beginTransaction()
            .replace(R.id.mapContainer, mapFragment)
            .commit()
        mapFragment.getMapAsync(this)

        // Show host dashboard FAB only for HOST users
        loadRoleAndSetupHostUi()

        binding.fabHostDashboard.setOnClickListener {
            startActivity(Intent(requireContext(), HostDashboardActivity::class.java))
        }

        fetchLocationAndLoad()
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        map?.uiSettings?.isMyLocationButtonEnabled = true
        map?.setOnMarkerClickListener { marker ->
            val pointId = marker.tag as? String
            if (!pointId.isNullOrBlank()) {
                val intent = Intent(requireContext(), ChargingPointDetailsActivity::class.java)
                intent.putExtra(Constants.EXTRA_POINT_ID, pointId)
                startActivity(intent)
                true
            } else {
                false
            }
        }

        enableMyLocationIfPermitted()
        renderPoints() // Ensure markers are drawn once map is ready
    }

    private fun loadRoleAndSetupHostUi() {
        val uid = authRepo.currentUid() ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            val profileRes = userRepo.getProfile(uid)
            val role = profileRes.getOrNull()?.role ?: Constants.ROLE_USER
            binding.fabHostDashboard.visibility = if (role == Constants.ROLE_HOST) View.VISIBLE else View.GONE
        }
    }

    private fun fetchLocationAndLoad() {
        if (!hasLocationPermission()) {
            requestLocationPermission.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
            return
        }

        enableMyLocationIfPermitted()

        val fused = LocationServices.getFusedLocationProviderClient(requireContext())
        fused.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                currentLat = loc.latitude
                currentLng = loc.longitude
                map?.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(loc.latitude, loc.longitude), 14f))
            }
            loadPoints()
        }.addOnFailureListener {
            loadPoints()
        }
    }

    private fun loadPoints() {
        viewLifecycleOwner.lifecycleScope.launch {
            val res = pointRepo.listAllPoints()
            res.onSuccess {
                allPoints = it
                renderPoints()
            }.onFailure {
                Toast.makeText(requireContext(), it.message ?: "Failed to load points", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun renderPoints() {
        val query = binding.etSearch.text?.toString()?.trim().orEmpty().lowercase()
        val base = if (showOnlyAvailable) allPoints.filter { it.available } else allPoints
        val filtered = if (query.isBlank()) {
            base
        } else {
            base.filter {
                it.hostName.lowercase().contains(query) || it.socketType.lowercase().contains(query)
            }
        }

        adapter.submitList(filtered)

        // Map markers
        map?.clear()
        val lat = currentLat
        val lng = currentLng
        for (p in filtered) {
            val position = LatLng(p.latitude, p.longitude)
            val snippet = if (lat != null && lng != null) {
                val km = GeoUtils.distanceKm(lat, lng, p.latitude, p.longitude)
                adapter.setDistanceKm(p.pointId, km)
                "${String.format("%.2f", km)} km • ₹${p.pricePerHour}/hr"
            } else {
                "₹${p.pricePerHour}/hr"
            }
            val marker = map?.addMarker(
                MarkerOptions().position(position).title(p.hostName).snippet(snippet)
            )
            marker?.tag = p.pointId
        }
    }

    private fun enableMyLocationIfPermitted() {
        val googleMap = map ?: return
        if (!hasLocationPermission()) return
        try {
            googleMap.isMyLocationEnabled = true
        } catch (_: SecurityException) {
        }
    }

    private fun hasLocationPermission(): Boolean {
        return ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
