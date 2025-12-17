package com.example.modelingagency.portfolio.dialog

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.example.modelingagency.R
import com.example.modelingagency.data.model.Measurements
import com.example.modelingagency.data.model.SocialMedia

class EditProfileDetailsDialog : DialogFragment() {
    
    private var onSaveListener: ((Measurements, String, String, String, SocialMedia) -> Unit)? = null
    
    // Measurement fields
    private lateinit var heightEditText: EditText
    private lateinit var chestEditText: EditText
    private lateinit var collarEditText: EditText
    private lateinit var waistEditText: EditText
    private lateinit var suitEditText: EditText
    private lateinit var shoeEditText: EditText
    private lateinit var hairEditText: EditText
    private lateinit var eyesEditText: EditText
    private lateinit var cupEditText: EditText
    private lateinit var hipsEditText: EditText
    private lateinit var bustEditText: EditText
    
    // Social media
    private lateinit var instagramEditText: EditText
    
    private lateinit var saveButton: Button
    private lateinit var cancelButton: Button
    
    // Existing data
    private var currentMeasurements: Measurements? = null
    private var currentHeight: String? = null
    private var currentHairColor: String? = null
    private var currentEyeColor: String? = null
    private var currentSocialMedia: SocialMedia? = null
    
    companion object {
        fun newInstance(
            measurements: Measurements?,
            height: String?,
            hairColor: String?,
            eyeColor: String?,
            socialMedia: SocialMedia?
        ): EditProfileDetailsDialog {
            val dialog = EditProfileDetailsDialog()
            dialog.currentMeasurements = measurements
            dialog.currentHeight = height
            dialog.currentHairColor = hairColor
            dialog.currentEyeColor = eyeColor
            dialog.currentSocialMedia = socialMedia
            return dialog
        }
    }
    
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.window?.requestFeature(Window.FEATURE_NO_TITLE)
        return dialog
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_edit_profile_details, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initializeViews(view)
        populateExistingData()
        setupClickListeners()
    }
    
    private fun initializeViews(view: View) {
        heightEditText = view.findViewById(R.id.heightEditText)
        chestEditText = view.findViewById(R.id.chestEditText)
        collarEditText = view.findViewById(R.id.collarEditText)
        waistEditText = view.findViewById(R.id.waistEditText)
        suitEditText = view.findViewById(R.id.suitEditText)
        shoeEditText = view.findViewById(R.id.shoeEditText)
        hairEditText = view.findViewById(R.id.hairEditText)
        eyesEditText = view.findViewById(R.id.eyesEditText)
        cupEditText = view.findViewById(R.id.cupEditText)
        hipsEditText = view.findViewById(R.id.hipsEditText)
        bustEditText = view.findViewById(R.id.bustEditText)
        instagramEditText = view.findViewById(R.id.instagramEditText)
        saveButton = view.findViewById(R.id.saveButton)
        cancelButton = view.findViewById(R.id.cancelButton)
    }
    
    private fun populateExistingData() {
        currentHeight?.let { heightEditText.setText(it) }
        currentHairColor?.let { hairEditText.setText(it) }
        currentEyeColor?.let { eyesEditText.setText(it) }
        
        currentMeasurements?.let { measurements ->
            chestEditText.setText(measurements.chest ?: "")
            waistEditText.setText(measurements.waist ?: "")
            hipsEditText.setText(measurements.hips ?: "")
            bustEditText.setText(measurements.bust ?: "")
            cupEditText.setText(measurements.cup ?: "")
            collarEditText.setText(measurements.collar ?: "")
            suitEditText.setText(measurements.suit ?: "")
            shoeEditText.setText(measurements.shoe ?: "")
        }
        
        currentSocialMedia?.let { social ->
            instagramEditText.setText(social.instagram ?: "")
        }
    }
    
    private fun setupClickListeners() {
        saveButton.setOnClickListener {
            saveProfileDetails()
        }
        
        cancelButton.setOnClickListener {
            dismiss()
        }
    }
    
    private fun saveProfileDetails() {
        val measurements = Measurements(
            chest = chestEditText.text.toString().trim().ifEmpty { null },
            waist = waistEditText.text.toString().trim().ifEmpty { null },
            hips = hipsEditText.text.toString().trim().ifEmpty { null },
            bust = bustEditText.text.toString().trim().ifEmpty { null },
            cup = cupEditText.text.toString().trim().ifEmpty { null },
            collar = collarEditText.text.toString().trim().ifEmpty { null },
            suit = suitEditText.text.toString().trim().ifEmpty { null },
            shoe = shoeEditText.text.toString().trim().ifEmpty { null }
        )
        
        val height = heightEditText.text.toString().trim()
        val hairColor = hairEditText.text.toString().trim()
        val eyeColor = eyesEditText.text.toString().trim()
        
        val socialMedia = SocialMedia(
            instagram = instagramEditText.text.toString().trim().ifEmpty { null },
            facebook = currentSocialMedia?.facebook,
            twitter = currentSocialMedia?.twitter,
            website = currentSocialMedia?.website
        )
        
        onSaveListener?.invoke(measurements, height, hairColor, eyeColor, socialMedia)
        dismiss()
    }
    
    fun setOnSaveListener(listener: (Measurements, String, String, String, SocialMedia) -> Unit) {
        onSaveListener = listener
    }
    
    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
}

