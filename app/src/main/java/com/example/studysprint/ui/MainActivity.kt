package com.example.studysprint.ui

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.studysprint.data.AppDatabase
import com.example.studysprint.data.Prefs
import com.example.studysprint.data.SessionEntity
import com.example.studysprint.databinding.ActivityMainBinding
import com.example.studysprint.network.QuoteApi
import com.example.studysprint.service.TimerService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val activityOptions = listOf("Deep Work", "Reading", "Flashcards", "Break")

    private var totalSeconds: Int = 25 * 60
    private var remainingSeconds: Int = totalSeconds
    private var running: Boolean = false

    private val tickReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action != TimerService.BROADCAST_TICK) return

            remainingSeconds = intent.getIntExtra(TimerService.EXTRA_REMAINING, remainingSeconds)
            totalSeconds = intent.getIntExtra(TimerService.EXTRA_TOTAL, totalSeconds)
            running = intent.getBooleanExtra(TimerService.EXTRA_RUNNING, false)

            val name = intent.getStringExtra(TimerService.EXTRA_NAME) ?: selectedActivityName()
            updateUi(name)

            if (!running && remainingSeconds == 0) {
                onSprintFinished(name)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.title = ""

        requestPostNotificationsIfNeeded()

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, activityOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerActivity.adapter = adapter

        val minutes = Prefs.getSprintMinutes(this)
        totalSeconds = minutes * 60
        remainingSeconds = totalSeconds

        binding.progress.max = totalSeconds
        updateUi(selectedActivityName())

        binding.btnStart.setOnClickListener { startServiceTimer() }
        binding.btnPause.setOnClickListener { pauseServiceTimer() }
        binding.btnStop.setOnClickListener { stopServiceTimer() }

        binding.btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        binding.btnHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
        binding.btnShare.setOnClickListener { shareStatus() }

        lifecycleScope.launch {
            val quote = withContext(Dispatchers.IO) { QuoteApi.fetchQuote() }
            binding.tvQuote.text = quote
        }
    }

    override fun onResume() {
        super.onResume()

        val minutes = Prefs.getSprintMinutes(this)
        totalSeconds = minutes * 60

        val filter = IntentFilter(TimerService.BROADCAST_TICK)

        ContextCompat.registerReceiver(
            this,
            tickReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        binding.progress.max = totalSeconds
        if (!running) {
            remainingSeconds = totalSeconds
            updateUi(selectedActivityName())
        }
    }

    override fun onPause() {
        super.onPause()
        try {
            unregisterReceiver(tickReceiver)
        } catch (_: IllegalArgumentException) { }
    }

    private fun selectedActivityName(): String {
        return binding.spinnerActivity.selectedItem?.toString() ?: "Deep Work"
    }

    private fun startServiceTimer() {

        // If the time is NOT working, and we have remaining time -> Continue (don't reset)
        if (!running && remainingSeconds > 0 && remainingSeconds < totalSeconds) {

            val intent = Intent(this, TimerService::class.java).apply {
                action = TimerService.ACTION_START
                putExtra(TimerService.EXTRA_TOTAL_SECONDS, totalSeconds)
                putExtra(TimerService.EXTRA_ACTIVITY_NAME, selectedActivityName())
                putExtra(TimerService.EXTRA_REMAINING, remainingSeconds) // IMPORTANT
            }

            ContextCompat.startForegroundService(this, intent)
            running = true
            Toast.makeText(this, "Started", Toast.LENGTH_SHORT).show()
            updateUi(selectedActivityName())
            return
        }

        // Normal start (beginning)
        val minutes = Prefs.getSprintMinutes(this)
        totalSeconds = minutes * 60
        remainingSeconds = totalSeconds
        binding.progress.max = totalSeconds

        val intent = Intent(this, TimerService::class.java).apply {
            action = TimerService.ACTION_START
            putExtra(TimerService.EXTRA_TOTAL_SECONDS, totalSeconds)
            putExtra(TimerService.EXTRA_ACTIVITY_NAME, selectedActivityName())
        }

        ContextCompat.startForegroundService(this, intent)
        running = true
        updateUi(selectedActivityName())
    }

    private fun pauseServiceTimer() {
        val intent = Intent(this, TimerService::class.java).apply {
            action = TimerService.ACTION_PAUSE
        }
        startService(intent)
        running = false
        Toast.makeText(this, "Paused", Toast.LENGTH_SHORT).show()
        updateUi(selectedActivityName())
    }

    private fun stopServiceTimer() {
        val intent = Intent(this, TimerService::class.java).apply {
            action = TimerService.ACTION_STOP
        }
        startService(intent)
        running = false
        Toast.makeText(this, "Stopped", Toast.LENGTH_SHORT).show()
        remainingSeconds = totalSeconds
        updateUi(selectedActivityName())
    }

    private fun updateUi(activityName: String) {
        binding.tvTimer.text = formatTime(remainingSeconds)
        binding.progress.progress = totalSeconds - remainingSeconds

        val state = if (running) getString(com.example.studysprint.R.string.state_running) else getString(
            com.example.studysprint.R.string.state_paused)
        binding.tvTitle.text = getString(
            com.example.studysprint.R.string.activity_state,
            activityName,
            state
        )
    }

    private fun onSprintFinished(activityName: String) {
        Toast.makeText(this, getString(com.example.studysprint.R.string.toast_finished, activityName), Toast.LENGTH_SHORT).show()

        lifecycleScope.launch(Dispatchers.IO) {
            val db = AppDatabase.getInstance(this@MainActivity)
            db.sessionDao().insert(
                SessionEntity(
                    activityName = activityName,
                    plannedSeconds = totalSeconds,
                    completedSeconds = totalSeconds,
                    completed = true,
                    finishedAtEpochMs = System.currentTimeMillis()
                )
            )
        }
    }

    private fun shareStatus() {
        val text = getString(com.example.studysprint.R.string.share_text, selectedActivityName(), formatTime(remainingSeconds))
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(intent, getString(com.example.studysprint.R.string.share_chooser)))
    }

    private fun formatTime(seconds: Int): String {
        val m = seconds / 60
        val s = seconds % 60
        return "%02d:%02d".format(m, s)
    }

    private fun requestPostNotificationsIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

        if (!granted) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                1001
            )
        }
    }
}