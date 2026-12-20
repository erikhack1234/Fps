package com.example.fpscounter

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var startButton: Button
    private lateinit var stopButton: Button

    private val notifPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { _ ->
            startOverlayIfAllowed()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        startButton = findViewById(R.id.startButton)
        stopButton = findViewById(R.id.stopButton)

        startButton.setOnClickListener { requestAndStart() }
        stopButton.setOnClickListener {
            startService(Intent(this, OverlayService::class.java).apply { action = OverlayService.ACTION_STOP })
            updateStatus()
        }
    }

    override fun onResume() {
        super.onResume()
        updateStatus()
    }

    private fun requestAndStart() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
            statusText.text = getString(R.string.permission_needed)
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notifPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }

        startOverlayIfAllowed()
    }

    private fun startOverlayIfAllowed() {
        if (!Settings.canDrawOverlays(this)) {
            updateStatus()
            return
        }
        val intent = Intent(this, OverlayService::class.java).apply { action = OverlayService.ACTION_START }
        ContextCompat.startForegroundService(this, intent)
        statusText.text = getString(R.string.overlay_running)
        // Minimiza o app para o usuário ver o overlay sobre outras telas
        moveTaskToBack(true)
    }

    private fun updateStatus() {
        statusText.text = if (Settings.canDrawOverlays(this)) {
            getString(R.string.ready_status)
        } else {
            getString(R.string.permission_needed)
        }
    }
}
