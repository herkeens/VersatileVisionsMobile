package com.example.modelingagency.admin.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.modelingagency.R
import java.text.SimpleDateFormat
import java.util.*

class ApplicationsAdapter(
    private val applications: List<ApplicationItem>,
    private val onApproveClick: (ApplicationItem) -> Unit,
    private val onRejectClick: (ApplicationItem) -> Unit
) : RecyclerView.Adapter<ApplicationsAdapter.ApplicationViewHolder>() {

    data class ApplicationItem(
        val id: String,
        val castingId: String?,
        val trainingId: String?,
        val userId: String,
        val userName: String,
        val appliedAt: Date,
        val status: String,
        val notes: String?,
        val title: String,
        val type: String // "casting" or "training"
    )

    class ApplicationViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val titleText: TextView = view.findViewById(R.id.titleText)
        val userNameText: TextView = view.findViewById(R.id.userNameText)
        val appliedDateText: TextView = view.findViewById(R.id.appliedDateText)
        val statusBadge: TextView = view.findViewById(R.id.statusBadge)
        val approveButton: Button = view.findViewById(R.id.approveButton)
        val rejectButton: Button = view.findViewById(R.id.rejectButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ApplicationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_application_admin, parent, false)
        return ApplicationViewHolder(view)
    }

    override fun onBindViewHolder(holder: ApplicationViewHolder, position: Int) {
        val item = applications[position]
        
        // Show title if available
        if (item.title.isNotBlank()) {
            holder.titleText.visibility = View.VISIBLE
            holder.titleText.text = item.title
        } else {
            holder.titleText.visibility = View.GONE
        }
        
        holder.userNameText.text = item.userName
        holder.appliedDateText.text = "Applied: ${formatDate(item.appliedAt)}"
        
        // Set status badge text and color
        val statusLower = item.status.lowercase()
        holder.statusBadge.text = when (statusLower) {
            "accepted" -> "ACCEPTED"
            "rejected" -> "REJECTED"
            "pending" -> "PENDING"
            else -> item.status.uppercase()
        }
        
        when (statusLower) {
            "accepted" -> holder.statusBadge.setBackgroundResource(R.drawable.status_active_background)
            "rejected" -> holder.statusBadge.setBackgroundResource(R.drawable.status_inactive_background)
            "pending" -> holder.statusBadge.setBackgroundResource(R.drawable.status_active_background)
            else -> holder.statusBadge.setBackgroundResource(android.R.color.darker_gray)
        }
        
        // Show/hide buttons based on status
        val isPending = item.status.lowercase() == "pending"
        if (isPending) {
            holder.approveButton.visibility = View.VISIBLE
            holder.rejectButton.visibility = View.VISIBLE
        } else {
            holder.approveButton.visibility = View.GONE
            holder.rejectButton.visibility = View.GONE
        }
        
        // Set click listeners
        holder.approveButton.setOnClickListener {
            onApproveClick(item)
        }
        
        holder.rejectButton.setOnClickListener {
            onRejectClick(item)
        }
    }

    override fun getItemCount(): Int = applications.size
    
    private fun formatDate(date: Date): String {
        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        return sdf.format(date)
    }
}





