
package com.jarvis.gamingoptimizer

import android.app.Activity
import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Process
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var statusText: TextView
    private lateinit var ramText: TextView

    private val freeFireIndiaPackage = "com.dts.freefireth"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(25, 40, 25, 40)
            setBackgroundColor(Color.rgb(12, 17, 30))
        }

        val title = TextView(this).apply {
            text = "FREE FIRE INDIA OPTIMIZER"
            textSize = 23f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
        }

        statusText = TextView(this).apply {
            text = "Gaming Optimizer Ready"
            textSize = 17f
            gravity = Gravity.CENTER
            setTextColor(Color.GREEN)
            setPadding(0, 25, 0, 25)
        }

        ramText = TextView(this).apply {
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(0, 15, 0, 20)
        }

        val startButton = Button(this).apply {
            text = "START OPTIMIZER"
            setOnClickListener {
                val serviceIntent =
                    Intent(this@MainActivity, OptimizerService::class.java)

                startForegroundService(serviceIntent)
                statusText.text = "OPTIMIZER STARTED"
            }
        }

        val permissionButton = Button(this).apply {
            text = "ENABLE USAGE ACCESS"
            setOnClickListener {
                startActivity(
                    Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                )
            }
        }

        val checkButton = Button(this).apply {
            text = "CHECK FREE FIRE INDIA"
            setOnClickListener {
                checkFreeFireIndia()
            }
        }

        val ramButton = Button(this).apply {
            text = "CHECK RAM"
            setOnClickListener {
                checkRam()
            }
        }

        layout.addView(title)
        layout.addView(statusText)
        layout.addView(ramText)
        layout.addView(startButton)
        layout.addView(permissionButton)
        layout.addView(checkButton)
        layout.addView(ramButton)

        setContentView(layout)

        checkRam()
    }

    private fun hasUsagePermission(): Boolean {
        val appOps =
            getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager

        @Suppress("DEPRECATION")
        val result = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            packageName
        )

        return result == AppOpsManager.MODE_ALLOWED
    }

    private fun checkFreeFireIndia() {
        if (!hasUsagePermission()) {
            statusText.text = "Please enable Usage Access first"
            return
        }

        val manager =
            getSystemService(Context.USAGE_STATS_SERVICE)
                as UsageStatsManager

        val end = System.currentTimeMillis()
        val start = end - 60_000

        val stats = manager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            start,
            end
        )

        val detected = stats?.any {
            it.packageName == freeFireIndiaPackage &&
                it.lastTimeUsed >= start
        } ?: false

        statusText.text = if (detected) {
            "FREE FIRE INDIA USAGE DETECTED"
        } else {
            "FREE FIRE INDIA NOT DETECTED RECENTLY"
        }
    }

    private fun checkRam() {
        val manager =
            getSystemService(Context.ACTIVITY_SERVICE)
                as android.app.ActivityManager

        val memory = android.app.ActivityManager.MemoryInfo()
        manager.getMemoryInfo(memory)

        val total = memory.totalMem / (1024 * 1024)
        val available = memory.availMem / (1024 * 1024)
        val used = total - available

        ramText.text = """
            TOTAL RAM: ${total} MB
            USED RAM: ${used} MB
            AVAILABLE RAM: ${available} MB
        """.trimIndent()
    }
}
