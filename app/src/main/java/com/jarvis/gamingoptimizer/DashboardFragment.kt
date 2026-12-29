
package com.jarvis.gamingoptimizer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.fragment.app.Fragment

class DashboardFragment : Fragment() {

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

        root.addView(activity.heading("Gaming Optimizer"))

        val subtitle = TextView(activity).apply {
            text = "ULTRA GAMING DASHBOARD"
            textSize = 11f
            letterSpacing = 2f
            setTextColor(0xFF999999.toInt())
            setPadding(activity.dp(8), 0, 0, activity.dp(22))
        }
        root.addView(subtitle)

        val statusCard = activity.makeCard()

        activity.addSetting(
            statusCard,
            "⚡",
            "Ultra Game Mode",
            "READY",
            0xFF3985F5.toInt()
        ) {
            activity.startOptimizer()
        }

        activity.addSetting(
            statusCard,
            "▶",
            "Start Optimizer",
            "START",
            0xFF50DC8C.toInt()
        ) {
            activity.startOptimizer()
        }

        activity.addSetting(
            statusCard,
            "■",
            "Stop Optimizer",
            "STOP"
        ) {
            activity.stopOptimizer()
        }

        root.addView(statusCard)
        root.addView(space(activity, 20))

        val ramCard = activity.makeCard()

        activity.addSetting(
            ramCard,
            "▥",
            "Device RAM Monitor",
            "VIEW"
        ) {
            TextView(activity).apply {
                text = activity.checkRam()
                textSize = 15f
                setTextColor(-1)
                setPadding(
                    activity.dp(20),
                    activity.dp(15),
                    activity.dp(20),
                    activity.dp(15)
                )
            }.also {
                ramCard.addView(it)
            }
        }

        root.addView(ramCard)
        root.addView(space(activity, 20))

        val gameCard = activity.makeCard()

        activity.addSetting(
            gameCard,
            "G",
            "Free Fire India",
            "CHECK"
        ) {
            activity.checkFreeFireIndia()
        }

        activity.addSetting(
            gameCard,
            "⚙",
            "Usage Access",
            "OPEN"
        ) {
            activity.openUsageSettings()
        }

        root.addView(gameCard)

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
