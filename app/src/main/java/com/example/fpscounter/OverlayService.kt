package com.example.fpscounter

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Choreographer
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import androidx.core.app.NotificationCompat

class OverlayService : Service(), Choreographer.FrameCallback {

    companion object {
        const val ACTION_START = "com.example.fpscounter.action.START"
        const val ACTION_STOP = "com.example.fpscounter.action.STOP"
        private const val CHANNEL_ID = "fps_overlay"
        private const val NOTIF_ID = 1
    }

    private var windowManager: WindowManager? = null
    private var overlayView: View? = null
    private var fpsText: TextView? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private val choreographer: Choreographer by lazy { Choreographer.getInstance() }

    private var startTimeNanos: Long = 0L
    private var frames: Int = 0
    private var running = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopSelf()
                return START_NOT_STICKY
            }
            else -> {
                startForeground(NOTIF_ID, buildNotification())
                if (overlayView == null) showOverlay()
                if (!running) {
                    running = true
                    startTimeNanos = 0L
                    frames = 0
                    choreographer.postFrameCallback(this)
                }
            }
        }
        return START_STICKY
    }

    private fun showOverlay() {
        val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        windowManager = wm

        val view = LayoutInflater.from(this).inflate(R.layout.overlay_fps, null)
        fpsText = view.findViewById(R.id.overlayFpsText)

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 24
            y = 120
        }

        setupDrag(view, params)
        wm.addView(view, params)
        overlayView = view
        layoutParams = params
    }

    private fun setupDrag(view: View, params: WindowManager.LayoutParams) {
        var initialX = 0
        var initialY = 0
        var touchX = 0f
        var touchY = 0f
        view.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = initialX + (event.rawX - touchX).toInt()
                    params.y = initialY + (event.rawY - touchY).toInt()
                    windowManager?.updateViewLayout(view, params)
                    true
                }
                else -> false
            }
        }
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (!running) return
        if (startTimeNanos == 0L) startTimeNanos = frameTimeNanos
        frames++
        val elapsed = frameTimeNanos - startTimeNanos
        if (elapsed >= 1_000_000_000L) {
            val fps = frames * 1_000_000_000.0 / elapsed.toDouble()
            fpsText?.text = String.format("%.0f FPS", fps)
            startTimeNanos = frameTimeNanos
            frames = 0
        }
        choreographer.postFrameCallback(this)
    }

    private fun buildNotification(): Notification {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "FPS Overlay",
                NotificationManager.IMPORTANCE_LOW
            ).apply { description = "Mantém o contador de FPS ativo" }
            nm.createNotificationChannel(channel)
        }

        val openIntent = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this, 1, Intent(this, OverlayService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Contador de FPS ativo")
            .setContentText("Toque para abrir. Arraste o overlay para mover.")
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentIntent(openIntent)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Parar", stopIntent)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        running = false
        choreographer.removeFrameCallback(this)
        try {
            if (overlayView != null) windowManager?.removeView(overlayView)
        } catch (_: Exception) {
        }
        overlayView = null
        super.onDestroy()
    }
}
