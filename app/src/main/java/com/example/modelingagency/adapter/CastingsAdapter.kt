package com.example.modelingagency.adapter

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
import java.text.SimpleDateFormat
import java.util.*

class CastingsAdapter(
    private val castings: List<Casting>,
    private val onItemClick: (Casting) -> Unit,
    private val onApplyClick: (Casting) -> Unit,
    private val currentUserId: String? = null
) : RecyclerView.Adapter<CastingsAdapter.CastingViewHolder>() {

    class CastingViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.castingTitle)
        val agency: TextView = view.findViewById(R.id.castingAgency)
        val description: TextView = view.findViewById(R.id.castingDescription)
        val deadline: TextView = view.findViewById(R.id.castingDeadline)
        val location: TextView = view.findViewById(R.id.castingLocation)
        val pay: TextView = view.findViewById(R.id.castingPay)
        val status: TextView = view.findViewById(R.id.castingStatus)
        val applyButton: Button = view.findViewById(R.id.applyButton)

        fun bind(casting: Casting, onItemClick: (Casting) -> Unit, onApplyClick: (Casting) -> Unit, currentUserId: String? = null) {
            title.text = casting.title
            agency.text = casting.client
            description.text = casting.description
            
            // Format date instead of deadline
            deadline.text = formatDeadline(casting.date)
            
            // Show location (truncate if too long)
            location.text = truncateLocation(casting.location)
            
            // Show compensation
            pay.text = formatCompensation(casting.compensation)
            
            // Set status
            status.text = casting.status.name
            status.setBackgroundResource(
                if (casting.status == CastingStatus.ACTIVE) R.drawable.status_active_background 
                else R.drawable.status_inactive_background
            )
            
            // Check if user already applied
            val hasApplied = currentUserId != null && casting.applications.any { 
                it.userId == currentUserId 
            }
            
            // Update apply button based on application status
            if (hasApplied) {
                applyButton.text = "Applied"
                applyButton.isEnabled = false
                applyButton.alpha = 0.5f
            } else {
                applyButton.text = "Apply Now"
                applyButton.isEnabled = true
                applyButton.alpha = 1.0f
            }

            itemView.setOnClickListener { onItemClick(casting) }
            
            // Apply button click handler
            applyButton.setOnClickListener { 
                if (!hasApplied) {
                    onApplyClick(casting) 
                }
            }
        }
        
        private fun formatDeadline(date: Date): String {
            return try {
                val outputFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                outputFormat.format(date)
            } catch (e: Exception) {
                "N/A"
            }
        }
        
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
        
        private fun truncateLocation(location: String): String {
            return if (location.length > 15) {
                location.substring(0, 15) + "..."
            } else {
                location
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CastingViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_casting, parent, false)
        return CastingViewHolder(view)
    }

    override fun onBindViewHolder(holder: CastingViewHolder, position: Int) {
        holder.bind(castings[position], onItemClick, onApplyClick, currentUserId)
    }

    override fun getItemCount(): Int = castings.size
}
