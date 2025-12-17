package com.example.modelingagency.portfolio.dialog

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.DialogFragment
import com.example.modelingagency.R
import com.example.modelingagency.data.model.PortfolioItem

class EditPortfolioDialog : DialogFragment() {

    private lateinit var portfolioItem: PortfolioItem
    private var onSaveListener: ((PortfolioItem) -> Unit)? = null
    
    // UI Components
    private lateinit var descriptionEditText: EditText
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

    companion object {
        fun newInstance(portfolioItem: PortfolioItem): EditPortfolioDialog {
            val dialog = EditPortfolioDialog()
            dialog.portfolioItem = portfolioItem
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
    ): View {
        return inflater.inflate(R.layout.dialog_edit_portfolio_new, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initializeViews(view)
        populateData()
        setupClickListeners()
    }

    private fun initializeViews(view: View) {
        descriptionEditText = view.findViewById(R.id.descriptionEditText)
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

    private fun populateData() {
        descriptionEditText.setText(portfolioItem.description)
        heightEditText.setText(portfolioItem.height ?: "")
        chestEditText.setText(portfolioItem.chest ?: "")
        bustEditText.setText(portfolioItem.bust ?: "")
        cupEditText.setText(portfolioItem.cup ?: "")
        waistEditText.setText(portfolioItem.waist ?: "")
        hipsEditText.setText(portfolioItem.hips ?: "")
        collarEditText.setText(portfolioItem.collar ?: "")
        suitEditText.setText(portfolioItem.suit ?: "")
        shoeEditText.setText(portfolioItem.shoe ?: "")
        hairEditText.setText(portfolioItem.hairColor ?: "")
        eyesEditText.setText(portfolioItem.eyeColor ?: "")
        instagramEditText.setText(portfolioItem.instagram ?: "")
    }

    private fun setupClickListeners() {
        saveButton.setOnClickListener {
            val updatedItem = portfolioItem.copy(
                description = descriptionEditText.text.toString().trim(),
                height = heightEditText.text.toString().trim().ifEmpty { null },
                chest = chestEditText.text.toString().trim().ifEmpty { null },
                bust = bustEditText.text.toString().trim().ifEmpty { null },
                cup = cupEditText.text.toString().trim().ifEmpty { null },
                waist = waistEditText.text.toString().trim().ifEmpty { null },
                hips = hipsEditText.text.toString().trim().ifEmpty { null },
                collar = collarEditText.text.toString().trim().ifEmpty { null },
                suit = suitEditText.text.toString().trim().ifEmpty { null },
                shoe = shoeEditText.text.toString().trim().ifEmpty { null },
                hairColor = hairEditText.text.toString().trim().ifEmpty { null },
                eyeColor = eyesEditText.text.toString().trim().ifEmpty { null },
                instagram = instagramEditText.text.toString().trim().ifEmpty { null }
            )
            
            onSaveListener?.invoke(updatedItem)
            dismiss()
        }

        cancelButton.setOnClickListener {
            dismiss()
        }
    }

    fun setOnSaveListener(listener: (PortfolioItem) -> Unit) {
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
