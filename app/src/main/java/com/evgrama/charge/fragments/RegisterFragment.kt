package com.evgrama.charge.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.evgrama.charge.R
import com.evgrama.charge.activities.MainActivity
import com.evgrama.charge.databinding.FragmentRegisterBinding
import com.evgrama.charge.models.UserProfile
import com.evgrama.charge.repositories.AuthRepository
import com.evgrama.charge.repositories.UserRepository
import com.evgrama.charge.utils.Constants
import kotlinx.coroutines.launch

class RegisterFragment : Fragment() {
    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private val authRepo = AuthRepository()
    private val userRepo = UserRepository()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnRegister.setOnClickListener {
            val name = binding.etName.text?.toString()?.trim().orEmpty()
            val email = binding.etEmail.text?.toString()?.trim().orEmpty()
            val password = binding.etPassword.text?.toString().orEmpty()
            val role = if (binding.rbHost.isChecked) Constants.ROLE_HOST else Constants.ROLE_USER

            if (name.isBlank() || email.isBlank() || password.length < 6) {
                Toast.makeText(requireContext(), "Fill all fields (password 6+)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            doRegister(name, email, password, role)
        }

        binding.tvGoLogin.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    private fun doRegister(name: String, email: String, password: String, role: String) {
        binding.progress.visibility = View.VISIBLE
        binding.btnRegister.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {
            val res = authRepo.register(email, password)
            if (res.isFailure) {
                binding.progress.visibility = View.GONE
                binding.btnRegister.isEnabled = true
                Toast.makeText(requireContext(), res.exceptionOrNull()?.message ?: "Register failed", Toast.LENGTH_SHORT).show()
                return@launch
            }

            val uid = authRepo.currentUid().orEmpty()
            val profile = UserProfile(uid = uid, name = name, email = email, role = role)
            userRepo.saveProfile(profile)

            binding.progress.visibility = View.GONE
            startActivity(Intent(requireContext(), MainActivity::class.java))
            requireActivity().finish()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
