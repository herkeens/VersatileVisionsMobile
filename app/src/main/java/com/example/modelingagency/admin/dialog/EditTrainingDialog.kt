package com.example.modelingagency.admin.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.DialogFragment
import com.example.modelingagency.R
import com.example.modelingagency.data.model.Training
import com.example.modelingagency.data.model.TrainingCategory
import com.example.modelingagency.data.model.TrainingLevel
import com.example.modelingagency.data.model.Instructor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.modelingagency.data.repository.TrainingRepository

class EditTrainingDialog : DialogFragment() {
    
    private lateinit var titleEditText: EditText
    private lateinit var descriptionEditText: EditText
    private lateinit var categorySpinner: Spinner
    private lateinit var durationEditText: EditText
    private lateinit var levelSpinner: Spinner
    private lateinit var instructorEditText: EditText
    private lateinit var saveButton: Button
    private lateinit var cancelButton: Button
    
    private var trainingToEdit: Training? = null
    private var onTrainingUpdated: ((Training) -> Unit)? = null
    private val trainingRepository = TrainingRepository()
    
    companion object {
        fun newInstance(training: Training, onTrainingUpdated: (Training) -> Unit): EditTrainingDialog {
            val dialog = EditTrainingDialog()
            dialog.trainingToEdit = training
            dialog.onTrainingUpdated = onTrainingUpdated
            return dialog
        }
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_edit_training, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initializeViews(view)
        setupSpinners()
        populateFields()
        setupClickListeners()
    }
    
    private fun initializeViews(view: View) {
        titleEditText = view.findViewById(R.id.titleEditText)
        descriptionEditText = view.findViewById(R.id.descriptionEditText)
        categorySpinner = view.findViewById(R.id.categorySpinner)
        durationEditText = view.findViewById(R.id.durationEditText)
        levelSpinner = view.findViewById(R.id.levelSpinner)
        instructorEditText = view.findViewById(R.id.instructorEditText)
        saveButton = view.findViewById(R.id.saveButton)
        cancelButton = view.findViewById(R.id.cancelButton)
    }
    
    private fun setupSpinners() {
        // Category spinner
        val categories = arrayOf("MODELING", "PHOTOGRAPHY", "FASHION", "BUSINESS", "FITNESS", "MAKEUP", "OTHER")
        val categoryAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = categoryAdapter
        
        // Level spinner
        val levels = arrayOf("BEGINNER", "INTERMEDIATE", "ADVANCED")
        val levelAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, levels)
        levelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        levelSpinner.adapter = levelAdapter
    }
    
    private fun populateFields() {
        trainingToEdit?.let { training ->
            titleEditText.setText(training.title)
            descriptionEditText.setText(training.description)
            durationEditText.setText(training.duration.toString())
            instructorEditText.setText(training.instructor.name)
            
            // Set category
            val categories = arrayOf("MODELING", "PHOTOGRAPHY", "FASHION", "BUSINESS", "FITNESS", "MAKEUP", "OTHER")
            val categoryIndex = categories.indexOf(training.category.name)
            if (categoryIndex >= 0) {
                categorySpinner.setSelection(categoryIndex)
            }
            
            // Set level
            val levels = arrayOf("BEGINNER", "INTERMEDIATE", "ADVANCED")
            val levelIndex = levels.indexOf(training.level.name)
            if (levelIndex >= 0) {
                levelSpinner.setSelection(levelIndex)
            }
        }
    }
    
    private fun setupClickListeners() {
        saveButton.setOnClickListener {
            saveTraining()
        }
        
        cancelButton.setOnClickListener {
            dismiss()
        }
    }
    
    private fun saveTraining() {
        val title = titleEditText.text.toString().trim()
        val description = descriptionEditText.text.toString().trim()
        val categoryString = categorySpinner.selectedItem.toString()
        val durationString = durationEditText.text.toString().trim()
        val levelString = levelSpinner.selectedItem.toString()
        val instructorName = instructorEditText.text.toString().trim()
        
        if (title.isEmpty() || description.isEmpty() || durationString.isEmpty() || instructorName.isEmpty()) {
            Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }
        
        try {
            val duration = durationString.toInt()
            val category = TrainingCategory.valueOf(categoryString)
            val level = TrainingLevel.valueOf(levelString)
            val instructor = Instructor(name = instructorName)
            
            trainingToEdit?.let { originalTraining ->
                val updatedTraining = originalTraining.copy(
                    title = title,
                    description = description,
                    category = category,
                    duration = duration,
                    level = level,
                    instructor = instructor
                )
            
            CoroutineScope(Dispatchers.Main).launch {
                try {
                    val result = trainingRepository.updateTraining(originalTraining.id, updatedTraining)
                    result.fold(
                        onSuccess = {
                            Toast.makeText(context, "Training updated successfully!", Toast.LENGTH_SHORT).show()
                            onTrainingUpdated?.invoke(updatedTraining)
                            dismiss()
                        },
                        onFailure = { exception ->
                            Toast.makeText(context, "Failed to update training: ${exception.message}", Toast.LENGTH_SHORT).show()
                        }
                    )
                } catch (e: Exception) {
                    Toast.makeText(context, "Error updating training: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
            }
        } catch (e: NumberFormatException) {
            Toast.makeText(context, "Please enter a valid duration number", Toast.LENGTH_SHORT).show()
        } catch (e: IllegalArgumentException) {
            Toast.makeText(context, "Invalid category or level selection", Toast.LENGTH_SHORT).show()
        }
    }
}


