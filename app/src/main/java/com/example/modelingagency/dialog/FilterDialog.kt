package com.example.modelingagency.dialog

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import androidx.fragment.app.DialogFragment
import com.example.modelingagency.R

class FilterDialog : DialogFragment() {
    
    private var onFilterApplied: ((FilterOptions) -> Unit)? = null
    
    private lateinit var categoryCheckboxes: LinearLayout
    private lateinit var applyButton: Button
    private lateinit var clearButton: Button
    
    private val selectedCategories = mutableSetOf<String>()
    
    companion object {
        private const val ARG_FILTER_TYPE = "filter_type"
        
        fun newInstance(filterType: String = "casting"): FilterDialog {
            val dialog = FilterDialog()
            val args = Bundle()
            args.putString(ARG_FILTER_TYPE, filterType)
            dialog.arguments = args
            return dialog
        }
    }
    
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return super.onCreateDialog(savedInstanceState).apply {
            window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_filter, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViews(view)
        setupClickListeners()
        populateFilters()
    }
    
    private fun setupViews(view: View) {
        categoryCheckboxes = view.findViewById(R.id.categoryCheckboxes)
        applyButton = view.findViewById(R.id.applyButton)
        clearButton = view.findViewById(R.id.clearButton)
    }
    
    private fun setupClickListeners() {
        applyButton.setOnClickListener {
            val filterOptions = FilterOptions(
                categories = selectedCategories.toList()
            )
            onFilterApplied?.invoke(filterOptions)
            dismiss()
        }
        
        clearButton.setOnClickListener {
            selectedCategories.clear()
            updateCheckboxes()
        }
    }
    
    private fun populateFilters() {
        val filterType = arguments?.getString(ARG_FILTER_TYPE) ?: "casting"
        
        val categories = if (filterType == "casting") {
            listOf("Fashion", "Commercial", "Editorial", "Runway", "Photography", "Video")
        } else {
            listOf("Posing", "Walking", "Acting", "Photography", "Business", "Makeup")
        }
        
        categoryCheckboxes.removeAllViews()
        
        categories.forEach { category ->
            val checkBox = CheckBox(requireContext()).apply {
                text = category
                textSize = 16f
                setTextColor(resources.getColor(R.color.black, null))
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        selectedCategories.add(category)
                    } else {
                        selectedCategories.remove(category)
                    }
                }
            }
            categoryCheckboxes.addView(checkBox)
        }
    }
    
    private fun updateCheckboxes() {
        for (i in 0 until categoryCheckboxes.childCount) {
            val checkBox = categoryCheckboxes.getChildAt(i) as CheckBox
            checkBox.isChecked = selectedCategories.contains(checkBox.text.toString())
        }
    }
    
    fun setOnFilterAppliedListener(listener: (FilterOptions) -> Unit) {
        onFilterApplied = listener
    }
    
    data class FilterOptions(
        val categories: List<String> = emptyList(),
        val location: String? = null,
        val dateRange: Pair<Long, Long>? = null
    )
}
