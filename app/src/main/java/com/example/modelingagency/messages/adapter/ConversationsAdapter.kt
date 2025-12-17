package com.example.modelingagency.messages.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.modelingagency.R
import com.example.modelingagency.data.model.Conversation
import com.example.modelingagency.data.repository.UserRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ConversationsAdapter(
    private val onItemClick: (Conversation) -> Unit
) : ListAdapter<Conversation, ConversationsAdapter.ConversationViewHolder>(ConversationDiffCallback()) {
    
    private val userRepository = UserRepository()
    private val userNamesCache = mutableMapOf<String, String>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConversationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_conversation, parent, false)
        return ConversationViewHolder(view)
    }

    override fun onBindViewHolder(holder: ConversationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ConversationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        
        private val profileImageView: ImageView = itemView.findViewById(R.id.profileImageView)
        private val nameText: TextView = itemView.findViewById(R.id.nameText)
        private val lastMessageText: TextView = itemView.findViewById(R.id.lastMessageText)
        private val timeText: TextView = itemView.findViewById(R.id.timeText)
        private val unreadBadge: TextView = itemView.findViewById(R.id.unreadBadge)

        fun bind(conversation: Conversation) {
            // Load profile image
            Glide.with(itemView.context)
                .load(R.drawable.ic_profile_placeholder)
                .into(profileImageView)

            // Load user name from cache or fetch from Firestore
            loadUserName(conversation.id)
            
            lastMessageText.text = conversation.lastMessage?.content ?: "No messages yet"
            timeText.text = formatTimestamp(conversation.updatedAt.time)
            
            // Show unread badge if there are unread messages
            if (conversation.unreadCount > 0) {
                unreadBadge.text = conversation.unreadCount.toString()
                unreadBadge.visibility = View.VISIBLE
            } else {
                unreadBadge.visibility = View.GONE
            }

            // Set click listener
            itemView.setOnClickListener {
                onItemClick(conversation)
            }
        }
        
        private fun loadUserName(userId: String) {
            // Check cache first
            if (userNamesCache.containsKey(userId)) {
                nameText.text = userNamesCache[userId]
                return
            }
            
            // Set fallback name first
            nameText.text = when {
                userId.contains("admin") || userId == "68f28bcd6cbbd90e9c34dd6b" || userId == "68f21d4473f334d80d17e215" -> "Admin"
                userId.contains("mahatab") -> "mahatab ali"
                else -> "User"
            }
            
            // Fetch real user name from Firestore
            CoroutineScope(Dispatchers.Main).launch {
                try {
                    val result = userRepository.getUserById(userId)
                    result.fold(
                        onSuccess = { user ->
                            val displayName = when {
                                user.role == com.example.modelingagency.data.model.UserRole.ADMIN -> "Admin"
                                user.displayName.isNotEmpty() -> user.displayName
                                else -> "User"
                            }
                            userNamesCache[userId] = displayName
                            nameText.text = displayName
                        },
                        onFailure = { exception ->
                            // Keep fallback name if fetch fails
                            println("Failed to load user name for $userId: ${exception.message}")
                        }
                    )
                } catch (e: Exception) {
                    println("Error loading user name for $userId: ${e.message}")
                }
            }
        }
        
        private fun formatTimestamp(timestamp: Long): String {
            val now = System.currentTimeMillis()
            val diff = now - timestamp
            
            return when {
                diff < 60000 -> "Just now" // Less than 1 minute
                diff < 3600000 -> "${diff / 60000}m ago" // Less than 1 hour
                diff < 86400000 -> "${diff / 3600000}h ago" // Less than 1 day
                else -> "${diff / 86400000}d ago" // More than 1 day
            }
        }
    }

    class ConversationDiffCallback : DiffUtil.ItemCallback<Conversation>() {
        override fun areItemsTheSame(oldItem: Conversation, newItem: Conversation): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Conversation, newItem: Conversation): Boolean {
            return oldItem == newItem
        }
    }
}
