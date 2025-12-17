package com.example.modelingagency.portfolio.dialog

import android.app.Dialog
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.example.modelingagency.R
import com.example.modelingagency.data.model.PortfolioItem
import com.example.modelingagency.portfolio.adapter.PortfolioImagesAdapter
import java.text.SimpleDateFormat
import java.util.*

class PortfolioDetailDialog : DialogFragment() {
    
    private lateinit var portfolioItem: PortfolioItem
    private var onEditClick: ((PortfolioItem) -> Unit)? = null
    private var onDeleteClick: ((String) -> Unit)? = null
    
    private lateinit var imagesViewPager: ViewPager2
    private lateinit var imageLoadingProgress: ProgressBar
    private lateinit var imageCounter: TextView
    private lateinit var descriptionText: TextView
    private lateinit var categoryText: TextView
    private lateinit var uploadDateText: TextView
    private lateinit var measurementsHeader: TextView
    private lateinit var measurementsText: TextView
    private lateinit var instagramText: TextView
    private lateinit var closeButton: ImageButton
    private lateinit var editButton: Button
    private lateinit var deleteButton: Button
    
    companion object {
        fun newInstance(portfolioItem: PortfolioItem): PortfolioDetailDialog {
            val dialog = PortfolioDetailDialog()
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
    ): View? {
        return inflater.inflate(R.layout.dialog_portfolio_detail, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initializeViews(view)
        setupData()
        setupClickListeners()
    }
    
    private fun initializeViews(view: View) {
        imagesViewPager = view.findViewById(R.id.imagesViewPager)
        imageLoadingProgress = view.findViewById(R.id.imageLoadingProgress)
        imageCounter = view.findViewById(R.id.imageCounter)
        descriptionText = view.findViewById(R.id.descriptionText)
        categoryText = view.findViewById(R.id.categoryText)
        uploadDateText = view.findViewById(R.id.uploadDateText)
        measurementsHeader = view.findViewById(R.id.measurementsHeader)
        measurementsText = view.findViewById(R.id.measurementsText)
        instagramText = view.findViewById(R.id.instagramText)
        closeButton = view.findViewById(R.id.closeButton)
        editButton = view.findViewById(R.id.editButton)
        deleteButton = view.findViewById(R.id.deleteButton)
    }
    
    private fun setupData() {
        // Debug logging
        android.util.Log.d("PortfolioDetailDialog", "=== Portfolio Item Debug ===")
        android.util.Log.d("PortfolioDetailDialog", "Main imageUrl: ${portfolioItem.imageUrl}")
        android.util.Log.d("PortfolioDetailDialog", "imageUrls size: ${portfolioItem.imageUrls.size}")
        android.util.Log.d("PortfolioDetailDialog", "imageUrls: ${portfolioItem.imageUrls}")
        
        // Setup ViewPager2 with images
        val allImages = if (portfolioItem.imageUrls.isNotEmpty()) {
            portfolioItem.imageUrls
        } else {
            listOf(portfolioItem.imageUrl) // Fallback to single image
        }
        
        android.util.Log.d("PortfolioDetailDialog", "Final allImages size: ${allImages.size}")
        android.util.Log.d("PortfolioDetailDialog", "Final allImages: $allImages")
        
        val adapter = PortfolioImagesAdapter(allImages)
        imagesViewPager.adapter = adapter
        
        // Show/hide image counter based on number of images
        if (allImages.size > 1) {
            imageCounter.visibility = View.VISIBLE
            imageCounter.text = "1 / ${allImages.size}"
            
            // Update counter when page changes
            imagesViewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    imageCounter.text = "${position + 1} / ${allImages.size}"
                }
            })
        } else {
            imageCounter.visibility = View.GONE
        }
        
        // Hide loading indicator
        imageLoadingProgress.visibility = View.GONE
        
        // Set description
        descriptionText.text = portfolioItem.description.ifEmpty { "No description" }
        
        // Set category
        categoryText.text = "Category: ${portfolioItem.category.capitalize(Locale.ROOT)}"
        
        // Format and set upload date
        val dateFormat = SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault())
        uploadDateText.text = "Uploaded: ${dateFormat.format(portfolioItem.uploadedAt)}"
        
        // Build measurements text
        val measurements = buildList {
            portfolioItem.height?.takeIf { it.isNotEmpty() }?.let { add("Height: $it") }
            portfolioItem.chest?.takeIf { it.isNotEmpty() }?.let { add("Chest: $it") }
            portfolioItem.bust?.takeIf { it.isNotEmpty() }?.let { add("Bust: $it") }
            portfolioItem.cup?.takeIf { it.isNotEmpty() }?.let { add("Cup: $it") }
            portfolioItem.waist?.takeIf { it.isNotEmpty() }?.let { add("Waist: $it") }
            portfolioItem.hips?.takeIf { it.isNotEmpty() }?.let { add("Hips: $it") }
            portfolioItem.collar?.takeIf { it.isNotEmpty() }?.let { add("Collar: $it") }
            portfolioItem.suit?.takeIf { it.isNotEmpty() }?.let { add("Suit: $it") }
            portfolioItem.shoe?.takeIf { it.isNotEmpty() }?.let { add("Shoe: $it") }
            portfolioItem.hairColor?.takeIf { it.isNotEmpty() }?.let { add("Hair: $it") }
            portfolioItem.eyeColor?.takeIf { it.isNotEmpty() }?.let { add("Eyes: $it") }
        }
        
        if (measurements.isNotEmpty()) {
            measurementsHeader.visibility = View.VISIBLE
            measurementsText.visibility = View.VISIBLE
            measurementsText.text = measurements.joinToString("\n")
        }
        
        // Show Instagram if available
        portfolioItem.instagram?.takeIf { it.isNotEmpty() }?.let { instagram ->
            instagramText.visibility = View.VISIBLE
            instagramText.text = "Instagram: @$instagram"
        }
    }
    
    private fun setupClickListeners() {
        closeButton.setOnClickListener {
            dismiss()
        }
        
        editButton.setOnClickListener {
            onEditClick?.invoke(portfolioItem)
            dismiss()
        }
        
        deleteButton.setOnClickListener {
            onDeleteClick?.invoke(portfolioItem.id)
            dismiss()
        }
    }
    
    fun setOnEditClickListener(listener: (PortfolioItem) -> Unit) {
        onEditClick = listener
    }
    
    fun setOnDeleteClickListener(listener: (String) -> Unit) {
        onDeleteClick = listener
    }
    
    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
}

