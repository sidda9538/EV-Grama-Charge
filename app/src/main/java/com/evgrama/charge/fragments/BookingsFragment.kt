package com.evgrama.charge.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.evgrama.charge.adapters.BookingAdapter
import com.evgrama.charge.databinding.FragmentBookingsBinding
import com.evgrama.charge.repositories.AuthRepository
import com.evgrama.charge.repositories.BookingRepository
import kotlinx.coroutines.launch

class BookingsFragment : Fragment() {
    private var _binding: FragmentBookingsBinding? = null
    private val binding get() = _binding!!

    private val authRepo = AuthRepository()
    private val bookingRepo = BookingRepository()
    private val adapter = BookingAdapter()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBookingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvBookings.layoutManager = LinearLayoutManager(requireContext())
        binding.rvBookings.adapter = adapter

        loadBookings()
    }

    private fun loadBookings() {
        val uid = authRepo.currentUid() ?: return
        binding.progress.visibility = View.VISIBLE
        viewLifecycleOwner.lifecycleScope.launch {
            val res = bookingRepo.listUserBookings(uid)
            binding.progress.visibility = View.GONE
            res.onSuccess { adapter.submitList(it) }
                .onFailure { Toast.makeText(requireContext(), it.message ?: "Failed", Toast.LENGTH_SHORT).show() }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
