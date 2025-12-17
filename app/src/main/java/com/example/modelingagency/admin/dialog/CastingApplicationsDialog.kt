package com.example.modelingagency.admin.dialog

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.modelingagency.R
import com.example.modelingagency.data.repository.CastingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CastingApplicationsDialog : DialogFragment() {

    private val castingRepository = CastingRepository()
    private lateinit var titleText: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var emptyText: TextView
    private lateinit var adapter: DialogApplicationsAdapter
    private val items = mutableListOf<Item>()

    data class Item(
        val userId: String,
        val userName: String,
        val appliedAt: java.util.Date,
        val status: String,
        val notes: String?
    )

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.window?.setBackgroundDrawableResource(android.R.drawable.dialog_holo_light_frame)
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.95).toInt(),
            (resources.displayMetrics.heightPixels * 0.85).toInt()
        )
        return dialog
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.dialog_casting_applications, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        titleText = view.findViewById(R.id.dialogTitle)
        recyclerView = view.findViewById(R.id.applicationsRecycler)
        progressBar = view.findViewById(R.id.loadingBar)
        emptyText = view.findViewById(R.id.emptyText)
        adapter = DialogApplicationsAdapter(items,
            onApprove = { userId -> updateStatus(userId, "accepted") },
            onReject = { userId -> updateStatus(userId, "rejected") }
        )
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
        loadData()
    }

    private fun loadData() {
        val castingId = requireArguments().getString(ARG_CASTING_ID)!!
        val castingTitle = requireArguments().getString(ARG_CASTING_TITLE) ?: ""
        titleText.text = getString(R.string.applications_for_format, castingTitle)
        progressBar.visibility = View.VISIBLE
        recyclerView.visibility = View.GONE
        emptyText.visibility = View.GONE
        items.clear()
        CoroutineScope(Dispatchers.Main).launch {
            val result = castingRepository.getCastingApplications(castingId)
            progressBar.visibility = View.GONE
            result.fold(onSuccess = { list ->
                if (list.isEmpty()) {
                    emptyText.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                } else {
                    emptyText.visibility = View.GONE
                    recyclerView.visibility = View.VISIBLE
                    list.forEach {
                        items.add(Item(it.userId, it.userName, it.appliedAt, it.status, it.notes))
                    }
                    adapter.notifyDataSetChanged()
                }
            }, onFailure = { e ->
                emptyText.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
                emptyText.text = "Failed to load: ${e.message}"
                Toast.makeText(context, "Failed to load applications: ${e.message}", Toast.LENGTH_SHORT).show()
            })
        }
    }

    private fun updateStatus(userId: String, status: String) {
        val castingId = requireArguments().getString(ARG_CASTING_ID)!!
        CoroutineScope(Dispatchers.Main).launch {
            val result = castingRepository.updateApplicationStatus(castingId, userId, status)
            result.fold(onSuccess = {
                Toast.makeText(context, "Application ${status} successfully", Toast.LENGTH_SHORT).show()
                loadData()
            }, onFailure = {
                Toast.makeText(context, "Failed to update: ${it.message}", Toast.LENGTH_SHORT).show()
            })
        }
    }

    companion object {
        private const val ARG_CASTING_ID = "casting_id"
        private const val ARG_CASTING_TITLE = "casting_title"

        fun newInstance(castingId: String, castingTitle: String): CastingApplicationsDialog {
            val d = CastingApplicationsDialog()
            val b = Bundle()
            b.putString(ARG_CASTING_ID, castingId)
            b.putString(ARG_CASTING_TITLE, castingTitle)
            d.arguments = b
            return d
        }
    }
}

class DialogApplicationsAdapter(
    private val items: List<CastingApplicationsDialog.Item>,
    private val onApprove: (String) -> Unit,
    private val onReject: (String) -> Unit
) : RecyclerView.Adapter<DialogApplicationsAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val name: TextView = v.findViewById(R.id.userNameText)
        val date: TextView = v.findViewById(R.id.appliedDateText)
        val status: TextView = v.findViewById(R.id.statusBadge)
        val approve: View = v.findViewById(R.id.approveButton)
        val reject: View = v.findViewById(R.id.rejectButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_application_admin, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.name.text = item.userName
        holder.date.text = "Applied: ${java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()).format(item.appliedAt)}"
        
        // Set status badge text and color
        val statusLower = item.status.lowercase()
        holder.status.text = when (statusLower) {
            "accepted" -> "ACCEPTED"
            "rejected" -> "REJECTED"
            "pending" -> "PENDING"
            else -> item.status.uppercase()
        }
        
        // Set status badge background color
        when (statusLower) {
            "accepted" -> holder.status.setBackgroundResource(R.drawable.status_active_background)
            "rejected" -> holder.status.setBackgroundResource(R.drawable.status_inactive_background)
            "pending" -> holder.status.setBackgroundResource(R.drawable.status_active_background)
            else -> holder.status.setBackgroundResource(R.drawable.status_active_background)
        }
        
        // Show/hide action buttons based on status
        val isPending = item.status.lowercase() == "pending"
        holder.approve.visibility = if (isPending) View.VISIBLE else View.GONE
        holder.reject.visibility = if (isPending) View.VISIBLE else View.GONE
        
        holder.approve.setOnClickListener { onApprove(item.userId) }
        holder.reject.setOnClickListener { onReject(item.userId) }
    }

    override fun getItemCount(): Int = items.size
}


