package com.example.modelingagency.messages.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import com.example.modelingagency.BuildConfig
import com.example.modelingagency.R
import com.example.modelingagency.data.model.Message
import com.example.modelingagency.data.model.MessageType
import com.example.modelingagency.api.ApiClient
import java.text.SimpleDateFormat
import java.util.*

class MessagesAdapter(
    private val messages: MutableList<Message>,
    private val onMessageClick: (Message) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val currentUserId: String? = ApiClient.getUserId()
    private val dateFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
    
    companion object {
        private const val TAG = "MessagesAdapter"
        private const val VIEW_TYPE_SENT = 1
        private const val VIEW_TYPE_RECEIVED = 2
    }
    
    init {
        Log.d(TAG, "MessagesAdapter created")
        Log.d(TAG, "Current user ID: $currentUserId")
        Log.d(TAG, "User ID type: ${currentUserId?.javaClass?.simpleName}")
    }

    override fun getItemViewType(position: Int): Int {
        val message = messages[position]
        val isSent = message.senderId == currentUserId
        Log.d(TAG, "getItemViewType for position $position")
        Log.d(TAG, "Message sender: ${message.senderId}")
        Log.d(TAG, "Current user: $currentUserId")
        Log.d(TAG, "Is sent: $isSent")
        Log.d(TAG, "View type: ${if (isSent) "SENT" else "RECEIVED"}")
        return if (isSent) {
            VIEW_TYPE_SENT
        } else {
            VIEW_TYPE_RECEIVED
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_SENT -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_message_sent, parent, false)
                SentMessageViewHolder(view)
            }
            VIEW_TYPE_RECEIVED -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_message_received, parent, false)
                ReceivedMessageViewHolder(view)
            }
            else -> throw IllegalArgumentException("Invalid view type")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = messages[position]
        Log.d(TAG, "binding message at position $position")
        Log.d(TAG, "Message content: ${message.content}")
        Log.d(TAG, "Message sender: ${message.senderId}")
        Log.d(TAG, "Current user: $currentUserId")
        Log.d(TAG, "View type: ${getItemViewType(position)}")
        
        when (holder) {
            is SentMessageViewHolder -> holder.bind(message, onMessageClick)
            is ReceivedMessageViewHolder -> holder.bind(message, onMessageClick)
        }
    }

    override fun getItemCount(): Int {
        Log.d(TAG, "getItemCount() = ${messages.size}")
        return messages.size
    }

    class SentMessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val messageText: TextView = itemView.findViewById(R.id.messageText)
        private val messageImage: ImageView = itemView.findViewById(R.id.messageImage)
        private val timestampText: TextView = itemView.findViewById(R.id.timestampText)

        fun bind(message: Message, onMessageClick: (Message) -> Unit) {
            timestampText.text = formatTimestamp(message.createdAt.time)
            
            // Handle different message types
            when (message.messageType) {
                MessageType.TEXT -> {
                    messageText.visibility = View.VISIBLE
                    messageImage.visibility = View.GONE
                    messageText.text = message.content
                }
                MessageType.IMAGE -> {
                    messageText.visibility = View.GONE
                    messageImage.visibility = View.VISIBLE
                    
                    // Load image with Glide
                    message.imageUrl?.let { imageUrl ->
                        val fullImageUrl = if (imageUrl.startsWith("http")) {
                            imageUrl
                        } else {
                            // Build full URL from base URL
                            val baseUrl = BuildConfig.API_BASE_URL.replace("/api/", "")
                            if (imageUrl.startsWith("/")) {
                                "$baseUrl$imageUrl"
                            } else {
                                "$baseUrl/$imageUrl"
                            }
                        }
                        
                        Log.d(TAG, "=== Loading Sent Image ===")
                        Log.d(TAG, "Original imageUrl: $imageUrl")
                        Log.d(TAG, "Full imageUrl: $fullImageUrl")
                        Log.d(TAG, "Message type: ${message.messageType}")
                        Log.d(TAG, "Message content: ${message.content}")
                        
                        Glide.with(itemView.context)
                            .load(fullImageUrl)
                            .apply(RequestOptions.bitmapTransform(RoundedCorners(16)))
                            .placeholder(R.drawable.ic_add_photo_24)
                            .error(R.drawable.ic_add_photo_24)
                            .into(messageImage)
                    } ?: run {
                        Log.e(TAG, "No imageUrl found in message: $message")
                    }
                }
                else -> {
                    messageText.visibility = View.VISIBLE
                    messageImage.visibility = View.GONE
                    messageText.text = message.content
                }
            }
            
            itemView.setOnClickListener {
                onMessageClick(message)
            }
        }

        private fun formatTimestamp(timestamp: Long): String {
            val date = Date(timestamp)
            val format = SimpleDateFormat("h:mm a", Locale.getDefault())
            return format.format(date)
        }
    }

    class ReceivedMessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val messageText: TextView = itemView.findViewById(R.id.messageText)
        private val messageImage: ImageView = itemView.findViewById(R.id.messageImage)
        private val timestampText: TextView = itemView.findViewById(R.id.timestampText)

        fun bind(message: Message, onMessageClick: (Message) -> Unit) {
            timestampText.text = formatTimestamp(message.createdAt.time)
            
            // Handle different message types
            when (message.messageType) {
                MessageType.TEXT -> {
                    messageText.visibility = View.VISIBLE
                    messageImage.visibility = View.GONE
                    messageText.text = message.content
                }
                MessageType.IMAGE -> {
                    messageText.visibility = View.GONE
                    messageImage.visibility = View.VISIBLE
                    
                    // Load image with Glide
                    message.imageUrl?.let { imageUrl ->
                        val fullImageUrl = if (imageUrl.startsWith("http")) {
                            imageUrl
                        } else {
                            // Build full URL from base URL
                            val baseUrl = BuildConfig.API_BASE_URL.replace("/api/", "")
                            if (imageUrl.startsWith("/")) {
                                "$baseUrl$imageUrl"
                            } else {
                                "$baseUrl/$imageUrl"
                            }
                        }
                        
                        Log.d(TAG, "=== Loading Received Image ===")
                        Log.d(TAG, "Original imageUrl: $imageUrl")
                        Log.d(TAG, "Full imageUrl: $fullImageUrl")
                        Log.d(TAG, "Message type: ${message.messageType}")
                        Log.d(TAG, "Message content: ${message.content}")
                        
                        Glide.with(itemView.context)
                            .load(fullImageUrl)
                            .apply(RequestOptions.bitmapTransform(RoundedCorners(16)))
                            .placeholder(R.drawable.ic_add_photo_24)
                            .error(R.drawable.ic_add_photo_24)
                            .into(messageImage)
                    } ?: run {
                        Log.e(TAG, "No imageUrl found in received message: $message")
                    }
                }
                else -> {
                    messageText.visibility = View.VISIBLE
                    messageImage.visibility = View.GONE
                    messageText.text = message.content
                }
            }
            
            itemView.setOnClickListener {
                onMessageClick(message)
            }
        }

        private fun formatTimestamp(timestamp: Long): String {
            val date = Date(timestamp)
            val format = SimpleDateFormat("h:mm a", Locale.getDefault())
            return format.format(date)
        }
    }
}