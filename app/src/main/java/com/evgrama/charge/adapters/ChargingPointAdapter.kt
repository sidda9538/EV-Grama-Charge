package com.evgrama.charge.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.evgrama.charge.databinding.ItemChargingPointBinding
import com.evgrama.charge.models.ChargingPoint

class ChargingPointAdapter(
    private val onClick: (ChargingPoint) -> Unit
) : RecyclerView.Adapter<ChargingPointAdapter.VH>() {

    private val items = mutableListOf<ChargingPoint>()
    private val distanceByPointId = mutableMapOf<String, Double>()

    fun submitList(list: List<ChargingPoint>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    fun setDistanceKm(pointId: String, distanceKm: Double) {
        distanceByPointId[pointId] = distanceKm
        val index = items.indexOfFirst { it.pointId == pointId }
        if (index >= 0) notifyItemChanged(index)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemChargingPointBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class VH(private val binding: ItemChargingPointBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ChargingPoint) {
            binding.tvHost.text = item.hostName
            binding.tvMeta.text = "${item.socketType} • ₹${item.pricePerHour}/hr"

            val dist = distanceByPointId[item.pointId]
            binding.tvDistance.text = if (dist != null) {
                "Distance: ${String.format("%.2f", dist)} km"
            } else {
                "Distance: --"
            }

            if (item.available) {
                binding.tvBadge.text = "Available"
                binding.tvBadge.setBackgroundResource(com.evgrama.charge.R.drawable.bg_badge_available)
            } else {
                binding.tvBadge.text = "Busy"
                binding.tvBadge.setBackgroundResource(com.evgrama.charge.R.drawable.bg_badge_busy)
            }

            binding.root.setOnClickListener { onClick(item) }
        }
    }
}
