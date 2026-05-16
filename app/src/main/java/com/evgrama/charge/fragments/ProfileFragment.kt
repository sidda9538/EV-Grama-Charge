package com.evgrama.charge.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.evgrama.charge.activities.AuthActivity
import com.evgrama.charge.databinding.FragmentProfileBinding
import com.evgrama.charge.repositories.AuthRepository
import com.evgrama.charge.repositories.UserRepository
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val authRepo = AuthRepository()
    private val userRepo = UserRepository()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadProfile()

        binding.btnLogout.setOnClickListener {
            authRepo.logout()
            startActivity(Intent(requireContext(), AuthActivity::class.java))
            requireActivity().finish()
        }

        // Add a click listener to retry loading on name/error tap
        binding.tvName.setOnClickListener {
            loadProfile()
        }
    }

    private fun loadProfile() {
        val uid = authRepo.currentUid() ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            val res = userRepo.getProfile(uid)
            res.onSuccess {
                binding.tvName.text = if (it.name.isBlank()) "No Name Set" else it.name
                binding.tvEmail.text = it.email
                binding.tvRole.text = "Role: ${it.role}"
            }.onFailure {
                binding.tvName.text = "Error Loading Profile"
                binding.tvEmail.text = it.message
                Toast.makeText(requireContext(), "Firebase Error: ${it.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
