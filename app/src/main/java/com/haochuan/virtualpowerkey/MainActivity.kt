package com.haochuan.virtualpowerkey

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val action = intent?.action
        if (action == "com.haochuan.virtualpowerkey.ACTION_POWER_MENU") {
            if (PowerAccessibilityService.showPowerDialog()) {
                finishAndRemoveTask()
                return
            }
        } else if (PowerAccessibilityService.instance != null) {
            if (PowerAccessibilityService.lockScreen()) {
                finishAndRemoveTask()
                return
            }
        }

        showSetupUi()
    }

    private fun showSetupUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.BLACK)
            setPadding(64, 64, 64, 64)
        }

        val title = TextView(this).apply {
            text = "虛擬電源鍵"
            textSize = 32f
            setTextColor(Color.parseColor("#98FF98"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 32)
        }

        val desc = TextView(this).apply {
            text = "無懸浮球清爽版：\n\n• 點桌面圖示：直接鎖定螢幕\n• 長按桌面圖示 → 點「電源選單」：關機／重開機\n\n請先開啟無障礙服務："
            textSize = 18f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 64)
        }

        val btn = Button(this).apply {
            text = "前往開啟無障礙服務"
            textSize = 20f
            setTextColor(Color.BLACK)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#98FF98"))
                cornerRadius = 24f
            }
            setPadding(48, 32, 48, 32)
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        root.addView(title)
        root.addView(desc)
        root.addView(btn)
        setContentView(root)
    }
}
