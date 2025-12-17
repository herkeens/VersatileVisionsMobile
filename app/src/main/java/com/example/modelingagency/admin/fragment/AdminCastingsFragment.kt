package com.example.modelingagency.admin.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.modelingagency.R
import com.example.modelingagency.admin.adapter.CastingsAdminAdapter
import com.example.modelingagency.admin.dialog.AddCastingDialog
import com.example.modelingagency.admin.dialog.CastingApplicationsDialog
import com.example.modelingagency.data.model.Casting
import com.example.modelingagency.data.repository.CastingRepository
import android.widget.LinearLayout
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AdminCastingsFragment : Fragment() {
    
    private lateinit var castingsRecyclerView: RecyclerView
    private lateinit var emptyStateLayout: LinearLayout
    private lateinit var castingsAdapter: CastingsAdminAdapter
    private val castingRepository = CastingRepository()
    
    private val castings = mutableListOf<Casting>()
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_admin_castings, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initializeViews(view)
        setupRecyclerView()
        loadCastings()
    }
    
    private fun initializeViews(view: View) {
        castingsRecyclerView = view.findViewById(R.id.castingsRecyclerView)
        emptyStateLayout = view.findViewById(R.id.emptyStateLayout)
    }
    
    private fun setupRecyclerView() {
        castingsAdapter = CastingsAdminAdapter(
            castings = castings,
            onItemClick = { casting ->
                // Open applications dialog for this casting
                val dialog = CastingApplicationsDialog.newInstance(casting.id, casting.title)
                dialog.show(parentFragmentManager, "CastingApplicationsDialog")
            },
            onEditClick = { castingId ->
                // Handle edit click - open edit dialog
                val casting = castings.find { it.id == castingId }
                casting?.let {
                    val dialog = AddCastingDialog.newEditInstance(
                        casting = it,
                        onCastingUpdated = { updatedCasting ->
                            // Update the casting in the list
                            val index = castings.indexOfFirst { c -> c.id == updatedCasting.id }
                            if (index >= 0) {
                                castings[index] = updatedCasting
                                castingsAdapter.notifyItemChanged(index)
                            }
                        }
                    )
                    dialog.show(parentFragmentManager, "EditCastingDialog")
                }
            },
            onDeleteClick = { castingId ->
                // Handle delete click - show confirmation dialog
                androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("Delete Casting")
                    .setMessage("Are you sure you want to delete this casting?")
                    .setPositiveButton("Delete") { _, _ ->
                        removeCasting(castingId)
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        )
        
        castingsRecyclerView.layoutManager = LinearLayoutManager(context)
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
                            
                            if (castings.isEmpty()) {
                                emptyStateLayout.visibility = View.VISIBLE
                                castingsRecyclerView.visibility = View.GONE
                            } else {
                                emptyStateLayout.visibility = View.GONE
                                castingsRecyclerView.visibility = View.VISIBLE
                                castingsAdapter.notifyDataSetChanged()
                            }
                        },
                        onFailure = { exception ->
                            Toast.makeText(context, "Failed to load castings: ${exception.message}", Toast.LENGTH_SHORT).show()
                            // Show empty state on error
                            emptyStateLayout.visibility = View.VISIBLE
                            castingsRecyclerView.visibility = View.GONE
                        }
                )
            } catch (e: Exception) {
                Toast.makeText(context, "Error loading castings: ${e.message}", Toast.LENGTH_SHORT).show()
                emptyStateLayout.visibility = View.VISIBLE
                castingsRecyclerView.visibility = View.GONE
            }
        }
    }
    
    private fun getSampleCastings(): List<Casting> {
        // Samples are no longer needed - castings are loaded from API
        return emptyList()
    }
    
    fun addCasting(casting: Casting) {
        castings.add(0, casting)
        castingsAdapter.notifyItemInserted(0)
        
        if (castings.size == 1) {
            emptyStateLayout.visibility = View.GONE
            castingsRecyclerView.visibility = View.VISIBLE
        }
    }
    
    fun removeCasting(castingId: String) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val result = castingRepository.deleteCasting(castingId)
                result.fold(
                    onSuccess = {
                        val index = castings.indexOfFirst { it.id == castingId }
                        if (index != -1) {
                            castings.removeAt(index)
                            castingsAdapter.notifyItemRemoved(index)
                            
                            if (castings.isEmpty()) {
                                emptyStateLayout.visibility = View.VISIBLE
                                castingsRecyclerView.visibility = View.GONE
                            }
                        }
                    },
                    onFailure = { exception ->
                        Toast.makeText(context, "Failed to delete casting: ${exception.message}", Toast.LENGTH_SHORT).show()
                    }
                )
            } catch (e: Exception) {
                Toast.makeText(context, "Error deleting casting: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
