package com.jarvis.gamingoptimizer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.fragment.app.Fragment

class QuickSettingsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val activity = requireActivity() as MainActivity

        val scroll = ScrollView(activity).apply {
            setBackgroundColor(android.graphics.Color.BLACK)
            isFillViewport = true
        }

        val root = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                activity.dp(14),
                activity.dp(18),
                activity.dp(14),
                activity.dp(25)
            )
        }

        root.addView(activity.heading("Quick Settings"))

        val subtitle = TextView(activity).apply {
            text = "GAMING CONTROL CENTER"
            textSize = 11f
            letterSpacing = 2f
            setTextColor(0xFF999999.toInt())
            setPadding(activity.dp(8), 0, 0, activity.dp(22))
        }
        root.addView(subtitle)

        val displayCard = activity.makeCard()

        activity.addSetting(
            displayCard,
            "↻",
            "Refresh Rate Settings",
            "OPEN"
        ) {
            activity.openDisplaySettings()
        }

        activity.addSetting(
            displayCard,
            "FPS",
            "FPS Information",
            "INFO"
        ) {
            android.widget.Toast.makeText(
                activity,
                "FPS depends on the game and device",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }

        activity.addSetting(
            displayCard,
            "☀",
            "Brightness Settings",
            "OPEN"
        ) {
            activity.openDisplaySettings()
        }

        root.addView(displayCard)
        root.addView(space(activity, 20))

        val gameCard = activity.makeCard()

        activity.addSetting(
            gameCard,
            "◉",
            "Game Session Timer",
            "INFO"
        ) {
            android.widget.Toast.makeText(
                activity,
                "Session timer will be added next",
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }

        activity.addSetting(
            gameCard,
            "⌁",
            "Network Monitor",
            "INFO"
        ) {
            android.widget.Toast.makeText(
                activity,
                "Network monitor will be added next",
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }

        activity.addSetting(
            gameCard,
            "🎙",
            "Jarvis Compatibility",
            "SAFE"
        ) {
            android.widget.Toast.makeText(
                activity,
                "Optimizer will not intentionally stop Jarvis",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }

        root.addView(gameCard)
        root.addView(space(activity, 20))

        val deviceCard = activity.makeCard()

        activity.addSetting(
            deviceCard,
            "▣",
            "Device Information",
            "VIEW"
        ) {
            android.widget.Toast.makeText(
                activity,
                "Android " + android.os.Build.VERSION.RELEASE,
                android.widget.Toast.LENGTH_LONG
            ).show()
        }

        root.addView(deviceCard)

        scroll.addView(root)
        return scroll
    }

    private fun space(
        activity: MainActivity,
        height: Int
    ): View {
        return View(activity).apply {
            layoutParams = LinearLayout.LayoutParams(
                1,
                activity.dp(height)
            )
        }
    }
}
