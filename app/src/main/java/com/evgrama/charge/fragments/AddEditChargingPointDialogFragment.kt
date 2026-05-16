package com.evgrama.charge.fragments

import android.app.Dialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.evgrama.charge.databinding.DialogAddEditPointBinding
import com.evgrama.charge.models.ChargingPoint

class AddEditChargingPointDialogFragment : DialogFragment() {

    interface Callback {
        fun onSubmit(socketType: String, pricePerHour: Double, editingPoint: ChargingPoint?)
    }

    private var editingPoint: ChargingPoint? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        editingPoint = arguments?.getParcelableCompat(KEY_POINT)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val binding = DialogAddEditPointBinding.inflate(layoutInflater)

        editingPoint?.let {
            binding.etSocket.setText(it.socketType)
            binding.etPrice.setText(it.pricePerHour.toString())
        }

        return AlertDialog.Builder(requireContext())
            .setTitle(if (editingPoint == null) "Add Charging Point" else "Edit Charging Point")
            .setView(binding.root)
            .setPositiveButton("Save") { _, _ ->
                val socket = binding.etSocket.text?.toString()?.trim().orEmpty()
                val price = binding.etPrice.text?.toString()?.toDoubleOrNull()
                if (socket.isBlank() || price == null) {
                    Toast.makeText(requireContext(), "Enter socket and price", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                (activity as? Callback)?.onSubmit(socket, price, editingPoint)
            }
            .setNegativeButton("Cancel", null)
            .create()
    }

    companion object {
        private const val KEY_POINT = "key_point"

        fun newInstance(point: ChargingPoint?): AddEditChargingPointDialogFragment {
            val f = AddEditChargingPointDialogFragment()
            val b = Bundle()
            b.putParcelableCompat(KEY_POINT, point)
            f.arguments = b
            return f
        }
    }
}
