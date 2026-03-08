package com.example.downloadmanagment

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.MimeTypeMap
import android.widget.Button
import android.widget.ImageView
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import java.io.File

class FileViewerActivity : AppCompatActivity() {

    private lateinit var tvFileName: TextView
    private lateinit var tvFilePath: TextView
    private lateinit var ivPreview: ImageView
    private lateinit var svTextPreview: ScrollView
    private lateinit var tvTextContent: TextView
    private lateinit var tvNoPreview: TextView
    private lateinit var btnOpenExternally: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_file_viewer)

        // Initialize views
        tvFileName = findViewById(R.id.tvFileName)
        tvFilePath = findViewById(R.id.tvFilePath)
        ivPreview = findViewById(R.id.ivPreview)
        svTextPreview = findViewById(R.id.svTextPreview)
        tvTextContent = findViewById(R.id.tvTextContent)
        tvNoPreview = findViewById(R.id.tvNoPreview)
        btnOpenExternally = findViewById(R.id.btnOpenExternally)

        // Get file path and name from intent
        val filePath = intent.getStringExtra("FILE_PATH")
        val fileName = intent.getStringExtra("FILE_NAME")

        if (filePath.isNullOrEmpty()) {
            Toast.makeText(this, "Error: File path not provided", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Default to Download directory if path not absolute
        val file = File(filePath).takeIf { it.exists() }
            ?: File("/storage/emulated/0/Download/${fileName ?: "unknown_file"}")

        tvFileName.text = file.name
        tvFilePath.text = file.absolutePath

        if (file.exists()) {
            displayPreview(file)
        } else {
            showNoPreview("File not found at ${file.absolutePath}")
        }

        // Open file in external app
        btnOpenExternally.setOnClickListener {
            if (file.exists()) openFileExternally(file)
            else Toast.makeText(this, "Cannot open: file does not exist", Toast.LENGTH_SHORT).show()
        }
    }

    /** Display image or text preview if supported */
    private fun displayPreview(file: File) {
        hideAllPreviews()

        val extension = MimeTypeMap.getFileExtensionFromUrl(Uri.fromFile(file).toString())
        val mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension.lowercase())

        when {
            mimeType?.startsWith("image/") == true -> {
                ivPreview.visibility = View.VISIBLE
                val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                ivPreview.setImageBitmap(bitmap)
            }
            mimeType?.startsWith("text/") == true || extension.equals("txt", true) -> {
                svTextPreview.visibility = View.VISIBLE
                try {
                    tvTextContent.text = file.readText()
                } catch (e: Exception) {
                    tvTextContent.text = "Error reading file"
                }
            }
            else -> {
                showNoPreview("No preview available")
            }
        }
    }

    /** Hide all preview elements */
    private fun hideAllPreviews() {
        ivPreview.visibility = View.GONE
        svTextPreview.visibility = View.GONE
        tvNoPreview.visibility = View.GONE
    }

    /** Display a message when preview is not available */
    private fun showNoPreview(message: String) {
        hideAllPreviews()
        tvNoPreview.visibility = View.VISIBLE
        tvNoPreview.text = message
    }

    /** Open file using external apps with FileProvider */
    private fun openFileExternally(file: File) {
        try {
            val uri: Uri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", file)
            val extension = MimeTypeMap.getFileExtensionFromUrl(uri.toString())
            val mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension.lowercase()) ?: "*/*"

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "No app found to open this file", Toast.LENGTH_SHORT).show()
        }
    }
}