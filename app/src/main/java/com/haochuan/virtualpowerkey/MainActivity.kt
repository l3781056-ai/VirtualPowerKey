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
            text = "開啟無障礙服務後，螢幕會出現可拖曳的懸浮球：\n\n• 短按：鎖定螢幕\n• 長按：叫出電源選單"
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
