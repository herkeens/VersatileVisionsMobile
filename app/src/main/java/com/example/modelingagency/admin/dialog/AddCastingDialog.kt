package com.example.modelingagency.admin.dialog

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.DialogFragment
import com.example.modelingagency.R
import com.example.modelingagency.data.model.Casting
import com.example.modelingagency.data.model.CastingCategory
import com.example.modelingagency.data.model.CastingStatus
import com.example.modelingagency.data.model.Compensation
import com.example.modelingagency.data.model.CompensationType
import com.example.modelingagency.data.model.User
import com.example.modelingagency.data.model.UserRole
import com.example.modelingagency.data.model.ExperienceLevel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.modelingagency.data.repository.CastingRepository

class AddCastingDialog : DialogFragment() {
    
    private lateinit var titleEditText: EditText
    private lateinit var descriptionEditText: EditText
    private lateinit var agencyEditText: EditText
    private lateinit var locationEditText: EditText
    private lateinit var deadlineEditText: EditText
    private lateinit var payRangeEditText: EditText
    private lateinit var categorySpinner: Spinner
    private lateinit var requirementsEditText: EditText
    private lateinit var saveButton: Button
    private lateinit var cancelButton: Button
    
    private var onCastingAdded: ((Casting) -> Unit)? = null
    private var onCastingUpdated: ((Casting) -> Unit)? = null
    private var editingCasting: Casting? = null
    private val castingRepository = CastingRepository()
    
    companion object {
        fun newInstance(onCastingAdded: (Casting) -> Unit): AddCastingDialog {
            val dialog = AddCastingDialog()
            dialog.onCastingAdded = onCastingAdded
            return dialog
        }
        
        fun newEditInstance(casting: Casting, onCastingUpdated: (Casting) -> Unit): AddCastingDialog {
            val dialog = AddCastingDialog()
            dialog.editingCasting = casting
            dialog.onCastingUpdated = onCastingUpdated
            return dialog
        }
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_add_casting, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initializeViews(view)
        setupSpinner()
        setupClickListeners()
        populateFieldsIfEditing()
    }
    
    private fun initializeViews(view: View) {
        titleEditText = view.findViewById(R.id.titleEditText)
        descriptionEditText = view.findViewById(R.id.descriptionEditText)
        agencyEditText = view.findViewById(R.id.agencyEditText)
        locationEditText = view.findViewById(R.id.locationEditText)
        deadlineEditText = view.findViewById(R.id.deadlineEditText)
        payRangeEditText = view.findViewById(R.id.payRangeEditText)
        categorySpinner = view.findViewById(R.id.categorySpinner)
        requirementsEditText = view.findViewById(R.id.requirementsEditText)
        saveButton = view.findViewById(R.id.saveButton)
        cancelButton = view.findViewById(R.id.cancelButton)
    }
    
    private fun setupSpinner() {
        val categories = arrayOf("Fashion", "Beauty", "Commercial", "Runway", "Photography", "Acting")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = adapter
    }
    
    private fun setupClickListeners() {
        saveButton.setOnClickListener {
            if (validateForm()) {
                if (editingCasting != null) {
                    updateCasting()
                } else {
                    saveCasting()
                }
            }
        }
        
        cancelButton.setOnClickListener {
            dismiss()
        }
    }
    
    private fun populateFieldsIfEditing() {
        editingCasting?.let { casting ->
            titleEditText.setText(casting.title)
            descriptionEditText.setText(casting.description)
            agencyEditText.setText(casting.client)
            locationEditText.setText(casting.location)
            deadlineEditText.setText(java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(casting.date))
            payRangeEditText.setText(casting.compensation.amount.toString())
            
            // Set category spinner
            val categories = arrayOf("Fashion", "Beauty", "Commercial", "Runway", "Photography", "Acting")
            val categoryIndex = categories.indexOf(casting.category.name)
            if (categoryIndex >= 0) {
                categorySpinner.setSelection(categoryIndex)
            }
            
            // Set requirements
            val requirementsText = casting.requirements?.specificRequirements?.joinToString(", ") ?: ""
            requirementsEditText.setText(requirementsText)
            
            // Update button text
            saveButton.text = "Update"
        }
    }
    
