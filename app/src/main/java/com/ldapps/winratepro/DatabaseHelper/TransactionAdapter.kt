package com.ldapps.winratepro

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class TransactionAdapter(
    private var transactions: MutableList<Transaction>,
    private val onLongClick: (Transaction) -> Unit
) : RecyclerView.Adapter<TransactionAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvIcon: TextView = view.findViewById(R.id.tvIcon)
        val tvType: TextView = view.findViewById(R.id.tvType)
        val tvDateTime: TextView = view.findViewById(R.id.tvDateTime)
        val tvAmount: TextView = view.findViewById(R.id.tvAmount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_transaction, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val t = transactions[position]
        val isWin = t.type == "WIN"

        holder.tvIcon.text = if (isWin) "✅" else "❌"

        holder.tvType.text = if (isWin) "WIN — ${t.note}" else "LOSS — ${t.note}"
        holder.tvType.setTextColor(
            if (isWin) Color.parseColor("#EEEEFF") else Color.parseColor("#EEEEFF")
        )

        val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
        holder.tvDateTime.text = sdf.format(Date(t.timestamp))

        val activity = holder.itemView.context as MainActivity
        if (isWin) {
            holder.tvAmount.text = "+₹${activity.formatAmount(t.amount)}"
            holder.tvAmount.setTextColor(Color.parseColor("#00E676"))
        } else {
            holder.tvAmount.text = "-₹${activity.formatAmount(t.amount)}"
            holder.tvAmount.setTextColor(Color.parseColor("#FF5252"))
        }

        holder.itemView.setOnLongClickListener {
            onLongClick(t)
            true
        }
    }

    override fun getItemCount() = transactions.size

    fun updateData(newData: MutableList<Transaction>) {
        transactions = newData
        notifyDataSetChanged()
    }
}