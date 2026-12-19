package com.example.guidelineoverlay

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

/**
 * Tela principal para gerenciar a permissão SYSTEM_ALERT_WINDOW,
 * permissão de notificações (Android 13+) e iniciar/parar o Foreground Service.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var tvPermissionStatus: TextView
    private lateinit var btnGrantPermission: Button
    private lateinit var btnStartOverlay: Button
    private lateinit var btnStopOverlay: Button

    // Lançador para abrir as configurações de "Sobrepor a outros apps"
    private val overlayPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        updatePermissionUI()
    }

    // Lançador para solicitar POST_NOTIFICATIONS no Android 13+
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        // Continua independentemente da escolha para manter o serviço funcional
        startOverlayService()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvPermissionStatus = findViewById(R.id.tvPermissionStatus)
        btnGrantPermission = findViewById(R.id.btnGrantPermission)
        btnStartOverlay = findViewById(R.id.btnStartOverlay)
        btnStopOverlay = findViewById(R.id.btnStopOverlay)

        btnGrantPermission.setOnClickListener {
            requestOverlayPermission()
        }

        btnStartOverlay.setOnClickListener {
            if (hasOverlayPermission()) {
                checkNotificationAndStart()
            } else {
                Toast.makeText(this, R.string.permission_denied_toast, Toast.LENGTH_SHORT).show()
                requestOverlayPermission()
            }
        }

        btnStopOverlay.setOnClickListener {
            stopService(Intent(this, OverlayService::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        updatePermissionUI()
    }

    private fun hasOverlayPermission(): Boolean {
        return Settings.canDrawOverlays(this)
    }

    private fun updatePermissionUI() {
        if (hasOverlayPermission()) {
            tvPermissionStatus.text = getString(R.string.status_permission_ok)
            btnGrantPermission.isEnabled = false
            btnStartOverlay.isEnabled = true
        } else {
            tvPermissionStatus.text = getString(R.string.status_permission_missing)
            btnGrantPermission.isEnabled = true
            btnStartOverlay.isEnabled = false
        }
    }

    private fun requestOverlayPermission() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        overlayPermissionLauncher.launch(intent)
    }

    private fun checkNotificationAndStart() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        startOverlayService()
    }

    private fun startOverlayService() {
        val intent = Intent(this, OverlayService::class.java)
        ContextCompat.startForegroundService(this, intent)
    }
}
