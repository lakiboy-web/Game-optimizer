
package com.jarvis.gamingoptimizer

import android.app.Activity
import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.os.Process
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var statusValue: TextView
    private lateinit var ramValue: TextView

    private val bg = Color.BLACK
    private val panel = Color.rgb(46, 46, 46)
    private val blue = Color.rgb(55, 125, 245)
    private val white = Color.WHITE
    private val grey = Color.rgb(165, 165, 165)
    private val green = Color.rgb(80, 220, 140)

    private val freeFireIndiaPackage = "com.dts.freefireth"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(bg)
            isFillViewport = true
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(25), dp(8), dp(30))
        }

        val heading = TextView(this).apply {
            text = "Gaming Optimizer"
            textSize = 27f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(0, dp(25), 0, dp(8))
        }

        val subtitle = TextView(this).apply {
            text = "SMART GAMING CONTROL"
            textSize = 12f
            letterSpacing = 2f
            setTextColor(grey)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(30))
        }

        root.addView(heading)
        root.addView(subtitle)

        // Optimizer status card
        val statusCard = makeCard()

        statusValue = TextView(this).apply {
            text = "Optimizer is stopped"
            textSize = 17f
            setTextColor(grey)
            gravity = Gravity.CENTER_VERTICAL
        }

        statusCard.addView(
            settingRow("●", "Optimizer Status", "STOPPED", blue) {
                Toast.makeText(
                    this,
                    "Use Start Optimizer below",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        statusCard.addView(divider())

        statusCard.addView(
            settingRow("▶", "Start Optimizer", "Start", green) {
                startOptimizer()
            }
        )

        statusCard.addView(divider())

        statusCard.addView(
            settingRow("■", "Stop Optimizer", "Stop", blue) {
                stopService(
                    Intent(this, OptimizerService::class.java)
                )
                statusValue.text = "Optimizer is stopped"
                Toast.makeText(
                    this,
                    "Optimizer stopped",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        root.addView(statusCard)
        root.addView(space(22))

        // Device monitor card
        val deviceCard = makeCard()

        deviceCard.addView(
            settingRow("▥", "Device Monitor", "RAM", blue) {}
        )

        deviceCard.addView(divider())

        ramValue = TextView(this).apply {
            text = "Loading device information..."
            textSize = 15f
            setTextColor(white)
            setPadding(dp(22), dp(18), dp(18), dp(18))
        }

        deviceCard.addView(ramValue)

        deviceCard.addView(divider())

        deviceCard.addView(
            settingRow("↻", "Refresh RAM", "Refresh", blue) {
                checkRam()
            }
        )

        root.addView(deviceCard)
        root.addView(space(22))

        // Game settings card
        val gameCard = makeCard()

        gameCard.addView(
            settingRow("G", "Free Fire India", "Game", blue) {}
        )

        gameCard.addView(divider())

        gameCard.addView(
            settingRow("◉", "Check Game Usage", "Check", blue) {
                checkFreeFireIndia()
            }
        )

        gameCard.addView(divider())

        gameCard.addView(
            settingRow("⚙", "Usage Access", "Settings", blue) {
                startActivity(
                    Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                )
            }
        )

        root.addView(gameCard)
        root.addView(space(22))

        // About card
        val aboutCard = makeCard()

        aboutCard.addView(
            settingRow("ⓘ", "About Optimizer", "Version 1.1", blue) {
                Toast.makeText(
                    this,
                    "Gaming Optimizer Version 1.1",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        root.addView(aboutCard)

        val footer = TextView(this).apply {
            text = "GAMING OPTIMIZER"
            textSize = 11f
            letterSpacing = 2f
            setTextColor(grey)
            gravity = Gravity.CENTER
            setPadding(0, dp(30), 0, dp(10))
        }

        root.addView(footer)

        scroll.addView(root)
        setContentView(scroll)

        checkRam()
    }

    private fun makeCard(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(panel, 30)
            clipToOutline = true
        }
    }

    private fun settingRow(
        symbol: String,
        label: String,
        value: String,
        iconColor: Int,
        action: () -> Unit
    ): LinearLayout {

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(17), dp(15), dp(17))
            minimumHeight = dp(82)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }

        val icon = TextView(this).apply {
            text = symbol
            textSize = 21f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            gravity = Gravity.CENTER
            background = rounded(iconColor, 50)
            layoutParams = LinearLayout.LayoutParams(
                dp(42), dp(42)
            )
        }

        val title = TextView(this).apply {
            text = label
            textSize = 17f
            setTextColor(white)
            gravity = Gravity.CENTER_VERTICAL
            maxLines = 2
        }

        val titleParams = LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            1f
        ).apply {
            leftMargin = dp(18)
        }

        val trailing = TextView(this).apply {
            text = value + "  ›"
            textSize = 14f
            setTextColor(grey)
            gravity = Gravity.CENTER_VERTICAL
        }

        row.addView(icon)
        row.addView(title, titleParams)
        row.addView(trailing)

        return row
    }

    private fun divider(): View {
        return View(this).apply {
            setBackgroundColor(Color.rgb(65, 65, 65))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(1)
            )
        }
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun space(height: Int): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                1, dp(height)
            )
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun startOptimizer() {
        try {
            val intent = Intent(this, OptimizerService::class.java)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }

            statusValue.text = "Optimizer is starting"

            Toast.makeText(
                this,
                "Optimizer starting",
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Could not start Optimizer",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun hasUsagePermission(): Boolean {
        val appOps =
            getSystemService(Context.APP_OPS_SERVICE)
                as AppOpsManager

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
            Toast.makeText(
                this,
                "Please enable Usage Access",
                Toast.LENGTH_LONG
            ).show()

            startActivity(
                Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
            )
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

        Toast.makeText(
            this,
            if (detected) {
                "Free Fire usage found recently"
            } else {
                "Free Fire not detected recently"
            },
            Toast.LENGTH_LONG
        ).show()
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

        ramValue.text = """
            TOTAL RAM          ${total} MB

            USED RAM           ${used} MB

            AVAILABLE RAM      ${available} MB
        """.trimIndent()
    }
}
