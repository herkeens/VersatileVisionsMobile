package com.example.modelingagency.casting

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.modelingagency.R
import com.example.modelingagency.adapter.CastingsAdapter
import com.example.modelingagency.api.ApiClient
import com.example.modelingagency.data.model.Casting
import com.example.modelingagency.data.repository.CastingRepository
import com.example.modelingagency.data.repository.OfflineRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CastingsListActivity : com.example.modelingagency.base.BaseActivity() {
    
    private lateinit var toolbar: Toolbar
    private lateinit var castingsRecyclerView: RecyclerView
    private lateinit var emptyStateLayout: LinearLayout
    private lateinit var castingsAdapter: CastingsAdapter
    private val castingRepository = CastingRepository()
    private lateinit var offlineRepository: OfflineRepository
    
    private val castings = mutableListOf<Casting>()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_castings_list)
        
        // Initialize offline repository
        offlineRepository = OfflineRepository(this)
        
        initializeViews()
        setupToolbar()
        setupRecyclerView()
        loadCastings()
    }
    
    private fun initializeViews() {
        toolbar = findViewById(R.id.toolbar)
        castingsRecyclerView = findViewById(R.id.castingsRecyclerView)
        emptyStateLayout = findViewById(R.id.emptyStateLayout)
    }
    
    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "All Castings"
        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }
    
    private fun setupRecyclerView() {
        val currentUserId = ApiClient.getUserId()
        castingsAdapter = CastingsAdapter(
            castings = castings,
            onItemClick = { casting ->
                // Handle casting item click
                Toast.makeText(this, "Casting: ${casting.title}", Toast.LENGTH_SHORT).show()
                // TODO: Navigate to casting details screen
            },
            onApplyClick = { casting ->
                // Handle apply button click
                showApplyDialog(casting)
            },
            currentUserId = currentUserId
        )
        
        castingsRecyclerView.layoutManager = LinearLayoutManager(this)
        castingsRecyclerView.adapter = castingsAdapter
    }
    
    private fun loadCastings() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val result = castingRepository.getCastings()
                result.fold(
                        onSuccess = { castingsList ->
                            castings.clear()
                            castings.addAll(castingsList)
                            castingsAdapter.notifyDataSetChanged()
                            
                            // Show message if no castings found
                            if (castingsList.isEmpty()) {
                                Toast.makeText(this@CastingsListActivity, "No castings available yet. Admin can add castings from the Admin Dashboard.", Toast.LENGTH_LONG).show()
                            }
                        },
                        onFailure = { exception ->
                            // Show more specific error message
                            val errorMsg = when {
                                exception.message?.contains("FAILED_PRECONDITION") == true -> 
                                    "Firebase security rules issue. Please check user authentication."
                                exception.message?.contains("PERMISSION_DENIED") == true -> 
                                    "Permission denied. Please check Firebase security rules."
                                else -> "Failed to load castings: ${exception.message}"
                            }
                            Toast.makeText(this@CastingsListActivity, errorMsg, Toast.LENGTH_LONG).show()
                        }
                )
            } catch (e: Exception) {
                Toast.makeText(this@CastingsListActivity, "Error loading castings: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun showApplyDialog(casting: Casting) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Apply for Casting")
            .setMessage("Do you want to apply for \"${casting.title}\"?")
            .setPositiveButton("Apply") { _, _ ->
                applyForCasting(casting)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun applyForCasting(casting: Casting) {
        val userId = ApiClient.getUserId()
        
        if (userId.isNullOrEmpty()) {
            Toast.makeText(this, "Please login to apply", Toast.LENGTH_SHORT).show()
            return
        }
        
        CoroutineScope(Dispatchers.Main).launch {
            try {
                // Call backend to apply
                val result = castingRepository.applyToCasting(casting.id)
                result.fold(
                    onSuccess = {
                        Toast.makeText(this@CastingsListActivity, "Application submitted for ${casting.title}", Toast.LENGTH_LONG).show()
                    },
                    onFailure = { e ->
                        Toast.makeText(this@CastingsListActivity, "Failed to submit application: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                )
                
            } catch (e: Exception) {
                Toast.makeText(
                    this@CastingsListActivity, 
                    "Failed to submit application: ${e.message}", 
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
