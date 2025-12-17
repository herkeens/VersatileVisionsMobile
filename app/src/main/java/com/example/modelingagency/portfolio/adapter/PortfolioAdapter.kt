package com.example.modelingagency.portfolio.adapter

import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.example.modelingagency.R
import com.example.modelingagency.data.model.PortfolioItem

class PortfolioAdapter(
    private val onItemClick: (PortfolioItem) -> Unit,
    private val onEditClick: (PortfolioItem) -> Unit,
    private val onDeleteClick: (String) -> Unit
) : ListAdapter<PortfolioItem, PortfolioAdapter.PortfolioViewHolder>(PortfolioDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PortfolioViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_portfolio, parent, false)
        return PortfolioViewHolder(view)
    }

    override fun onBindViewHolder(holder: PortfolioViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PortfolioViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        
        private val portfolioImageView: ImageView = itemView.findViewById(R.id.portfolioImageView)
        private val imageLoadingProgress: ProgressBar = itemView.findViewById(R.id.imageLoadingProgress)
        private val titleText: TextView = itemView.findViewById(R.id.titleText)
        private val categoryText: TextView = itemView.findViewById(R.id.categoryText)
        private val editButton: View = itemView.findViewById(R.id.editButton)
        private val deleteButton: View = itemView.findViewById(R.id.deleteButton)
        
        fun bind(portfolioItem: PortfolioItem) {
            // Show loading indicator
            imageLoadingProgress.visibility = View.VISIBLE
            
            // Load image
            Glide.with(itemView.context)
                .load(portfolioItem.imageUrl)
                .placeholder(R.drawable.ic_portfolio_placeholder)
                .error(R.drawable.ic_portfolio_placeholder)
                .listener(object : RequestListener<Drawable> {
                    override fun onLoadFailed(
                        e: GlideException?,
                        model: Any?,
                        target: Target<Drawable>,
                        isFirstResource: Boolean
                    ): Boolean {
                        imageLoadingProgress.visibility = View.GONE
                        return false
                    }

                    override fun onResourceReady(
                        resource: Drawable,
                        model: Any,
                        target: Target<Drawable>?,
                        dataSource: DataSource,
                        isFirstResource: Boolean
                    ): Boolean {
                        imageLoadingProgress.visibility = View.GONE
                        return false
                    }
                })
                .into(portfolioImageView)

            // Set text
            titleText.text = portfolioItem.description
            categoryText.text = portfolioItem.category

            // Set click listeners
            itemView.setOnClickListener {
                onItemClick(portfolioItem)
            }

            editButton.setOnClickListener {
                onEditClick(portfolioItem)
            }

            deleteButton.setOnClickListener {
                onDeleteClick(portfolioItem.id)
            }
        }
    }

    class PortfolioDiffCallback : DiffUtil.ItemCallback<PortfolioItem>() {
        override fun areItemsTheSame(oldItem: PortfolioItem, newItem: PortfolioItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: PortfolioItem, newItem: PortfolioItem): Boolean {
            return oldItem == newItem
        }
    }
}
