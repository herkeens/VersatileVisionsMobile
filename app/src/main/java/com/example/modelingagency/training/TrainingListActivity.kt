package com.example.modelingagency.training

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.modelingagency.R
import com.example.modelingagency.api.ApiClient
import com.example.modelingagency.adapter.TrainingsAdapter
import com.example.modelingagency.data.model.Training
import com.example.modelingagency.data.repository.TrainingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TrainingListActivity : com.example.modelingagency.base.BaseActivity() {
    
    private lateinit var toolbar: Toolbar
    private lateinit var trainingsRecyclerView: RecyclerView
    private lateinit var emptyStateLayout: LinearLayout
    private lateinit var searchEditText: EditText
    private lateinit var trainingsAdapter: TrainingsAdapter
    private val trainingRepository = TrainingRepository()
    
    private val trainings = mutableListOf<Training>()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_training_list)
        
        initializeViews()
        setupToolbar()
        setupRecyclerView()
        setupSearch()
        loadTrainings()
    }
    
    private fun initializeViews() {
        toolbar = findViewById(R.id.toolbar)
        trainingsRecyclerView = findViewById(R.id.trainingsRecyclerView)
        emptyStateLayout = findViewById(R.id.emptyStateLayout)
        searchEditText = findViewById(R.id.searchEditText)
    }
    
    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "All Trainings"
        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }
    
    private fun setupRecyclerView() {
        val currentUserId = ApiClient.getUserId()
        trainingsAdapter = TrainingsAdapter(
            trainings = trainings,
            onItemClick = { training ->
                // Handle training item click
                Toast.makeText(this, "Training: ${training.title}", Toast.LENGTH_SHORT).show()
                // TODO: Navigate to training details screen
            },
            onEnrollClick = { training ->
                showEnrollDialog(training)
            },
            currentUserId = currentUserId
        )
        
        trainingsRecyclerView.layoutManager = LinearLayoutManager(this)
        trainingsRecyclerView.adapter = trainingsAdapter
    }
    
    private fun showEnrollDialog(training: Training) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Enroll in Training")
            .setMessage("Do you want to enroll in \"${training.title}\"?")
            .setPositiveButton("Enroll") { _, _ ->
                enrollInTraining(training)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun enrollInTraining(training: Training) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val result = trainingRepository.enrollInTraining(training.id)
                result.fold(
                    onSuccess = {
                        Toast.makeText(this@TrainingListActivity, "Successfully enrolled in ${training.title}", Toast.LENGTH_LONG).show()
                        // Reload trainings to update status
                        loadTrainings()
                    },
                    onFailure = { exception ->
                        Toast.makeText(this@TrainingListActivity, "Failed to enroll: ${exception.message}", Toast.LENGTH_SHORT).show()
                    }
                )
            } catch (e: Exception) {
                Toast.makeText(this@TrainingListActivity, "Error enrolling: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun loadTrainings() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val result = trainingRepository.getTrainings()
                result.fold(
                        onSuccess = { trainingsList ->
                            trainings.clear()
                            trainings.addAll(trainingsList)
                            trainingsAdapter.notifyDataSetChanged()
                            
                            // Show message if no trainings found
                            if (trainingsList.isEmpty()) {
                                Toast.makeText(this@TrainingListActivity, "No trainings available yet. Admin can add trainings from the Admin Dashboard.", Toast.LENGTH_LONG).show()
                            }
                        },
                        onFailure = { exception ->
                            // Show more specific error message
                            val errorMsg = when {
                                exception.message?.contains("FAILED_PRECONDITION") == true -> 
                                    "Firebase security rules issue. Please check user authentication."
                                exception.message?.contains("PERMISSION_DENIED") == true -> 
                                    "Permission denied. Please check Firebase security rules."
                                else -> "Failed to load trainings: ${exception.message}"
                            }
                            Toast.makeText(this@TrainingListActivity, errorMsg, Toast.LENGTH_LONG).show()
                        }
                )
            } catch (e: Exception) {
                Toast.makeText(this@TrainingListActivity, "Error loading trainings: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun setupSearch() {
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                filterTrainings(s.toString())
            }
        })
    }
    
    private fun filterTrainings(query: String) {
        if (query.isEmpty()) {
            // Show all trainings
            setupRecyclerView()
        } else {
            // Filter trainings
            val filteredList = trainings.filter { training ->
                val q = query.trim()
                training.title.contains(q, true) ||
                training.description.contains(q, true) ||
                training.instructor.name.contains(q, true) ||
                training.category.name.contains(q, true)
            }.toMutableList()
            
            trainingsAdapter = TrainingsAdapter(
                trainings = filteredList,
                onItemClick = { training ->
                    Toast.makeText(this, "Training: ${training.title}", Toast.LENGTH_SHORT).show()
                },
                onEnrollClick = { training ->
                    showEnrollDialog(training)
                },
                currentUserId = ApiClient.getUserId()
            )
            trainingsRecyclerView.adapter = trainingsAdapter
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
