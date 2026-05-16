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
import com.evgrama.charge.databinding.FragmentLoginBinding
import com.evgrama.charge.repositories.AuthRepository
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val authRepo = AuthRepository()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text?.toString()?.trim().orEmpty()
            val password = binding.etPassword.text?.toString().orEmpty()
            if (email.isBlank() || password.length < 6) {
                Toast.makeText(requireContext(), "Enter valid email and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            doLogin(email, password)
        }

        binding.tvGoRegister.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.authContainer, RegisterFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    private fun doLogin(email: String, password: String) {
        binding.progress.visibility = View.VISIBLE
        binding.btnLogin.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {
            val res = authRepo.login(email, password)
            binding.progress.visibility = View.GONE
            binding.btnLogin.isEnabled = true

            res.onSuccess {
                startActivity(Intent(requireContext(), MainActivity::class.java))
                requireActivity().finish()
            }.onFailure {
                Toast.makeText(requireContext(), it.message ?: "Login failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
