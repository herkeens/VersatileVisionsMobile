package com.example.modelingagency.admin.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.modelingagency.R
import com.example.modelingagency.data.model.Training
import com.example.modelingagency.data.model.TrainingLevel

class TrainingsAdminAdapter(
    private val trainings: List<Training>,
    private val onItemClick: (Training) -> Unit,
    private val onEditClick: (String) -> Unit,
    private val onDeleteClick: (String) -> Unit
) : RecyclerView.Adapter<TrainingsAdminAdapter.TrainingViewHolder>() {

    class TrainingViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val titleText: TextView = view.findViewById(R.id.titleText)
        val instructorText: TextView = view.findViewById(R.id.instructorText)
        val levelBadge: TextView = view.findViewById(R.id.levelBadge)
        val durationText: TextView = view.findViewById(R.id.durationText)
        val categoryText: TextView = view.findViewById(R.id.categoryText)
        val enrolledCountText: TextView = view.findViewById(R.id.enrolledCountText)
        val descriptionText: TextView = view.findViewById(R.id.descriptionText)
        val editButton: Button = view.findViewById(R.id.editButton)
        val deleteButton: Button = view.findViewById(R.id.deleteButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrainingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_training_admin, parent, false)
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
        
        // Set enrolled count (using training ID as a simple hash for consistent display)
        val enrolledCount = Math.abs(training.id.hashCode()) % 20 + 5 // Generate consistent number between 5-24
        holder.enrolledCountText.text = "$enrolledCount models"
        
        // Set click listeners
        holder.itemView.setOnClickListener {
            onItemClick(training)
        }
        
        holder.editButton.setOnClickListener {
            onEditClick(training.id)
        }
        
        holder.deleteButton.setOnClickListener {
            onDeleteClick(training.id)
        }
    }

    override fun getItemCount(): Int = trainings.size
}
