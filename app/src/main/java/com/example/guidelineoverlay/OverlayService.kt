package com.example.guidelineoverlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import androidx.core.app.NotificationCompat

/**
 * Foreground Service responsável por gerenciar as janelas sobrepostas via WindowManager,
 * manter a notificação persistente e controlar a visibilidade via acelerômetro.
 */
class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var overlayView: OverlayView
    private lateinit var modeButton: Button
    private lateinit var sensorHelper: SensorHelper

    private var isOverlayVisible = true

    override fun onCreate() {
        super.onCreate()

        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        // 1. Cria a camada transparente em tela cheia com as linhas-guia
        overlayView = OverlayView(this)
        val overlayParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )
        windowManager.addView(overlayView, overlayParams)

        // 2. Cria o botão flutuante pequeno para alternar entre modo reto e refletido
        modeButton = createModeToggleButton()
        val margin = resources.getDimensionPixelSize(R.dimen.toggle_button_margin)
        val buttonParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = margin
            y = margin * 3
        }
        windowManager.addView(modeButton, buttonParams)

        // 3. Inicia o monitoramento de shake para mostrar/ocultar as linhas
        sensorHelper = SensorHelper(this) {
            toggleOverlayVisibility()
        }
        sensorHelper.start()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::sensorHelper.isInitialized) {
            sensorHelper.stop()
        }
        if (::overlayView.isInitialized && overlayView.windowToken != null) {
            windowManager.removeView(overlayView)
        }
        if (::modeButton.isInitialized && modeButton.windowToken != null) {
            windowManager.removeView(modeButton)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    /**
     * Alterna a visibilidade das linhas-guia quando um shake é detectado.
     */
    private fun toggleOverlayVisibility() {
        isOverlayVisible = !isOverlayVisible
        overlayView.visibility = if (isOverlayVisible) View.VISIBLE else View.GONE
        modeButton.alpha = if (isOverlayVisible) 1.0f else 0.5f
    }

    /**
     * Constrói o botão flutuante estilizado de troca de modo.
     */
    private fun createModeToggleButton(): Button {
        val padH = resources.getDimensionPixelSize(R.dimen.toggle_button_padding_h)
        val padV = resources.getDimensionPixelSize(R.dimen.toggle_button_padding_v)
        val textSizePx = resources.getDimension(R.dimen.toggle_button_text_size)

        val bg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 40f
            setColor(Color.argb(200, 33, 33, 33))
            setStroke(2, Color.argb(200, 0, 229, 255))
        }

        return Button(this).apply {
            text = getString(R.string.btn_toggle_straight)
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_PX, textSizePx)
            background = bg
            setPadding(padH, padV, padH, padV)
            isAllCaps = false
            setOnClickListener {
                val newMode = overlayView.toggleMode()
                text = if (newMode == GuidelineMode.STRAIGHT) {
                    getString(R.string.btn_toggle_straight)
                } else {
                    getString(R.string.btn_toggle_reflected)
                }
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(getString(R.string.notification_text))
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "guideline_overlay_channel"
        private const val NOTIFICATION_ID = 1001
    }
}
