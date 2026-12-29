package com.jarvis.gamingoptimizer

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Process
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.widget.ViewPager2

class MainActivity : FragmentActivity() {

    private lateinit var pager: ViewPager2
    private lateinit var indicator: View

    private val blue = Color.rgb(55, 125, 245)
    private val grey = Color.rgb(145, 145, 145)
    private val white = Color.WHITE

    private val freeFireIndiaPackage = "com.dts.freefireth"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
        }

        pager = ViewPager2(this).apply {
            adapter = PagesAdapter(this@MainActivity)
            orientation = ViewPager2.ORIENTATION_HORIZONTAL
            isUserInputEnabled = true
            layoutParams = LinearLayout.LayoutParams(
                -1, 0, 1f
            )
        }

        val bottom = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(8), dp(12), dp(8), dp(20))
            setBackgroundColor(Color.BLACK)
        }

        val overlayButton = TextView(this).apply {
            text = "🎮 START FLOATING PANEL"
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            gravity = Gravity.CENTER
            background = rounded(blue, 14)
            setPadding(dp(14), dp(12), dp(14), dp(12))

            setOnClickListener {
                startGameOverlay()
            }
        }

        indicator = View(this).apply {
            background = rounded(blue, 10)
            layoutParams = LinearLayout.LayoutParams(
                dp(28), dp(4)
            )
        }

        bottom.addView(
            overlayButton,
            LinearLayout.LayoutParams(
                -2, -2
            ).apply {
                rightMargin = dp(18)
            }
        )

        bottom.addView(indicator)

        root.addView(pager)
        root.addView(bottom)

        pager.registerOnPageChangeCallback(
            object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    indicator.layoutParams =
                        LinearLayout.LayoutParams(
                            dp(28), dp(4)
                        ).apply {
                            leftMargin = if (position == 0) {
                                0
                            } else {
                                dp(28)
                            }
                        }
                }
            }
        )

        setContentView(root)
    }

    fun startGameOverlay() {

        if (!Settings.canDrawOverlays(this)) {

            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )

            startActivity(intent)

            Toast.makeText(
                this,
                "Gaming Optimizer ko Display over other apps permission do",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        try {
            val intent = Intent(
                this,
                GameOverlayService::class.java
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }

            Toast.makeText(
                this,
                "Gaming Sidebar Started",
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Sidebar start nahi hua: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun makeCard(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(Color.rgb(38, 38, 38), 25)
            clipToOutline = true
        }
    }

    fun addSetting(
        parent: LinearLayout,
        symbol: String,
        label: String,
        value: String,
        color: Int = blue,
        action: () -> Unit = {}
    ) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(15), dp(14), dp(15))
            minimumHeight = dp(72)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }

        val icon = TextView(this).apply {
            text = symbol
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            gravity = Gravity.CENTER
            background = rounded(color, 50)
            layoutParams = LinearLayout.LayoutParams(
                dp(40), dp(40)
            )
        }

        val title = TextView(this).apply {
            text = label
            textSize = 16f
            setTextColor(white)
            gravity = Gravity.CENTER_VERTICAL
        }

        val titleParams = LinearLayout.LayoutParams(
            0, -2, 1f
        ).apply {
            leftMargin = dp(15)
        }

        val trailing = TextView(this).apply {
            text = "$value  ›"
            textSize = 13f
            setTextColor(grey)
        }

        row.addView(icon)
        row.addView(title, titleParams)
        row.addView(trailing)

        parent.addView(row)

        val line = View(this).apply {
            setBackgroundColor(Color.rgb(58, 58, 58))
            layoutParams = LinearLayout.LayoutParams(-1, dp(1))
        }

        parent.addView(line)
    }

    fun heading(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 25f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            setPadding(dp(8), dp(25), dp(8), dp(20))
        }
    }

    fun rounded(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    fun dp(value: Int): Int {
        return (
            value * resources.displayMetrics.density
        ).toInt()
    }

    fun startOptimizer() {
        try {
            val intent = Intent(
                this,
                OptimizerService::class.java
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }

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

    fun stopOptimizer() {
        stopService(
            Intent(this, OptimizerService::class.java)
        )

        Toast.makeText(
            this,
            "Optimizer stopped",
            Toast.LENGTH_SHORT
        ).show()
    }

    fun checkRam(): String {
        val manager =
            getSystemService(Context.ACTIVITY_SERVICE)
                as android.app.ActivityManager

        val memory =
            android.app.ActivityManager.MemoryInfo()

        manager.getMemoryInfo(memory)

        val total = memory.totalMem / (1024 * 1024)
        val available = memory.availMem / (1024 * 1024)
        val used = total - available

        return "TOTAL RAM       ${total} MB\n\n" +
            "USED RAM        ${used} MB\n\n" +
            "AVAILABLE RAM   ${available} MB"
    }

    private fun hasUsagePermission(): Boolean {
        val appOps =
            getSystemService(Context.APP_OPS_SERVICE)
                as AppOpsManager

        @Suppress("DEPRECATION")
        return appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            packageName
        ) == AppOpsManager.MODE_ALLOWED
    }

    fun checkFreeFireIndia() {
        if (!hasUsagePermission()) {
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

    fun openUsageSettings() {
        startActivity(
            Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
        )
    }

    fun openDisplaySettings() {
        startActivity(
            Intent(Settings.ACTION_DISPLAY_SETTINGS)
        )
    }
}
