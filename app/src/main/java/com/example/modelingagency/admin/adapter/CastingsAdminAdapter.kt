package com.example.modelingagency.admin.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.modelingagency.R
import com.example.modelingagency.data.model.Casting
import com.example.modelingagency.data.model.CastingStatus
import com.example.modelingagency.data.model.Compensation
import com.example.modelingagency.data.model.CompensationType

class CastingsAdminAdapter(
    private val castings: List<Casting>,
    private val onItemClick: (Casting) -> Unit,
    private val onEditClick: (String) -> Unit,
    private val onDeleteClick: (String) -> Unit
) : RecyclerView.Adapter<CastingsAdminAdapter.CastingViewHolder>() {

    class CastingViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val titleText: TextView = view.findViewById(R.id.titleText)
        val agencyText: TextView = view.findViewById(R.id.agencyText)
        val statusBadge: TextView = view.findViewById(R.id.statusBadge)
        val deadlineText: TextView = view.findViewById(R.id.deadlineText)
        val locationText: TextView = view.findViewById(R.id.locationText)
        val payText: TextView = view.findViewById(R.id.payText)
        val descriptionText: TextView = view.findViewById(R.id.descriptionText)
        val editButton: Button = view.findViewById(R.id.editButton)
        val deleteButton: Button = view.findViewById(R.id.deleteButton)
        val viewApplicationsButton: Button = view.findViewById(R.id.viewApplicationsButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CastingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_casting_admin, parent, false)
        return CastingViewHolder(view)
    }

    override fun onBindViewHolder(holder: CastingViewHolder, position: Int) {
        val casting = castings[position]
        
        holder.titleText.text = casting.title
        holder.agencyText.text = casting.client
        holder.deadlineText.text = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()).format(casting.date)
        holder.locationText.text = casting.location
        holder.payText.text = formatCompensation(casting.compensation)
        holder.descriptionText.text = casting.description
        
        // Set status badge
        when (casting.status) {
            CastingStatus.ACTIVE -> {
                holder.statusBadge.text = "Active"
                holder.statusBadge.setBackgroundResource(R.drawable.status_active_background)
            }
            CastingStatus.PAUSED -> {
                holder.statusBadge.text = "Paused"
                holder.statusBadge.setBackgroundResource(R.drawable.status_inactive_background)
            }
            else -> {
                holder.statusBadge.text = casting.status.name
                holder.statusBadge.setBackgroundResource(R.drawable.status_inactive_background)
            }
        }
        
        // Set click listeners
        holder.itemView.setOnClickListener { onItemClick(casting) }
        holder.viewApplicationsButton.setOnClickListener { onItemClick(casting) }
        
        holder.editButton.setOnClickListener {
            onEditClick(casting.id)
        }
        
        holder.deleteButton.setOnClickListener {
            onDeleteClick(casting.id)
        }
    }

    override fun getItemCount(): Int = castings.size
    
    private fun formatCompensation(compensation: Compensation): String {
        return when (compensation.type) {
            CompensationType.PAID -> {
                if (compensation.amount != null) {
                    "${compensation.amount}"
                } else {
                    "Paid"
                }
            }
            CompensationType.TFP -> "TFP"
            CompensationType.PORTFOLIO -> "Portfolio Building"
        }
    }
}
