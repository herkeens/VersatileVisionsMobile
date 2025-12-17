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
import com.example.modelingagency.data.model.TrainingStatus
import com.example.modelingagency.data.model.Instructor
import com.example.modelingagency.data.model.DurationUnit
import com.example.modelingagency.data.model.Price
import com.example.modelingagency.data.model.PriceType
import com.example.modelingagency.data.model.TrainingSchedule
import com.example.modelingagency.data.model.TrainingLocation
import com.example.modelingagency.data.model.LocationType
import com.example.modelingagency.data.model.User
import com.example.modelingagency.data.model.UserRole
import com.example.modelingagency.data.model.ExperienceLevel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.modelingagency.data.repository.TrainingRepository

class AddTrainingDialog : DialogFragment() {
    
    private lateinit var titleEditText: EditText
    private lateinit var descriptionEditText: EditText
    private lateinit var categorySpinner: Spinner
    private lateinit var durationEditText: EditText
    private lateinit var levelSpinner: Spinner
    private lateinit var instructorEditText: EditText
    private lateinit var saveButton: Button
    private lateinit var cancelButton: Button
    
    private var onTrainingAdded: ((Training) -> Unit)? = null
    private val trainingRepository = TrainingRepository()
    
    companion object {
        fun newInstance(onTrainingAdded: (Training) -> Unit): AddTrainingDialog {
            val dialog = AddTrainingDialog()
            dialog.onTrainingAdded = onTrainingAdded
            return dialog
        }
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_add_training, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initializeViews(view)
        setupSpinners()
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
        val categories = arrayOf("Runway", "Photography", "Acting", "Business", "Modeling", "Communication")
        val categoryAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = categoryAdapter
        
        // Level spinner
        val levels = arrayOf("Beginner", "Intermediate", "Advanced")
        val levelAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, levels)
        levelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        levelSpinner.adapter = levelAdapter
    }
    
    private fun setupClickListeners() {
        saveButton.setOnClickListener {
            if (validateForm()) {
                saveTraining()
            }
        }
        
        cancelButton.setOnClickListener {
            dismiss()
        }
    }
    
    private fun validateForm(): Boolean {
        val title = titleEditText.text.toString().trim()
        val description = descriptionEditText.text.toString().trim()
        val duration = durationEditText.text.toString().trim()
        val instructor = instructorEditText.text.toString().trim()
        
        if (title.isEmpty()) {
            titleEditText.error = "Title is required"
            return false
        }
        
        if (description.isEmpty()) {
            descriptionEditText.error = "Description is required"
            return false
        }
        
        if (duration.isEmpty()) {
            durationEditText.error = "Duration is required"
            return false
        }
        
        if (instructor.isEmpty()) {
            instructorEditText.error = "Instructor is required"
            return false
        }
        
        return true
    }
    
    private fun saveTraining() {
        // Get current user info from JWT token or use default admin values
        val userId = com.example.modelingagency.api.ApiClient.getAuthToken()?.let { token ->
            // Extract user ID from JWT token if needed, or use a default
            "admin_user_id"
        } ?: "admin_user_id"
        
        val userEmail = "admin@modelingagency.com"
        
        // Create a minimal User object for createdBy
        val createdBy = User(
            id = userId,
            email = userEmail,
            displayName = "Admin",
            role = UserRole.ADMIN,
            experience = ExperienceLevel.ADVANCED,
            createdAt = java.util.Date(),
            updatedAt = java.util.Date()
        )
        
        // Parse duration string to Int
        val durationValue = durationEditText.text.toString().trim().toIntOrNull() ?: 1
        
        val training = Training(
            id = "", // Will be generated by backend
            title = titleEditText.text.toString().trim(),
            description = descriptionEditText.text.toString().trim(),
            instructor = Instructor(
                name = instructorEditText.text.toString().trim(),
                bio = null,
                experience = null,
                profileImageUrl = null
            ),
            duration = durationValue,
            durationUnit = DurationUnit.HOURS,
            level = TrainingLevel.valueOf(levelSpinner.selectedItem.toString().uppercase()),
            category = TrainingCategory.valueOf(categorySpinner.selectedItem.toString().uppercase()),
            price = Price(
                amount = 0.0,
                currency = "USD",
                type = PriceType.FREE
            ),
            schedule = TrainingSchedule(
                startDate = java.util.Date(),
                endDate = null,
                timeSlots = emptyList()
            ),
            location = TrainingLocation(
                type = LocationType.ONLINE,
                address = null,
                city = null,
                state = null,
                country = null,
                onlineLink = null,
                meetingId = null
            ),
            status = TrainingStatus.PUBLISHED,
            isFeatured = false,
            createdBy = createdBy,
            createdAt = java.util.Date(),
            updatedAt = java.util.Date()
        )
        
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val result = trainingRepository.createTraining(training)
                result.fold(
                    onSuccess = { savedTraining ->
                        onTrainingAdded?.invoke(savedTraining)
                        dismiss()
                    },
                    onFailure = { exception ->
                        Toast.makeText(context, "Failed to save training: ${exception.message}", Toast.LENGTH_LONG).show()
                    }
                )
            } catch (e: Exception) {
                Toast.makeText(context, "Error saving training: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
