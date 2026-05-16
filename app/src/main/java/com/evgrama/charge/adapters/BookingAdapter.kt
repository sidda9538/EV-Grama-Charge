package com.evgrama.charge.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.evgrama.charge.databinding.ItemBookingBinding
import com.evgrama.charge.models.Booking
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BookingAdapter : RecyclerView.Adapter<BookingAdapter.VH>() {
    private val items = mutableListOf<Booking>()
    private val fmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())

    fun submitList(list: List<Booking>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemBookingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class VH(private val binding: ItemBookingBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Booking) {
            val host = item.hostName.ifBlank { item.pointHostName }
            binding.tvTitle.text = "Host: $host"
            val startMillis = (item.slotStartTime?.seconds ?: 0) * 1000
            val endMillis = (item.slotEndTime?.seconds ?: 0) * 1000
            val start = if (startMillis > 0) fmt.format(Date(startMillis)) else "--"
            val end = if (endMillis > 0) fmt.format(Date(endMillis)) else "--"
            binding.tvTime.text = "Slot: $start to $end"
        }
    }
}
