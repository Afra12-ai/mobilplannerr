package com.example.mobileplaner.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.mobileplaner.model.CalendarDay
import com.example.mobileplaner.R
import com.google.android.material.card.MaterialCardView

class CalendarAdapter(
    private val dayList: List<CalendarDay>,
    private val onDayClickListener: (CalendarDay, Int) -> Unit
) : RecyclerView.Adapter<CalendarAdapter.CalendarViewHolder>() {

    class CalendarViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cardView: MaterialCardView = view.findViewById(R.id.calendarDayCard)
        val textDayName: TextView = view.findViewById(R.id.textDayName)
        val textDayNumber: TextView = view.findViewById(R.id.textDayNumber)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CalendarViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_calendar_day, parent, false)
        return CalendarViewHolder(view)
    }

    override fun onBindViewHolder(holder: CalendarViewHolder, position: Int) {
        val day = dayList[position]// O anki sıradaki gün verisini al
        holder.textDayName.text = day.dayName// Gün adını yazdır
        holder.textDayNumber.text = day.dayNumber// Gün sayısını yazdır

        val context = holder.itemView.context

        if (day.isSelected) {
            holder.cardView.setCardBackgroundColor(ContextCompat.getColor(context, R.color.primary))
            holder.cardView.strokeColor = ContextCompat.getColor(context, R.color.primary)
            holder.textDayName.setTextColor(ContextCompat.getColor(context, R.color.white))
            holder.textDayNumber.setTextColor(ContextCompat.getColor(context, R.color.white))
        } else {
            holder.cardView.setCardBackgroundColor(ContextCompat.getColor(context, R.color.surface))
            holder.cardView.strokeColor = ContextCompat.getColor(context, R.color.outline_variant)
            holder.textDayName.setTextColor(ContextCompat.getColor(context, R.color.secondary))
            holder.textDayNumber.setTextColor(ContextCompat.getColor(context, R.color.on_surface))
        }

        holder.itemView.setOnClickListener {
            onDayClickListener(day, holder.adapterPosition)
        }

    }

    override fun getItemCount(): Int = dayList.size
}
