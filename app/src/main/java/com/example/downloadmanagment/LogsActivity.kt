package com.example.downloadmanagment

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class LogsActivity : AppCompatActivity() {

    private lateinit var rvLogs: RecyclerView
    private lateinit var spinnerLogLevel: Spinner
    private lateinit var etLogSearch: EditText
    private lateinit var logsAdapter: LogsAdapter

    private val allLogs = mutableListOf<LogEntry>()
    private var currentFilteredLogs = listOf<LogEntry>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_logs)

        rvLogs = findViewById(R.id.rvLogs)
        spinnerLogLevel = findViewById(R.id.spinnerLogLevel)
        etLogSearch = findViewById(R.id.etLogSearch)

        setupLogsData()
        setupRecyclerView()
        setupFilters()
    }

    private fun setupLogsData() {
        // Sample logs for demonstration
        allLogs.add(LogEntry(System.currentTimeMillis() - 10000, LogLevel.INFO, "DownloadService", "Starting download: file1.zip"))
        allLogs.add(LogEntry(System.currentTimeMillis() - 8000, LogLevel.INFO, "DownloadService", "Connecting to server..."))
        allLogs.add(LogEntry(System.currentTimeMillis() - 5000, LogLevel.WARNING, "NetworkStatus", "Slow connection detected"))
        allLogs.add(LogEntry(System.currentTimeMillis() - 3000, LogLevel.ERROR, "DownloadService", "Connection timeout"))
        allLogs.add(LogEntry(System.currentTimeMillis() - 1000, LogLevel.INFO, "DownloadService", "Retrying download..."))

        currentFilteredLogs = allLogs.toList()
    }

    private fun setupRecyclerView() {
        logsAdapter = LogsAdapter(currentFilteredLogs)
        rvLogs.layoutManager = LinearLayoutManager(this)
        rvLogs.adapter = logsAdapter
    }

    private fun setupFilters() {
        // Spinner for Log Levels
        val levels = mutableListOf("All Levels")
        levels.addAll(LogLevel.values().map { it.name })

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, levels)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerLogLevel.adapter = adapter

        spinnerLogLevel.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                applyFilters()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Search Filter
        etLogSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                applyFilters()
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun applyFilters() {
        val selectedLevel = spinnerLogLevel.selectedItem.toString()
        val searchQuery = etLogSearch.text.toString().lowercase()

        currentFilteredLogs = allLogs.filter { log ->
            val matchesLevel = selectedLevel == "All Levels" || log.level.name == selectedLevel
            val matchesSearch = log.message.lowercase().contains(searchQuery) ||
                    log.tag.lowercase().contains(searchQuery)
            matchesLevel && matchesSearch
        }

        if (currentFilteredLogs.isEmpty()) {
            Toast.makeText(this, "No logs found", Toast.LENGTH_SHORT).show()
        }

        logsAdapter.updateLogs(currentFilteredLogs)
    }
}