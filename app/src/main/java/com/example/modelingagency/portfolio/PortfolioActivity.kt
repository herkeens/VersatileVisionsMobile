package com.example.modelingagency.portfolio

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.modelingagency.R
import com.example.modelingagency.data.model.PortfolioItem
import com.example.modelingagency.portfolio.adapter.PortfolioAdapter
import com.example.modelingagency.portfolio.dialog.AddPortfolioDialog
import com.example.modelingagency.portfolio.dialog.EditPortfolioDialog
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.example.modelingagency.api.ApiClient
import java.util.*
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

class PortfolioActivity : com.example.modelingagency.base.BaseActivity() {
    
    // UI Components
    private lateinit var toolbar: Toolbar
    private lateinit var editProfileButton: android.widget.ImageButton
    private lateinit var portfolioRecyclerView: RecyclerView
    private lateinit var emptyStateLayout: View
    private lateinit var addPhotoFab: FloatingActionButton
    
    private lateinit var viewModel: PortfolioViewModel
    private lateinit var adapter: PortfolioAdapter
    // Using JWT authentication instead of Firebase Auth
    
    // ImgBB API Key - Get your free key from https://api.imgbb.com/
    private val IMGBB_API_KEY = "36845aca495656b785dc193294b6694f" // Replace with your actual API key
    private val client = OkHttpClient()
    
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            openImagePicker()
        } else {
            Toast.makeText(this, "Permission denied. You need photo access to upload portfolio images.", Toast.LENGTH_LONG).show()
        }
    }
    
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.let { data ->
                // Handle multiple image selection
                val clipData = data.clipData
                if (clipData != null) {
                    // Multiple images selected
                    val imageUris = mutableListOf<Uri>()
                    for (i in 0 until clipData.itemCount) {
                        imageUris.add(clipData.getItemAt(i).uri)
                    }
                    showAddPortfolioDialog(imageUris)
                } else {
                    // Single image selected
                    data.data?.let { uri ->
                        showAddPortfolioDialog(listOf(uri))
                    }
                }
            }
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_portfolio)
        
        initializeViews()
        setupToolbar()
        setupRecyclerView()
        setupViewModel()
        setupClickListeners()
        
        viewModel.loadPortfolio()
    }
    
    private fun initializeViews() {
        toolbar = findViewById(R.id.toolbar)
        editProfileButton = findViewById(R.id.editProfileButton)
        portfolioRecyclerView = findViewById(R.id.portfolioRecyclerView)
        emptyStateLayout = findViewById(R.id.emptyStateLayout)
        addPhotoFab = findViewById(R.id.addPhotoFab)
    }
    
    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }
    
    private fun setupRecyclerView() {
        adapter = PortfolioAdapter(
            onItemClick = { portfolioItem ->
                showPortfolioDetailDialog(portfolioItem)
            },
            onEditClick = { portfolioItem ->
                showEditPortfolioDialog(portfolioItem)
            },
            onDeleteClick = { portfolioItemId ->
                viewModel.deletePortfolioItem(portfolioItemId)
            }
        )
        
        portfolioRecyclerView.apply {
            layoutManager = GridLayoutManager(this@PortfolioActivity, 2)
            adapter = this@PortfolioActivity.adapter
        }
    }
    
    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[PortfolioViewModel::class.java]
        
        viewModel.portfolioItems.observe(this) { items ->
            adapter.submitList(items)
            emptyStateLayout.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        }
        
        viewModel.isLoading.observe(this) { isLoading ->
            // Show/hide loading indicator
        }
        
        viewModel.errorMessage.observe(this) { error ->
            if (error.isNotEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun setupClickListeners() {
        addPhotoFab.setOnClickListener {
            checkPermissionAndOpenPicker()
        }
        
        editProfileButton.setOnClickListener {
            showEditProfileDetailsDialog()
        }
    }
    
    private fun checkPermissionAndOpenPicker() {
        // For Android 13+ (API 33+), use READ_MEDIA_IMAGES
        // For older versions, use READ_EXTERNAL_STORAGE
        val permission = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        
        when {
            ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED -> {
                openImagePicker()
            }
            ActivityCompat.shouldShowRequestPermissionRationale(this, permission) -> {
                Toast.makeText(this, "Permission needed to access photos", Toast.LENGTH_SHORT).show()
                requestPermissionLauncher.launch(permission)
            }
            else -> {
                requestPermissionLauncher.launch(permission)
            }
        }
    }
    
    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true) // Enable multiple selection
        imagePickerLauncher.launch(intent)
    }
    
    private fun showAddPortfolioDialog(imageUris: List<Uri>) {
        if (imageUris.isEmpty()) {
            Toast.makeText(this, "No images selected", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Show dialog for the first image
        val dialog = AddPortfolioDialog(
            imageUri = imageUris[0],
            onSave = { portfolioData ->
                if (imageUris.size == 1) {
                    // Single image - upload directly
                    uploadSingleImage(imageUris[0], portfolioData)
                } else {
                    // Multiple images - upload all then create single portfolio item
                    uploadMultipleImages(imageUris, portfolioData)
                }
            }
        )
        dialog.show(supportFragmentManager, "AddPortfolioDialog")
    }
    
    private fun uploadMultipleImages(imageUris: List<Uri>, portfolioData: com.example.modelingagency.portfolio.dialog.PortfolioData) {
        Toast.makeText(this, "Uploading ${imageUris.size} image(s)...", Toast.LENGTH_SHORT).show()
        
        val uploadedUrls = mutableListOf<String>()
        var failedCount = 0
        
        imageUris.forEachIndexed { index, uri ->
            uploadImageToImgBB(uri, 
                onSuccess = { imageUrl ->
                    uploadedUrls.add(imageUrl)
                    if (uploadedUrls.size + failedCount == imageUris.size) {
                        // All uploads completed - create single portfolio item with all images
                        if (uploadedUrls.isNotEmpty()) {
                            createPortfolioItemWithMultipleImages(uploadedUrls, portfolioData)
                        }
                        showUploadSummary(uploadedUrls.size, failedCount)
                    }
                },
                onFailure = {
                    failedCount++
                    if (uploadedUrls.size + failedCount == imageUris.size) {
                        // All uploads completed
                        if (uploadedUrls.isNotEmpty()) {
                            createPortfolioItemWithMultipleImages(uploadedUrls, portfolioData)
                        }
                        showUploadSummary(uploadedUrls.size, failedCount)
                    }
                }
            )
        }
    }
    
    private fun showUploadSummary(successCount: Int, failureCount: Int) {
        val message = when {
            failureCount == 0 -> "Successfully uploaded $successCount image(s)!"
            successCount == 0 -> "Failed to upload all $failureCount image(s)"
            else -> "Uploaded $successCount image(s), $failureCount failed"
        }
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
    
    private fun uploadImageToImgBB(
        imageUri: Uri,
        onSuccess: (String) -> Unit,
        onFailure: () -> Unit
    ) {
        val authToken = ApiClient.getAuthToken()
        if (authToken != null) {
            if (IMGBB_API_KEY == "YOUR_IMGBB_API_KEY_HERE") {
                Toast.makeText(this, "Please set your ImgBB API key in PortfolioActivity.kt", Toast.LENGTH_LONG).show()
                return
            }
            
            Toast.makeText(this, "Uploading image to ImgBB...", Toast.LENGTH_SHORT).show()
            
            try {
                // Convert URI to base64
                val inputStream = contentResolver.openInputStream(imageUri)
                val bytes = inputStream?.readBytes()
                inputStream?.close()
                
                if (bytes != null) {
                    val base64Image = android.util.Base64.encodeToString(bytes, android.util.Base64.DEFAULT)
                    uploadToImgBB(base64Image, onSuccess, onFailure)
                } else {
                    Toast.makeText(this, "Failed to read image", Toast.LENGTH_SHORT).show()
                    onFailure()
                }
            } catch (e: Exception) {
                Toast.makeText(this, "Upload error: ${e.message}", Toast.LENGTH_LONG).show()
                onFailure()
            }
        } else {
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun uploadToImgBB(
        base64Image: String,
        onSuccess: (String) -> Unit,
        onFailure: () -> Unit
    ) {
        val requestBody = FormBody.Builder()
            .add("key", IMGBB_API_KEY)
            .add("image", base64Image)
            .add("name", "portfolio_${System.currentTimeMillis()}")
            .build()
        
        val request = Request.Builder()
            .url("https://api.imgbb.com/1/upload")
            .post(requestBody)
            .build()
        
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@PortfolioActivity, "Upload failed: ${e.message}", Toast.LENGTH_LONG).show()
                    onFailure()
                }
            }
            
            override fun onResponse(call: Call, response: Response) {
                response.body?.let { responseBody ->
                    val responseString = responseBody.string()
                    try {
                        val jsonResponse = JSONObject(responseString)
                        if (jsonResponse.getBoolean("success")) {
                            val data = jsonResponse.getJSONObject("data")
                            val imageUrl = data.getString("url")
                            val deleteUrl = data.getString("delete_url")
                            
                            runOnUiThread {
                                onSuccess(imageUrl)
                            }
                        } else {
                            runOnUiThread {
                                Toast.makeText(this@PortfolioActivity, "Upload failed: ${jsonResponse.getString("error")}", Toast.LENGTH_LONG).show()
                                onFailure()
                            }
                        }
                    } catch (e: Exception) {
                        runOnUiThread {
                            Toast.makeText(this@PortfolioActivity, "Failed to parse response: ${e.message}", Toast.LENGTH_LONG).show()
                            onFailure()
                        }
                    }
                }
            }
        })
    }

    private fun showPortfolioDetailDialog(portfolioItem: PortfolioItem) {
        val dialog = com.example.modelingagency.portfolio.dialog.PortfolioDetailDialog.newInstance(portfolioItem)
        dialog.setOnEditClickListener { item ->
            showEditPortfolioDialog(item)
        }
        dialog.setOnDeleteClickListener { itemId ->
            viewModel.deletePortfolioItem(itemId)
        }
        dialog.show(supportFragmentManager, "PortfolioDetailDialog")
    }

    private fun showEditPortfolioDialog(portfolioItem: PortfolioItem) {
        val dialog = EditPortfolioDialog.newInstance(portfolioItem)
        dialog.setOnSaveListener { updatedItem ->
            viewModel.updatePortfolioItem(updatedItem.id, updatedItem)
        }
        dialog.show(supportFragmentManager, "EditPortfolioDialog")
    }
    
    private fun showEditProfileDetailsDialog() {
        viewModel.getCurrentUser { user ->
            if (user != null) {
                val dialog = com.example.modelingagency.portfolio.dialog.EditProfileDetailsDialog.newInstance(
                    measurements = user.measurements,
                    height = user.height,
                    hairColor = user.hairColor,
                    eyeColor = user.eyeColor,
                    socialMedia = user.socialMedia
                )
                dialog.setOnSaveListener { measurements, height, hairColor, eyeColor, socialMedia ->
                    viewModel.updateProfileDetails(measurements, height, hairColor, eyeColor, socialMedia)
                }
                dialog.show(supportFragmentManager, "EditProfileDetailsDialog")
            } else {
                Toast.makeText(this, "Failed to load user data", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun uploadSingleImage(imageUri: Uri, portfolioData: com.example.modelingagency.portfolio.dialog.PortfolioData) {
        uploadImageToImgBB(imageUri,
            onSuccess = { imageUrl ->
                createPortfolioItemWithMultipleImages(listOf(imageUrl), portfolioData)
            },
            onFailure = {
                Toast.makeText(this, "Failed to upload image", Toast.LENGTH_SHORT).show()
            }
        )
    }
    
    private fun createPortfolioItemWithMultipleImages(imageUrls: List<String>, portfolioData: com.example.modelingagency.portfolio.dialog.PortfolioData) {
        // Use the first image as the main image for display
        val mainImageUrl = imageUrls.first()
        
        val portfolioItem = PortfolioItem(
            id = UUID.randomUUID().toString(),
            imageUrl = mainImageUrl, // Main image for grid display
            imageUrls = imageUrls, // All uploaded images
            description = portfolioData.description,
            category = portfolioData.category,
            height = portfolioData.height.ifEmpty { null },
            chest = portfolioData.chest.ifEmpty { null },
            bust = portfolioData.bust.ifEmpty { null },
            cup = portfolioData.cup.ifEmpty { null },
            waist = portfolioData.waist.ifEmpty { null },
            hips = portfolioData.hips.ifEmpty { null },
            collar = portfolioData.collar.ifEmpty { null },
            suit = portfolioData.suit.ifEmpty { null },
            shoe = portfolioData.shoe.ifEmpty { null },
            hairColor = portfolioData.hairColor.ifEmpty { null },
            eyeColor = portfolioData.eyeColor.ifEmpty { null },
            instagram = portfolioData.instagram.ifEmpty { null },
            uploadedAt = java.util.Date()
        )
        
        viewModel.addPortfolioItem(portfolioItem)
        Toast.makeText(this, "Portfolio item created with ${imageUrls.size} image(s)!", Toast.LENGTH_SHORT).show()
    }
}
