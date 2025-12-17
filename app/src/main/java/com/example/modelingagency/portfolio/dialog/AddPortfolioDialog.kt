package com.example.modelingagency.portfolio.dialog

import android.app.Dialog
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import androidx.fragment.app.DialogFragment
import com.bumptech.glide.Glide
import com.example.modelingagency.R

data class PortfolioData(
    val title: String,
    val description: String,
    val category: String,
    val height: String,
    val chest: String,
    val bust: String,
    val cup: String,
    val waist: String,
    val hips: String,
    val collar: String,
    val suit: String,
    val shoe: String,
    val hairColor: String,
    val eyeColor: String,
    val instagram: String
)

class AddPortfolioDialog(
    private val imageUri: Uri,
    private val onSave: (PortfolioData) -> Unit
) : DialogFragment() {

    // UI Components
    private lateinit var imagePreview: ImageView
    private lateinit var descriptionEditText: EditText
    private lateinit var categorySpinner: Spinner
    
    // Measurement fields
    private lateinit var heightEditText: EditText
    private lateinit var chestEditText: EditText
    private lateinit var bustEditText: EditText
    private lateinit var cupEditText: EditText
    private lateinit var waistEditText: EditText
    private lateinit var hipsEditText: EditText
    private lateinit var collarEditText: EditText
    private lateinit var suitEditText: EditText
    private lateinit var shoeEditText: EditText
    private lateinit var hairEditText: EditText
    private lateinit var eyesEditText: EditText
    private lateinit var instagramEditText: EditText
    
    private lateinit var saveButton: Button
    private lateinit var cancelButton: Button

    private val categories = listOf(
        "Headshot",
        "Full Body",
        "Runway",
        "Commercial",
        "Editorial",
        "Fashion",
        "Beauty",
        "Lifestyle"
    )

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.window?.requestFeature(Window.FEATURE_NO_TITLE)
        return dialog
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.dialog_add_portfolio_new, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initializeViews(view)
        setupImagePreview()
        setupCategorySpinner()
        setupClickListeners()
    }

    private fun initializeViews(view: View) {
        imagePreview = view.findViewById(R.id.imagePreview)
        descriptionEditText = view.findViewById(R.id.descriptionEditText)
        categorySpinner = view.findViewById(R.id.categorySpinner)
        
        heightEditText = view.findViewById(R.id.heightEditText)
        chestEditText = view.findViewById(R.id.chestEditText)
        bustEditText = view.findViewById(R.id.bustEditText)
        cupEditText = view.findViewById(R.id.cupEditText)
        waistEditText = view.findViewById(R.id.waistEditText)
        hipsEditText = view.findViewById(R.id.hipsEditText)
        collarEditText = view.findViewById(R.id.collarEditText)
        suitEditText = view.findViewById(R.id.suitEditText)
        shoeEditText = view.findViewById(R.id.shoeEditText)
        hairEditText = view.findViewById(R.id.hairEditText)
        eyesEditText = view.findViewById(R.id.eyesEditText)
        instagramEditText = view.findViewById(R.id.instagramEditText)
        
        saveButton = view.findViewById(R.id.saveButton)
        cancelButton = view.findViewById(R.id.cancelButton)
    }

    private fun setupImagePreview() {
        Glide.with(this)
            .load(imageUri)
            .centerCrop()
            .into(imagePreview)
    }

    private fun setupCategorySpinner() {
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            categories
        )
        categorySpinner.adapter = adapter
    }

    private fun setupClickListeners() {
        saveButton.setOnClickListener {
            val description = descriptionEditText.text.toString().trim()
            val category = categorySpinner.selectedItem.toString()
            
            val portfolioData = PortfolioData(
                title = "", // Not used anymore
                description = description,
                category = category,
                height = heightEditText.text.toString().trim(),
                chest = chestEditText.text.toString().trim(),
                bust = bustEditText.text.toString().trim(),
                cup = cupEditText.text.toString().trim(),
                waist = waistEditText.text.toString().trim(),
                hips = hipsEditText.text.toString().trim(),
                collar = collarEditText.text.toString().trim(),
                suit = suitEditText.text.toString().trim(),
                shoe = shoeEditText.text.toString().trim(),
                hairColor = hairEditText.text.toString().trim(),
                eyeColor = eyesEditText.text.toString().trim(),
                instagram = instagramEditText.text.toString().trim()
            )
            
            onSave(portfolioData)
            dismiss()
        }

        cancelButton.setOnClickListener {
            dismiss()
        }
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
}
