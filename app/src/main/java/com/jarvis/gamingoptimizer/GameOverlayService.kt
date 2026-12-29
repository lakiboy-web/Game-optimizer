package com.jarvis.gamingoptimizer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class GameOverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var handleView: View? = null
    private var panelView: View? = null

    private val blue = Color.rgb(35, 110, 255)
    private val white = Color.WHITE
    private val grey = Color.rgb(160, 165, 180)

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onCreate() {
        super.onCreate()

        windowManager =
            getSystemService(Context.WINDOW_SERVICE) as WindowManager

        createNotificationChannel()
        startForeground(2001, makeNotification())

        showHandle()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "gaming_overlay",
                "Gaming Optimizer",
                NotificationManager.IMPORTANCE_LOW
            )

            val manager =
                getSystemService(NotificationManager::class.java)

            manager.createNotificationChannel(channel)
        }
    }

    private fun makeNotification(): Notification {
        val builder =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Notification.Builder(this, "gaming_overlay")
            } else {
                @Suppress("DEPRECATION")
                Notification.Builder(this)
            }

        return builder
            .setContentTitle("Gaming Optimizer")
            .setContentText("Gaming sidebar is running")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setOngoing(true)
            .build()
    }

    private fun overlayParams(
        width: Int,
        height: Int,
        gravity: Int
    ): WindowManager.LayoutParams {

        return WindowManager.LayoutParams(
            width,
            height,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            android.graphics.PixelFormat.TRANSLUCENT
        ).apply {
            this.gravity = gravity
            x = 0
            y = 0
        }
    }

    private fun rounded(
        color: Int,
        radius: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun showHandle() {
        if (handleView != null) return

        val handle = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            background = rounded(
                Color.rgb(15, 24, 45), 18
            )
        }

        val line = View(this).apply {
            background = rounded(blue, 5)
            layoutParams = LinearLayout.LayoutParams(
                dp(4), dp(38)
            )
        }

        handle.addView(line)

        var downX = 0f
        var downY = 0f

        handle.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX
                    downY = event.rawY
                    true
                }

                MotionEvent.ACTION_UP -> {
                    val distance = event.rawX - downX

                    if (distance > dp(25)) {
                        showPanel()
                    }

                    true
                }

                else -> true
            }
        }

        handleView = handle

        windowManager.addView(
            handle,
            overlayParams(
                dp(30),
                dp(105),
                Gravity.START or Gravity.CENTER_VERTICAL
            )
        )
    }

    private fun showPanel() {
        if (panelView != null) return

        handleView?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
            handleView = null
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            background = rounded(
                Color.rgb(10, 14, 27), 25
            )
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(18))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(5), dp(8), dp(5), dp(16))
        }

        val heading = TextView(this).apply {
            text = "🎮 Gaming Optimizer"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
        }

        val close = TextView(this).apply {
            text = "✕"
            textSize = 23f
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(dp(12), 0, dp(5), 0)
            setOnClickListener {
                closePanel()
            }
        }

        header.addView(
            heading,
            LinearLayout.LayoutParams(0, -2, 1f)
        )
        header.addView(close)
        root.addView(header)

        val status = makeCard()

        addInfo(status, "FPS", "—", "Waiting for data")
        addInfo(status, "Network", "—", "Latency unavailable")
        addInfo(status, "Battery", getBatteryLevel(), "Battery level")

        root.addView(status)
        root.addView(space(12))

        val modeCard = makeCard()
        addSectionTitle(modeCard, "⚡ Performance Mode")

        addAction(modeCard, "Pro Gamer", "Visual mode") {
            showMessage("Performance mode is not connected yet")
        }

        addAction(modeCard, "Balanced", "Visual mode") {
            showMessage("Balanced mode selected")
        }

        addAction(modeCard, "Battery Saver", "Visual mode") {
            showMessage("Battery Saver selected")
        }

        root.addView(modeCard)
        root.addView(space(12))

        val toolsCard = makeCard()
        addSectionTitle(toolsCard, "🛠 Quick Tools")

        addAction(toolsCard, "Brightness Settings", "OPEN") {
            openSettings(android.provider.Settings.ACTION_DISPLAY_SETTINGS)
        }

        addAction(toolsCard, "Rotation Settings", "OPEN") {
            openSettings(android.provider.Settings.ACTION_DISPLAY_SETTINGS)
        }

        addAction(toolsCard, "Game Tools", "INFO") {
            showMessage("More gaming tools coming next")
        }

        addAction(toolsCard, "Jarvis Compatibility", "SAFE") {
            showMessage("Jarvis service will not be intentionally stopped")
        }

        root.addView(toolsCard)
        root.addView(space(12))

        val musicCard = makeCard()
        addSectionTitle(musicCard, "♫ Music Control")
        addAction(musicCard, "Music controls", "INFO") {
            showMessage("Media controls will be added next")
        }
        root.addView(musicCard)

        scroll.addView(root)
        panelView = scroll

        windowManager.addView(
            scroll,
            overlayParams(
                dp(320),
                WindowManager.LayoutParams.MATCH_PARENT,
                Gravity.START or Gravity.CENTER_VERTICAL
            )
        )
    }

    private fun makeCard(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(
                Color.rgb(27, 33, 50), 20
            )
            setPadding(dp(10), dp(8), dp(10), dp(8))
        }
    }

    private fun addSectionTitle(
        parent: LinearLayout,
        title: String
    ) {
        val text = TextView(this).apply {
            this.text = title
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            setPadding(dp(8), dp(8), dp(8), dp(10))
        }
        parent.addView(text)
    }

    private fun addInfo(
        parent: LinearLayout,
        title: String,
        value: String,
        subtitle: String
    ) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(7), dp(8), dp(7))
        }

        val top = TextView(this).apply {
            text = "$title     $value"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
        }

        val bottom = TextView(this).apply {
            text = subtitle
            textSize = 11f
            setTextColor(grey)
        }

        row.addView(top)
        row.addView(bottom)
        parent.addView(row)
    }

    private fun addAction(
        parent: LinearLayout,
        title: String,
        value: String,
        action: () -> Unit
    ) {
        val row = TextView(this).apply {
            text = "$title                         $value  ›"
            textSize = 14f
            setTextColor(white)
            setPadding(dp(10), dp(14), dp(5), dp(14))
            isClickable = true
            setOnClickListener { action() }
        }

        parent.addView(row)

        val divider = View(this).apply {
            setBackgroundColor(Color.rgb(55, 60, 75))
            layoutParams = LinearLayout.LayoutParams(
                -1, dp(1)
            )
        }
        parent.addView(divider)
    }

    private fun space(height: Int): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                1, dp(height)
            )
        }
    }

    private fun getBatteryLevel(): String {
        val battery = registerReceiver(
            null,
            android.content.IntentFilter(
                Intent.ACTION_BATTERY_CHANGED
            )
        )

        val level = battery?.getIntExtra(
            "level", -1
        ) ?: -1

        return if (level >= 0) "$level%" else "—"
    }

    private fun openSettings(action: String) {
        try {
            val intent = Intent(action).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        } catch (_: Exception) {
            showMessage("Setting could not be opened")
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun closePanel() {
        panelView?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
        }

        panelView = null
        showHandle()
    }

    override fun onDestroy() {
        panelView?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
        }

        handleView?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
        }

        panelView = null
        handleView = null

        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
