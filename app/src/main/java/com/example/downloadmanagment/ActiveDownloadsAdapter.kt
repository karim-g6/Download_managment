package com.example.downloadmanagment

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import kotlin.text.substringAfterLast

class ActiveDownloadsAdapter(
    private val items: MutableList<DownloadItem>,
    private val listener: ActiveDownloadsListener
) : RecyclerView.Adapter<ActiveDownloadsAdapter.ViewHolder>() {

    interface ActiveDownloadsListener {
        fun onPauseResumeClicked(position: Int)
        fun onCancelClicked(position: Int)
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvFileName: TextView = view.findViewById(R.id.tvFileName)
        val tvProgressPercentage: TextView = view.findViewById(R.id.tvProgressPercentage)
        val pbDownload: ProgressBar = view.findViewById(R.id.pbDownload)
        val btnPauseResume: Button = view.findViewById(R.id.btnPauseResume)
        val btnCancel: Button = view.findViewById(R.id.btnCancel)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_active_download, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val context = holder.itemView.context

        // Set file name
        holder.tvFileName.text = item.fileName

        // Set progress
        holder.pbDownload.progress = item.progress
        holder.tvProgressPercentage.text = context.getString(R.string.progress_percentage, item.progress)

        // Set button text
        holder.btnPauseResume.text = if (item.isPaused) context.getString(R.string.resume) else context.getString(R.string.pause)

        // Click listeners
        holder.btnPauseResume.setOnClickListener {
            val currentPos = holder.adapterPosition
            if (currentPos != RecyclerView.NO_POSITION) {
                listener.onPauseResumeClicked(currentPos)
            }
        }

        holder.btnCancel.setOnClickListener {
            val currentPos = holder.adapterPosition
            if (currentPos != RecyclerView.NO_POSITION) {
                listener.onCancelClicked(currentPos)
            }
        }

        // In ActiveDownloadsActivity.kt (inside onCreate)

        // Optional: Visual feedback for paused downloads
        val alpha = if (item.isPaused) 0.5f else 1.0f
        holder.pbDownload.alpha = alpha
        holder.tvFileName.alpha = alpha
        holder.tvProgressPercentage.alpha = alpha
    }

    override fun getItemCount(): Int = items.size

    /** Update entire list */
    fun updateDownloads(newItems: List<DownloadItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    /** Optional: update a single item */
    fun updateItem(position: Int) {
        if (position in items.indices) {
            notifyItemChanged(position)
        }
    }
}
