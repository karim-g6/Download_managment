package com.example.downloadmanagment

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LogsAdapter(private var logEntries: List<LogEntry>) :
    RecyclerView.Adapter<LogsAdapter.LogViewHolder>() {

    class LogViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTimestamp: TextView = itemView.findViewById(R.id.tvLogTimestamp)
        val tvLevel: TextView = itemView.findViewById(R.id.tvLogLevel)
        val tvTag: TextView = itemView.findViewById(R.id.tvLogTag)
        val tvMessage: TextView = itemView.findViewById(R.id.tvLogMessage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_log, parent, false)
        return LogViewHolder(view)
    }

    override fun onBindViewHolder(holder: LogViewHolder, position: Int) {
        val entry = logEntries[position]
        val sdf = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())
        holder.tvTimestamp.text = sdf.format(Date(entry.timestamp))
        holder.tvLevel.text = entry.level.name
        holder.tvTag.text = entry.tag
        holder.tvMessage.text = entry.message

        when (entry.level) {
            LogLevel.INFO -> {
                holder.tvLevel.setBackgroundColor(Color.BLUE)
            }
            LogLevel.WARNING -> {
                holder.tvLevel.setBackgroundColor(Color.parseColor("#FFA500"))
            }
            LogLevel.ERROR -> {
                holder.tvLevel.setBackgroundColor(Color.RED)
            }
        }
    }

    override fun getItemCount(): Int = logEntries.size

    fun updateLogs(newLogs: List<LogEntry>) {
        logEntries = newLogs
        notifyDataSetChanged()
    }
}
