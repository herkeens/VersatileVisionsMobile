package com.example.modelingagency.admin.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.modelingagency.R
import com.example.modelingagency.admin.adapter.TrainingsAdminAdapter
import com.example.modelingagency.admin.dialog.EditTrainingDialog
import com.example.modelingagency.data.model.Training
import com.example.modelingagency.data.repository.TrainingRepository
import android.widget.LinearLayout
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AdminTrainingsFragment : Fragment() {
    
    private lateinit var trainingsRecyclerView: RecyclerView
    private lateinit var emptyStateLayout: LinearLayout
    private lateinit var trainingsAdapter: TrainingsAdminAdapter
    private val trainingRepository = TrainingRepository()
    
    private val trainings = mutableListOf<Training>()
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_admin_trainings, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initializeViews(view)
        setupRecyclerView()
        loadTrainings()
    }
    
    private fun initializeViews(view: View) {
        trainingsRecyclerView = view.findViewById(R.id.trainingsRecyclerView)
        emptyStateLayout = view.findViewById(R.id.emptyStateLayout)
    }
    
    private fun setupRecyclerView() {
        trainingsAdapter = TrainingsAdminAdapter(
            trainings = trainings,
            onItemClick = { training ->
                // Handle training item click
                Toast.makeText(context, "Training clicked: ${training.title}", Toast.LENGTH_SHORT).show()
            },
            onEditClick = { trainingId ->
                // Handle edit click
                val training = trainings.find { it.id == trainingId }
                if (training != null) {
                    val dialog = EditTrainingDialog.newInstance(training) { updatedTraining ->
                        // Update the training in the list
                        val index = trainings.indexOfFirst { it.id == trainingId }
                        if (index != -1) {
                            trainings[index] = updatedTraining
                            trainingsAdapter.notifyItemChanged(index)
                        }
                    }
                    dialog.show(parentFragmentManager, "EditTrainingDialog")
                } else {
                    Toast.makeText(context, "Training not found", Toast.LENGTH_SHORT).show()
                }
            },
            onDeleteClick = { trainingId ->
                // Handle delete click - show confirmation dialog
                androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("Delete Training")
                    .setMessage("Are you sure you want to delete this training?")
                    .setPositiveButton("Delete") { _, _ ->
                        removeTraining(trainingId)
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        )
        
        trainingsRecyclerView.layoutManager = LinearLayoutManager(context)
        trainingsRecyclerView.adapter = trainingsAdapter
    }
    
    private fun loadTrainings() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val result = trainingRepository.getTrainings()
                result.fold(
                        onSuccess = { trainingsList ->
                            trainings.clear()
                            trainings.addAll(trainingsList)
                            
                            if (trainings.isEmpty()) {
                                emptyStateLayout.visibility = View.VISIBLE
                                trainingsRecyclerView.visibility = View.GONE
                            } else {
                                emptyStateLayout.visibility = View.GONE
                                trainingsRecyclerView.visibility = View.VISIBLE
                                trainingsAdapter.notifyDataSetChanged()
                            }
                        },
                        onFailure = { exception ->
                            Toast.makeText(context, "Failed to load trainings: ${exception.message}", Toast.LENGTH_SHORT).show()
                            // Show empty state on error
                            emptyStateLayout.visibility = View.VISIBLE
                            trainingsRecyclerView.visibility = View.GONE
                        }
                )
            } catch (e: Exception) {
                Toast.makeText(context, "Error loading trainings: ${e.message}", Toast.LENGTH_SHORT).show()
                emptyStateLayout.visibility = View.VISIBLE
                trainingsRecyclerView.visibility = View.GONE
            }
        }
    }
    
    private fun getSampleTrainings(): List<Training> {
        // Samples are no longer needed - trainings are loaded from API
        return emptyList()
    }
    
    fun addTraining(training: Training) {
        trainings.add(0, training)
        trainingsAdapter.notifyItemInserted(0)
        
        if (trainings.size == 1) {
            emptyStateLayout.visibility = View.GONE
            trainingsRecyclerView.visibility = View.VISIBLE
        }
    }
    
    fun removeTraining(trainingId: String) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val result = trainingRepository.deleteTraining(trainingId)
                result.fold(
                    onSuccess = {
                        val index = trainings.indexOfFirst { it.id == trainingId }
                        if (index != -1) {
                            trainings.removeAt(index)
                            trainingsAdapter.notifyItemRemoved(index)
                            
                            if (trainings.isEmpty()) {
                                emptyStateLayout.visibility = View.VISIBLE
                                trainingsRecyclerView.visibility = View.GONE
                            }
                        }
                    },
                    onFailure = { exception ->
                        Toast.makeText(context, "Failed to delete training: ${exception.message}", Toast.LENGTH_SHORT).show()
                    }
                )
            } catch (e: Exception) {
                Toast.makeText(context, "Error deleting training: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
