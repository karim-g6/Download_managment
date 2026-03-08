package com.example.downloadmanagment

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class CompletedDownloadsAdapter(
    private val context: Context,
    private val items: MutableList<CompletedDownloadItem>,
    private val listener: CompletedDownloadActionListener
) : RecyclerView.Adapter<CompletedDownloadsAdapter.ViewHolder>() {

    interface CompletedDownloadActionListener {
        fun onDeleteClicked(position: Int)
        fun onOpenClicked(filePath: String)
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvFileName: TextView = view.findViewById(R.id.tvFileName)
        val tvCompletedTime: TextView = view.findViewById(R.id.tvCompletedTime)
        val btnOpenFile: Button = view.findViewById(R.id.btnOpenFile)
        val btnDeleteFile: Button = view.findViewById(R.id.btnDeleteFile)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_completed_download, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvFileName.text = item.fileName
        
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val dateString = sdf.format(Date(item.timestamp))
        holder.tvCompletedTime.text = context.getString(R.string.completed_time, dateString)

        holder.btnOpenFile.setOnClickListener {
            listener.onOpenClicked(item.filePath)
        }

        holder.btnDeleteFile.setOnClickListener {
            val currentPos = holder.adapterPosition
            if (currentPos != RecyclerView.NO_POSITION) {
                listener.onDeleteClicked(currentPos)
            }
        }
    }

    override fun getItemCount(): Int = items.size
}