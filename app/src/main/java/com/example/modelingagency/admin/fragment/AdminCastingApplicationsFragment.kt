package com.example.modelingagency.admin.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.modelingagency.R
import com.example.modelingagency.admin.adapter.ApplicationsAdapter
import com.example.modelingagency.data.repository.CastingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AdminCastingApplicationsFragment : Fragment() {

    private lateinit var applicationsRecyclerView: RecyclerView
    private lateinit var emptyStateLayout: LinearLayout
    private lateinit var applicationsAdapter: ApplicationsAdapter
    private val castingRepository = CastingRepository()

    private val applications = mutableListOf<ApplicationsAdapter.ApplicationItem>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_admin_applications, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initializeViews(view)
        setupRecyclerView()
        loadCastingApplications()
    }

    private fun initializeViews(view: View) {
        applicationsRecyclerView = view.findViewById(R.id.applicationsRecyclerView)
        emptyStateLayout = view.findViewById(R.id.emptyStateLayout)
    }

    private fun setupRecyclerView() {
        applicationsAdapter = ApplicationsAdapter(
            applications = applications,
            onApproveClick = { item -> updateApplicationStatus(item, "accepted") },
            onRejectClick = { item -> updateApplicationStatus(item, "rejected") }
        )
        applicationsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        applicationsRecyclerView.adapter = applicationsAdapter
    }

    private fun loadCastingApplications() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                applications.clear()
                val castingsResult = castingRepository.getAllCastingsForAdmin()
                castingsResult.fold(
                    onSuccess = { castings ->
                        castings.forEach { casting ->
                            // Fetch applications for each casting
                            val appsResult = castingRepository.getCastingApplications(casting.id)
                            appsResult.fold(
                                onSuccess = { apps ->
                                    apps.forEach { app ->
                                        applications.add(
                                            ApplicationsAdapter.ApplicationItem(
                                                id = app.userId + casting.id,
                                                castingId = casting.id,
                                                trainingId = null,
                                                userId = app.userId,
                                                userName = app.userName,
                                                appliedAt = app.appliedAt,
                                                status = app.status,
                                                notes = app.notes,
                                                title = casting.title,
                                                type = "casting"
                                            )
                                        )
                                    }
                                    applicationsAdapter.notifyDataSetChanged()
                                },
                                onFailure = { exception ->
                                    Toast.makeText(context, "Failed to load casting applications: ${exception.message}", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                        emptyStateLayout.visibility = if (applications.isEmpty()) View.VISIBLE else View.GONE
                    },
                    onFailure = { exception ->
                        Toast.makeText(context, "Failed to load castings: ${exception.message}", Toast.LENGTH_SHORT).show()
                    }
                )
            } catch (e: Exception) {
                Toast.makeText(context, "Error loading applications: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateApplicationStatus(item: ApplicationsAdapter.ApplicationItem, status: String) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val result = castingRepository.updateApplicationStatus(item.castingId!!, item.userId, status)
                result.fold(
                    onSuccess = {
                        Toast.makeText(context, "Application ${status}d successfully", Toast.LENGTH_SHORT).show()
                        loadCastingApplications()
                    },
                    onFailure = { exception ->
                        Toast.makeText(context, "Failed to update application: ${exception.message}", Toast.LENGTH_SHORT).show()
                    }
                )
            } catch (e: Exception) {
                Toast.makeText(context, "Error updating application: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}


