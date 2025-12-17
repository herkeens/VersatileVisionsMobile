package com.example.modelingagency.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.modelingagency.R
import com.example.modelingagency.data.model.Training
import com.example.modelingagency.data.model.TrainingLevel

class TrainingsAdapter(
    private val trainings: List<Training>,
    private val onItemClick: (Training) -> Unit,
    private val onEnrollClick: (Training) -> Unit,
    private val currentUserId: String? = null
) : RecyclerView.Adapter<TrainingsAdapter.TrainingViewHolder>() {

    class TrainingViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val titleText: TextView = view.findViewById(R.id.titleText)
        val instructorText: TextView = view.findViewById(R.id.instructorText)
        val levelBadge: TextView = view.findViewById(R.id.levelBadge)
        val durationText: TextView = view.findViewById(R.id.durationText)
        val categoryText: TextView = view.findViewById(R.id.categoryText)
        val enrolledCountText: TextView = view.findViewById(R.id.enrolledCountText)
        val descriptionText: TextView = view.findViewById(R.id.descriptionText)
        val enrollButton: Button = view.findViewById(R.id.enrollButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrainingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_training, parent, false)
        return TrainingViewHolder(view)
    }

    override fun onBindViewHolder(holder: TrainingViewHolder, position: Int) {
        val training = trainings[position]
        
        holder.titleText.text = training.title
        holder.instructorText.text = "Instructor: ${training.instructor.name}"
        holder.durationText.text = "${training.duration} ${training.durationUnit.name.lowercase()}"
        holder.categoryText.text = training.category.name
        holder.descriptionText.text = training.description
        
        // Set level badge
        holder.levelBadge.text = training.level.name
        when (training.level) {
            TrainingLevel.BEGINNER -> holder.levelBadge.setBackgroundResource(R.drawable.level_beginner_background)
            TrainingLevel.INTERMEDIATE -> holder.levelBadge.setBackgroundResource(R.drawable.level_intermediate_background)
            TrainingLevel.ADVANCED -> holder.levelBadge.setBackgroundResource(R.drawable.level_advanced_background)
        }
        
        // Set enrolled count
        val enrolledCount = training.enrolledUsers.size
        holder.enrolledCountText.text = "$enrolledCount models"
        
        // Check if user already enrolled
        val hasEnrolled = currentUserId != null && training.enrolledUsers.any { 
            it.userId == currentUserId 
        }
        
        // Update enroll button based on enrollment status
        if (hasEnrolled) {
            holder.enrollButton.text = "Enrolled"
            holder.enrollButton.isEnabled = false
            holder.enrollButton.alpha = 0.5f
        } else {
            holder.enrollButton.text = "Enroll Now"
            holder.enrollButton.isEnabled = true
            holder.enrollButton.alpha = 1.0f
        }
        
        // Set click listeners
        holder.itemView.setOnClickListener {
            onItemClick(training)
        }
        
        holder.enrollButton.setOnClickListener {
            if (!hasEnrolled) {
                onEnrollClick(training)
            }
        }
    }

    override fun getItemCount(): Int = trainings.size
}
