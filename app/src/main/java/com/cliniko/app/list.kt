package com.cliniko.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class list(
    private val bookings: MutableList<String>
) : RecyclerView.Adapter<list.BookingViewHolder>() {

    inner class BookingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvDetails: TextView = itemView.findViewById(R.id.tvBookingDetails)
        val tvSub: TextView = itemView.findViewById(R.id.tvBookingSub)
        val tvIcon: TextView = itemView.findViewById(R.id.tvIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.activity_list, parent, false)
        return BookingViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        val booking = bookings[position]
        holder.tvDetails.text = booking
        holder.tvSub.text = "Swipe to delete"
        holder.tvIcon.text = "📅"
    }

    override fun getItemCount(): Int = bookings.size

    fun removeItem(position: Int) {
        bookings.removeAt(position)
        notifyItemRemoved(position)
    }
}