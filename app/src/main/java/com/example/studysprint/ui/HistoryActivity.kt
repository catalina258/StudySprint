package com.example.studysprint.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studysprint.R
import com.example.studysprint.data.AppDatabase
import com.example.studysprint.databinding.ActivityHistoryBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding
    private val adapter = SessionAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvSessions.layoutManager = LinearLayoutManager(this)
        binding.rvSessions.adapter = adapter

        binding.btnReset.setOnClickListener {
            showResetDialog()
        }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.history_title)


    }
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
    override fun onResume() {
        super.onResume()
        loadSessions()
    }

    private fun loadSessions() {
        lifecycleScope.launch {
            val sessions = withContext(Dispatchers.IO) {
                AppDatabase.getInstance(this@HistoryActivity).sessionDao().getAll()
            }
            adapter.submit(sessions)
        }
    }

    private fun showResetDialog() {
        AlertDialog.Builder(this)
            .setMessage(getString(R.string.reset_confirm))
            .setPositiveButton("Yes") { _, _ ->
                clearHistory()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun clearHistory() {
        lifecycleScope.launch(Dispatchers.IO) {
            val db = AppDatabase.getInstance(this@HistoryActivity)
            db.sessionDao().deleteAll()

            withContext(Dispatchers.Main) {
                Toast.makeText(
                    this@HistoryActivity,
                    getString(R.string.reset_done),
                    Toast.LENGTH_SHORT
                ).show()

                loadSessions() // refresh list
            }
        }
    }
}