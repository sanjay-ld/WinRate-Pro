package com.ldapps.winratepro

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MonthAdapter(
    private var months: MutableList<MonthData>,
    private val onClick: (MonthData) -> Unit
) : RecyclerView.Adapter<MonthAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvMonthIcon: TextView = view.findViewById(R.id.tvMonthIcon)
        val tvMonthName: TextView = view.findViewById(R.id.tvMonthName)
        val tvMonthYear: TextView = view.findViewById(R.id.tvMonthYear)
        val tvMonthNet: TextView = view.findViewById(R.id.tvMonthNet)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_month, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val m = months[position]
        val net = m.totalProfit - m.totalLoss

        // Month icon based on profit/loss
        holder.tvMonthIcon.text = if (net >= 0) "📈" else "📉"

        // Split month name and year
        val parts = m.monthName.split(" ")
        holder.tvMonthName.text = parts.getOrElse(0) { m.monthName }
        holder.tvMonthYear.text = parts.getOrElse(1) { "" } + " · ${m.entryCount} entries"

        val activity = holder.itemView.context as MainActivity
        if (net >= 0) {
            holder.tvMonthNet.text = "+₹${activity.formatAmount(net)}"
            holder.tvMonthNet.setTextColor(Color.parseColor("#00E676"))
        } else {
            holder.tvMonthNet.text = "-₹${activity.formatAmount(Math.abs(net))}"
            holder.tvMonthNet.setTextColor(Color.parseColor("#FF5252"))
        }

        holder.itemView.setOnClickListener { onClick(m) }
    }

    override fun getItemCount() = months.size

    fun updateData(newData: MutableList<MonthData>) {
        months = newData
        notifyDataSetChanged()
    }
}