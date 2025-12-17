package com.example.modelingagency.admin.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.modelingagency.R
import com.example.modelingagency.data.model.Conversation
import com.example.modelingagency.messages.ChatActivity
import com.example.modelingagency.messages.MessagesViewModel
import com.example.modelingagency.messages.adapter.ConversationsAdapter

class AdminMessagesFragment : Fragment() {

    private lateinit var conversationsRecyclerView: RecyclerView
    private lateinit var emptyStateLayout: LinearLayout
    
    private lateinit var viewModel: MessagesViewModel
    private lateinit var adapter: ConversationsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_admin_messages, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initializeViews(view)
        setupRecyclerView()
        setupViewModel()
    }

    private fun initializeViews(view: View) {
        conversationsRecyclerView = view.findViewById(R.id.conversationsRecyclerView)
        emptyStateLayout = view.findViewById(R.id.emptyStateLayout)
    }

    private fun setupRecyclerView() {
        adapter = ConversationsAdapter { conversation ->
            // Handle conversation click - navigate to chat
            val intent = Intent(requireContext(), ChatActivity::class.java)
            // The conversation.id is the other user's ID
            intent.putExtra("other_user_id", conversation.id)
            intent.putExtra("other_user_name", conversation.otherUserName)
            
            startActivity(intent)
        }
        
        conversationsRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@AdminMessagesFragment.adapter
        }
    }

    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[MessagesViewModel::class.java]
        
        viewModel.conversations.observe(viewLifecycleOwner) { conversations ->
            adapter.submitList(conversations)
            emptyStateLayout.visibility = if (conversations.isEmpty()) View.VISIBLE else View.GONE
        }
        
        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            if (error.isNotEmpty()) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
            }
        }
        
        // Load conversations from Firebase
        viewModel.loadConversations()
    }

    override fun onResume() {
        super.onResume()
        // Refresh conversations when fragment becomes visible
        viewModel.loadConversations()
    }
}
