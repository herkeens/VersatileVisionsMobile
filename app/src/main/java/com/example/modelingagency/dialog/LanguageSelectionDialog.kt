package com.example.modelingagency.dialog

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import com.example.modelingagency.R
import com.example.modelingagency.utils.LanguageManager

class LanguageSelectionDialog : DialogFragment() {
    
    private var onLanguageSelected: ((String) -> Unit)? = null
    
    companion object {
        fun newInstance(onLanguageSelected: (String) -> Unit): LanguageSelectionDialog {
            val dialog = LanguageSelectionDialog()
            dialog.onLanguageSelected = onLanguageSelected
            return dialog
        }
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_language_selection, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val languages = LanguageManager.getSupportedLanguages()
        val languageCodes = languages.keys.toList()
        val languageNames = languages.values.toList()
        
        // Get current language to highlight it
        val currentLanguage = LanguageManager.getCurrentLanguage(requireContext())
        val currentPosition = languageCodes.indexOf(currentLanguage)
        
        // Use single choice list to show selected language
        val adapter = ArrayAdapter(
            requireContext(), 
            android.R.layout.simple_list_item_single_choice, 
            languageNames
        )
        
        view.findViewById<android.widget.ListView>(R.id.languageListView).apply {
            choiceMode = android.widget.ListView.CHOICE_MODE_SINGLE
            this.adapter = adapter
            
            // Highlight current language
            if (currentPosition >= 0) {
                setItemChecked(currentPosition, true)
            }
            
            onItemClickListener = AdapterView.OnItemClickListener { _, _, position, _ ->
                val selectedLanguage = languageCodes[position]
                // Don't call setLanguage here - let the callback handle it
                onLanguageSelected?.invoke(selectedLanguage)
                dismiss()
            }
        }
        
        view.findViewById<TextView>(R.id.titleText).text = getString(R.string.select_language)
    }
    
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.setTitle(getString(R.string.select_language))
        return dialog
    }
}


