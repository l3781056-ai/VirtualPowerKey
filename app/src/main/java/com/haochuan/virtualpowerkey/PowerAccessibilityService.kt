package com.haochuan.virtualpowerkey

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.TextView
import kotlin.math.abs

class PowerAccessibilityService : AccessibilityService() {

    private lateinit var windowManager: WindowManager
    private var floatingView: View? = null
    private lateinit var params: WindowManager.LayoutParams

    private val handler = Handler(Looper.getMainLooper())
    private var isLongPressTriggered = false
    private val longPressRunnable = Runnable {
        isLongPressTriggered = true
        performGlobalAction(GLOBAL_ACTION_POWER_DIALOG)
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        showFloatingBall()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun showFloatingBall() {
        if (floatingView != null) return

        val size = (56 * resources.displayMetrics.density).toInt()
        val ball = TextView(this).apply {
            text = "⏻"
            textSize = 26f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#98FF98"))
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#CC000000"))
                setStroke(4, Color.parseColor("#98FF98"))
            }
        }

        params = WindowManager.LayoutParams(
            size,
            size,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = (resources.displayMetrics.heightPixels / 2)
        }

        var initialX = 0
        var initialY = 0
        var touchX = 0f
        var touchY = 0f
        var hasMoved = false

        ball.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    hasMoved = false
                    isLongPressTriggered = false
                    handler.postDelayed(longPressRunnable, 550)
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - touchX).toInt()
                    val dy = (event.rawY - touchY).toInt()
                    if (abs(dx) > 15 || abs(dy) > 15) {
                        hasMoved = true
                        handler.removeCallbacks(longPressRunnable)
                        params.x = initialX + dx
                        params.y = initialY + dy
                        windowManager.updateViewLayout(ball, params)
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    handler.removeCallbacks(longPressRunnable)
                    if (!hasMoved && !isLongPressTriggered && event.action == MotionEvent.ACTION_UP) {
                        performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
                    }
                    true
                }
                else -> false
            }
        }

        floatingView = ball
        windowManager.addView(ball, params)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        floatingView?.let {
            windowManager.removeView(it)
            floatingView = null
        }
    }
}
