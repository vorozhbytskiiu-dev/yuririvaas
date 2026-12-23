package com.example.autoclicker

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.ImageButton

/**
 * Draws a small floating draggable button over other apps.
 * Tap = start/stop clicking at the button's current position.
 * Drag = move the button to the spot on screen you want auto-clicked.
 */
class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var floatingView: View
    private lateinit var params: WindowManager.LayoutParams

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        floatingView = LayoutInflater.from(this).inflate(R.layout.overlay_button, null)

        val layoutFlag = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.START
        params.x = 100
        params.y = 300

        windowManager.addView(floatingView, params)

        val button = floatingView.findViewById<ImageButton>(R.id.overlay_button)
        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f
        var moved = false

        button.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - initialTouchX).toInt()
                    val dy = (event.rawY - initialTouchY).toInt()
                    if (kotlin.math.abs(dx) > 10 || kotlin.math.abs(dy) > 10) moved = true
                    params.x = initialX + dx
                    params.y = initialY + dy
                    windowManager.updateViewLayout(floatingView, params)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) toggleClicking(button)
                    true
                }
                else -> false
            }
        }
    }

    private fun toggleClicking(button: ImageButton) {
        val service = ClickAccessibilityService.instance
        if (service == null) {
            // Accessibility service not enabled; nothing we can do from here.
            return
        }
        if (service.isRunning()) {
            service.stopClicking()
            button.setImageResource(R.drawable.ic_play)
        } else {
            // Click point = center of the floating button's current position.
            val centerX = params.x + (floatingView.width / 2f)
            val centerY = params.y + (floatingView.height / 2f)
            val interval = AppPrefs.getIntervalMs(this)
            service.configure(centerX, centerY, interval)
            service.startClicking()
            button.setImageResource(R.drawable.ic_stop)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        ClickAccessibilityService.instance?.stopClicking()
        if (::floatingView.isInitialized) {
            windowManager.removeView(floatingView)
        }
    }
}
