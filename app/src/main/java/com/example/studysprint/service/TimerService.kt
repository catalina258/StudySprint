package com.example.studysprint.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.studysprint.R
import com.example.studysprint.ui.MainActivity
import kotlinx.coroutines.*

class TimerService : Service() {

    companion object {
        const val ACTION_START = "com.example.studysprint.action.START"
        const val ACTION_PAUSE = "com.example.studysprint.action.PAUSE"
        const val ACTION_STOP  = "com.example.studysprint.action.STOP"

        const val EXTRA_TOTAL_SECONDS = "extra_total_seconds"
        const val EXTRA_ACTIVITY_NAME = "extra_activity_name"

        const val BROADCAST_TICK = "com.example.studysprint.broadcast.TICK"
        const val EXTRA_REMAINING = "extra_remaining"
        const val EXTRA_TOTAL = "extra_total"
        const val EXTRA_RUNNING = "extra_running"
        const val EXTRA_NAME = "extra_name"

        private const val NOTIF_ID = 101
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private var totalSeconds: Int = 0
    private var remainingSeconds: Int = 0
    private var running: Boolean = false
    private var activityName: String = "Deep Work"

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannel(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                totalSeconds = intent.getIntExtra(EXTRA_TOTAL_SECONDS, 25 * 60)
                remainingSeconds = intent.getIntExtra(EXTRA_REMAINING, totalSeconds)
                activityName = intent.getStringExtra(EXTRA_ACTIVITY_NAME) ?: "Deep Work"

                startForeground(NOTIF_ID, buildNotification())
                startTimerLoop()
            }
            ACTION_PAUSE -> {
                running = false
                updateNotification()
                sendTick()
            }
            ACTION_STOP -> {
                running = false
                remainingSeconds = 0
                updateNotification()
                sendTick()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    private fun startTimerLoop() {
        if (running) return
        running = true
        updateNotification()

        serviceScope.launch {
            while (running && remainingSeconds > 0) {
                delay(1000)
                remainingSeconds -= 1
                sendTick()
                updateNotification()
            }
            if (remainingSeconds <= 0) {
                running = false
                sendTick()
                updateNotification()
            }
        }
    }

    private fun sendTick() {
        val tickIntent = Intent(BROADCAST_TICK).apply {
            setPackage(packageName)
            putExtra(EXTRA_REMAINING, remainingSeconds)
            putExtra(EXTRA_TOTAL, totalSeconds)
            putExtra(EXTRA_RUNNING, running)
            putExtra(EXTRA_NAME, activityName)
        }
        sendBroadcast(tickIntent)
    }

    private fun buildNotification(): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java)
        val pi = PendingIntent.getActivity(
            this, 0, openAppIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val status = if (running) getString(R.string.state_running) else getString(R.string.state_paused)
        val content = getString(
            R.string.title_state,
            getString(R.string.app_name),
            activityName,
            status
        )

        return NotificationCompat.Builder(this, NotificationHelper.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(content)
            .setContentIntent(pi)
            .setOngoing(running)
            .build()
    }

    private fun updateNotification() {
        val nm = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
        nm.notify(NOTIF_ID, buildNotification())
    }
}