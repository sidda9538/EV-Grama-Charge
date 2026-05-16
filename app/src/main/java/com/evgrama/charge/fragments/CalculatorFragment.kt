package com.evgrama.charge.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.evgrama.charge.databinding.FragmentCalculatorBinding

class CalculatorFragment : Fragment() {
    private var _binding: FragmentCalculatorBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCalculatorBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnCalculate.setOnClickListener {
            val minutes = binding.etMinutes.text?.toString()?.toIntOrNull() ?: 0
            val range = minutes * 0.6
            binding.tvResult.text = "$minutes minutes charge gives approximately ${String.format("%.1f", range)} km range"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
