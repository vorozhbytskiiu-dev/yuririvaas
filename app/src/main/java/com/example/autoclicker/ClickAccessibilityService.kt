package com.example.autoclicker

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent

/**
 * Accessibility service responsible for dispatching tap gestures
 * at a fixed screen point, repeatedly, with a configurable interval.
 *
 * Controlled by MainActivity via the companion object's static reference.
 */
class ClickAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var isClicking = false
    private var intervalMs: Long = 1000L
    private var clickX: Float = 0f
    private var clickY: Float = 0f

    companion object {
        var instance: ClickAccessibilityService? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
        stopClicking()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Not used: we don't need to read screen content, only dispatch clicks.
    }

    override fun onInterrupt() {
        stopClicking()
    }

    fun configure(x: Float, y: Float, intervalMillis: Long) {
        clickX = x
        clickY = y
        intervalMs = intervalMillis.coerceAtLeast(50L) // safety floor
    }

    fun startClicking() {
        if (isClicking) return
        isClicking = true
        scheduleNextClick()
    }

    fun stopClicking() {
        isClicking = false
        handler.removeCallbacksAndMessages(null)
    }

    fun isRunning(): Boolean = isClicking

    private fun scheduleNextClick() {
        if (!isClicking) return
        performTap(clickX, clickY)
        handler.postDelayed({ scheduleNextClick() }, intervalMs)
    }

    private fun performTap(x: Float, y: Float) {
        val path = Path().apply { moveTo(x, y) }
        val stroke = GestureDescription.StrokeDescription(path, 0, 50)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        dispatchGesture(gesture, null, null)
    }
}
