package com.jarvis.gamingoptimizer

import android.app.Activity
import android.os.Bundle
import android.app.ActivityManager
import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var ramText: TextView
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(25, 40, 25, 40)
            setBackgroundColor(Color.rgb(12, 17, 30))
        }

        val title = TextView(this).apply {
            text = "GAMING OPTIMIZER"
            textSize = 26f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
        }

        statusText = TextView(this).apply {
            text = "Gaming system ready"
            textSize = 17f
            gravity = Gravity.CENTER
            setTextColor(Color.GREEN)
        }

        ramText = TextView(this).apply {
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(0, 25, 0, 25)
        }

        val checkButton = Button(this).apply {
            text = "CHECK PERFORMANCE"
            setOnClickListener {
                checkPerformance()
            }
        }

        val gameButton = Button(this).apply {
            text = "START GAMING MODE"
            setOnClickListener {
                statusText.text = "Gaming Mode Activated"
                Toast.makeText(
                    this@MainActivity,
                    "Gaming Mode Started",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        layout.addView(title)
        layout.addView(statusText)
        layout.addView(ramText)
        layout.addView(checkButton)
        layout.addView(gameButton)

        setContentView(layout)

        checkPerformance()
    }

    private fun checkPerformance() {
        val manager =
            getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager

        val memory = ActivityManager.MemoryInfo()
        manager.getMemoryInfo(memory)

        val total = memory.totalMem / (1024 * 1024)
        val available = memory.availMem / (1024 * 1024)
        val used = total - available

        ramText.text = """
            Total RAM: ${total} MB
            Available RAM: ${available} MB
            Used RAM: ${used} MB
        """.trimIndent()
    }
}
