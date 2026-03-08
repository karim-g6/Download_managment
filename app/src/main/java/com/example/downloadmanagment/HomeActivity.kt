package com.example.downloadmanagment

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.webkit.URLUtil
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class HomeActivity : AppCompatActivity() {

    private val STORAGE_PERMISSION_CODE = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val btnAddDownload = findViewById<Button>(R.id.btnAddDownload)
        val btnActive = findViewById<Button>(R.id.btnActiveDownloads)
        val btnCompleted = findViewById<Button>(R.id.btnCompletedDownloads)
        val btnSettings = findViewById<Button>(R.id.btnSettings)
        val btnLogs = findViewById<Button>(R.id.btnLogs)
        val btnFiles = findViewById<Button>(R.id.btnFiles)

        // Check storage permission on app start
        checkStoragePermission()

        btnActive.setOnClickListener {
            startActivity(Intent(this, ActiveDownloadsActivity::class.java))
        }

        btnCompleted.setOnClickListener {
            startActivity(Intent(this, CompletedDownloadsActivity::class.java))
        }

        btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        btnLogs.setOnClickListener {
            startActivity(Intent(this, LogsActivity::class.java))
        }

        btnFiles.setOnClickListener {
            startActivity(Intent(this, FileViewerActivity::class.java))
        }

        btnAddDownload.setOnClickListener {
            showAddDownloadDialog()
        }
    }

    private fun showAddDownloadDialog() {
        val input = EditText(this)
        input.hint = "Enter download URL (http://...)"
        input.setSingleLine(true)

        AlertDialog.Builder(this)
            .setTitle("New Download")
            .setMessage("Paste the link you want to download:")
            .setView(input)
            .setPositiveButton("Download") { _, _ ->
                val url = input.text.toString().trim()
                if (url.isNotEmpty() && (URLUtil.isHttpUrl(url) || URLUtil.isHttpsUrl(url))) {
                    val intent = Intent(this, ActiveDownloadsActivity::class.java)
                    intent.putExtra("DOWNLOAD_URL", url)
                    startActivity(intent)
                } else {
                    Toast.makeText(this, "Please enter a valid URL", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /** Storage Permission Request */
    private fun checkStoragePermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                true
            } else {
                requestPermissions(
                    arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                    STORAGE_PERMISSION_CODE
                )
                false
            }
        } else true
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Storage Permission Granted", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Storage Permission Denied", Toast.LENGTH_SHORT).show()
            }
        }
    }
}