    private fun validateForm(): Boolean {
        val title = titleEditText.text.toString().trim()
        val description = descriptionEditText.text.toString().trim()
        val agency = agencyEditText.text.toString().trim()
        val location = locationEditText.text.toString().trim()
        val deadline = deadlineEditText.text.toString().trim()
        val payRange = payRangeEditText.text.toString().trim()
        
        if (title.isEmpty()) {
            titleEditText.error = "Title is required"
            return false
        }
        
        if (description.isEmpty()) {
            descriptionEditText.error = "Description is required"
            return false
        }
        
        if (agency.isEmpty()) {
            agencyEditText.error = "Agency is required"
            return false
        }
        
        if (location.isEmpty()) {
            locationEditText.error = "Location is required"
            return false
        }
        
        if (deadline.isEmpty()) {
            deadlineEditText.error = "Deadline is required"
            return false
        }
        
        if (payRange.isEmpty()) {
            payRangeEditText.error = "Pay range is required"
            return false
        }
        
        return true
    }
    
    private fun saveCasting() {
        val requirements = requirementsEditText.text.toString().trim()
            .split("\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        
        // Parse pay range to get amount
        val payRangeStr = payRangeEditText.text.toString().trim()
        val amount = if (payRangeStr.isNotEmpty()) payRangeStr else null
        
        val casting = Casting(
            id = "", // Will be generated by backend
            title = titleEditText.text.toString().trim(),
            description = descriptionEditText.text.toString().trim(),
            client = agencyEditText.text.toString().trim(),
            location = locationEditText.text.toString().trim(),
            date = java.util.Date(), // Use current date as default
            time = "TBD",
            category = CastingCategory.valueOf(categorySpinner.selectedItem.toString().uppercase()),
            requirements = null, // Backend will handle this
            compensation = Compensation(
                type = if (amount != null && amount.isNotEmpty()) CompensationType.PAID else CompensationType.TFP,
                amount = amount,
                currency = "USD"
            ),
            status = CastingStatus.ACTIVE,
            isFeatured = false,
            createdBy = User( // Backend will override this with the authenticated user ID
                id = "",
                email = "",
                displayName = "",
                role = UserRole.ADMIN,
                experience = ExperienceLevel.ADVANCED,
                createdAt = java.util.Date(),
                updatedAt = java.util.Date()
            ),
            createdAt = java.util.Date(),
            updatedAt = java.util.Date()
        )
        
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val result = castingRepository.createCasting(casting)
                result.fold(
                    onSuccess = { savedCasting ->
                        onCastingAdded?.invoke(savedCasting)
                        dismiss()
                    },
                    onFailure = { exception ->
                        Toast.makeText(context, "Failed to save casting: ${exception.message}", Toast.LENGTH_LONG).show()
                    }
                )
            } catch (e: Exception) {
                Toast.makeText(context, "Error saving casting: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
    
    private fun updateCasting() {
        val requirements = requirementsEditText.text.toString().trim()
            .split("\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        
        // Parse pay range to get amount
        val payRangeStr = payRangeEditText.text.toString().trim()
        val amount = if (payRangeStr.isNotEmpty()) payRangeStr else null
        
        val updatedCasting = editingCasting!!.copy(
            title = titleEditText.text.toString().trim(),
            description = descriptionEditText.text.toString().trim(),
            client = agencyEditText.text.toString().trim(),
            location = locationEditText.text.toString().trim(),
            category = CastingCategory.valueOf(categorySpinner.selectedItem.toString().uppercase()),
            compensation = Compensation(
                type = if (amount != null && amount.isNotEmpty()) CompensationType.PAID else CompensationType.TFP,
                amount = amount,
                currency = "USD"
            ),
            updatedAt = java.util.Date()
        )
        
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val result = castingRepository.updateCasting(updatedCasting.id, updatedCasting)
                result.fold(
                    onSuccess = { savedCasting ->
                        onCastingUpdated?.invoke(savedCasting)
                        dismiss()
                    },
                    onFailure = { exception ->
                        Toast.makeText(context, "Failed to update casting: ${exception.message}", Toast.LENGTH_LONG).show()
                    }
                )
            } catch (e: Exception) {
                Toast.makeText(context, "Error updating casting: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
