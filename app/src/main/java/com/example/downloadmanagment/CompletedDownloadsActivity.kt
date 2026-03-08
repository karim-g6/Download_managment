package com.example.downloadmanagment

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.io.File

class CompletedDownloadsActivity : AppCompatActivity(),
    CompletedDownloadsAdapter.CompletedDownloadActionListener {

    private lateinit var rvCompleted: RecyclerView
    private lateinit var completedAdapter: CompletedDownloadsAdapter
    private val completedItems = mutableListOf<CompletedDownloadItem>()
    private lateinit var txtEmpty: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_completed_downloads)

        txtEmpty = findViewById(R.id.txtEmptyCompleted)
        rvCompleted = findViewById(R.id.rvCompletedDownloads)
        rvCompleted.layoutManager = LinearLayoutManager(this)

        // Sample completed downloads
        if (completedItems.isEmpty()) {
            completedItems.add(
                CompletedDownloadItem(
                    "File1.zip",
                    "/storage/emulated/0/Download/File1.zip",
                    System.currentTimeMillis() - 3600000
                )
            )
            completedItems.add(
                CompletedDownloadItem(
                    "Video.mp4",
                    "/storage/emulated/0/Download/Video.mp4",
                    System.currentTimeMillis() - 7200000
                )
            )
            completedItems.add(
                CompletedDownloadItem(
                    "Document.pdf",
                    "/storage/emulated/0/Download/Document.pdf",
                    System.currentTimeMillis() - 10800000
                )
            )
        }

        completedAdapter = CompletedDownloadsAdapter(this, completedItems, this)
        rvCompleted.adapter = completedAdapter
        checkEmptyState()
    }

    // Delete Completed Download
    override fun onDeleteClicked(position: Int) {
        if (position !in completedItems.indices) return
        val item = completedItems[position]
        val file = File(item.filePath)
        val deleted = if (file.exists()) file.delete() else true

        if (deleted) {
            completedItems.removeAt(position)
            completedAdapter.notifyItemRemoved(position)
            Toast.makeText(this, "Deleted ${item.fileName}", Toast.LENGTH_SHORT).show()
            checkEmptyState()
        } else {
            Toast.makeText(this, "Failed to delete ${item.fileName}", Toast.LENGTH_SHORT).show()
        }
    }

    // Open file on click
    override fun onOpenClicked(filePath: String) {
        val file = File(filePath)
        if (file.exists()) {
            val intent = Intent(Intent.ACTION_VIEW)
            // Note: On Android 7.0+, you should use FileProvider to avoid FileUriExposedException
            intent.setDataAndType(Uri.fromFile(file), "*/*")
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            try {
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "No app found to open this file", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "File not found", Toast.LENGTH_SHORT).show()
        }
    }

    private fun checkEmptyState() {
        if (completedItems.isEmpty()) {
            txtEmpty.visibility = View.VISIBLE
            txtEmpty.text = "No completed downloads"
        } else {
            txtEmpty.visibility = View.GONE
        }
    }
}