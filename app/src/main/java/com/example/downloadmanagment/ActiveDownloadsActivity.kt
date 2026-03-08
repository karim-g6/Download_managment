package com.example.downloadmanagment

import android.app.AlertDialog
import android.app.DownloadManager
import android.content.*
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.webkit.URLUtil
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ActiveDownloadsActivity : AppCompatActivity(), ActiveDownloadsAdapter.ActiveDownloadsListener {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ActiveDownloadsAdapter
    private val downloadItems = mutableListOf<DownloadItem>()

    private lateinit var downloadManager: DownloadManager
    private lateinit var txtEmpty: TextView

    private val handler = Handler(Looper.getMainLooper())

    /** Runnable: Real Progress Updater */
    private val updateProgressRunnable = object : Runnable {
        override fun run() {
            updateDownloadProgress()
            handler.postDelayed(this, 1000) // update every second
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_active_downloads)

        downloadManager = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
        recyclerView = findViewById(R.id.rvActiveDownloads)
        recyclerView.layoutManager = LinearLayoutManager(this)
        txtEmpty = findViewById(R.id.txtEmpty)

        adapter = ActiveDownloadsAdapter(downloadItems, this)
        recyclerView.adapter = adapter

        checkEmptyState()

        // Handle URL from Intent
        val urlFromIntent = intent.getStringExtra("DOWNLOAD_URL")
        if (urlFromIntent != null) {
            val fileName = URLUtil.guessFileName(urlFromIntent, null, null)
            startDownload(urlFromIntent, fileName)
        }
    }

    override fun onResume() {
        super.onResume()
        handler.post(updateProgressRunnable)
        val filter = IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE)
        
        // Use ContextCompat to register receiver with appropriate flags for different Android versions
        ContextCompat.registerReceiver(
            this,
            downloadCompleteReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(updateProgressRunnable)
        unregisterReceiver(downloadCompleteReceiver)
    }

    /**  Download Starter */
    private fun startDownload(url: String, fileName: String) {
        try {
            val request = DownloadManager.Request(url.toUri())
                .setTitle(fileName)
                .setDescription("Downloading...")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(android.os.Environment.DIRECTORY_DOWNLOADS, fileName)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)

            val downloadId = downloadManager.enqueue(request)

            val item = DownloadItem(fileName, 0, false, downloadId)
            downloadItems.add(item)
            adapter.notifyItemInserted(downloadItems.size - 1)
            checkEmptyState()
        } catch (e: Exception) {
            Toast.makeText(this, "Failed to start download: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    /** Real Progress Updater */
    private fun updateDownloadProgress() {
        downloadItems.forEachIndexed { index, item ->
            if (!item.isPaused && item.downloadId != -1L) {
                val query = DownloadManager.Query().setFilterById(item.downloadId)
                val cursor = downloadManager.query(query)
                if (cursor != null && cursor.moveToFirst()) {
                    val bytesDownloadedIndex = cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                    val bytesTotalIndex = cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                    
                    if (bytesDownloadedIndex != -1 && bytesTotalIndex != -1) {
                        val bytesDownloaded = cursor.getLong(bytesDownloadedIndex)
                        val bytesTotal = cursor.getLong(bytesTotalIndex)
                        if (bytesTotal > 0) {
                            val progress = ((bytesDownloaded * 100) / bytesTotal).toInt()
                            if (item.progress != progress) {
                                item.progress = progress
                                runOnUiThread { adapter.notifyItemChanged(index) }
                            }
                        }
                    }
                    cursor.close()
                }
            }
        }
    }

    /** Download Completion Handler */
    private val downloadCompleteReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val id = intent?.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L) ?: return
            val completedItem = downloadItems.find { it.downloadId == id } ?: return

            // Remove from active downloads
            val position = downloadItems.indexOf(completedItem)
            if (position != -1) {
                downloadItems.removeAt(position)
                adapter.notifyItemRemoved(position)
                checkEmptyState()
            }

            Toast.makeText(
                this@ActiveDownloadsActivity,
                "${completedItem.fileName} downloaded successfully!",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    /** Pause/Resume Clicked */
    override fun onPauseResumeClicked(position: Int) {
        // Note: System DownloadManager doesn't natively support easy pause/resume via simple API calls 
        // for standard HTTP downloads without custom logic. 
        // For this demo, we'll just show a message.
        Toast.makeText(this, "Pause/Resume is managed by System Download Manager", Toast.LENGTH_SHORT).show()
    }

    /** Cancel Clicked */
    override fun onCancelClicked(position: Int) {
        if (position !in downloadItems.indices) return
        val item = downloadItems[position]
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.btn_cancel))
            .setMessage("Are you sure you want to cancel ${item.fileName}?")
            .setPositiveButton("Yes") { _, _ ->
                if (item.downloadId != -1L) downloadManager.remove(item.downloadId)
                val currentPos = downloadItems.indexOf(item)
                if (currentPos != -1) {
                    downloadItems.removeAt(currentPos)
                    adapter.notifyItemRemoved(currentPos)
                    checkEmptyState()
                    Toast.makeText(this, "Cancelled ${item.fileName}", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("No", null)
            .show()
    }

    /** Show/hide empty state */
    private fun checkEmptyState() {
        if (downloadItems.isEmpty()) {
            txtEmpty.visibility = View.VISIBLE
            txtEmpty.text = getString(R.string.no_active_downloads)
        } else {
            txtEmpty.visibility = View.GONE
        }
    }
}