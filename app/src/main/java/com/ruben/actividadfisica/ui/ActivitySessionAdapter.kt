package com.ruben.actividadfisica.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ruben.actividadfisica.R
import com.ruben.actividadfisica.model.ActivitySession
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ActivitySessionAdapter :
    ListAdapter<ActivitySession, ActivitySessionAdapter.SessionVH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<ActivitySession>() {
            override fun areItemsTheSame(oldItem: ActivitySession, newItem: ActivitySession): Boolean {
                return oldItem.timestampMillis == newItem.timestampMillis && oldItem.name == newItem.name
            }

            override fun areContentsTheSame(oldItem: ActivitySession, newItem: ActivitySession): Boolean {
                return oldItem == newItem
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SessionVH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_activity_session, parent, false)
        return SessionVH(view)
    }

    override fun onBindViewHolder(holder: SessionVH, position: Int) {
        holder.bind(getItem(position))
    }

    class SessionVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvName)
        private val tvDuration: TextView = itemView.findViewById(R.id.tvDuration)
        private val tvDateTime: TextView = itemView.findViewById(R.id.tvDateTime)
        private val tvType: TextView = itemView.findViewById(R.id.tvType)

        private val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

        fun bind(session: ActivitySession) {
            tvName.text = session.name
            tvDuration.text = "Duración: ${session.durationMinutes} min"
            tvDateTime.text = "Fecha/hora: ${formatter.format(Date(session.timestampMillis))}"
            tvType.text = "Tipo: ${session.type}"
        }
    }
}
