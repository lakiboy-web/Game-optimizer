package com.jarvis.gamingoptimizer

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment

class QuickSettingsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 32, 24, 24)
            setBackgroundColor(0xFF000000.toInt())
        }

        fun addSetting(name: String) {
            val item = TextView(requireContext()).apply {
                text = name
                textSize = 17f
                gravity = Gravity.CENTER_VERTICAL
                setTextColor(0xFFFFFFFF.toInt())
                setPadding(20, 18, 20, 18)
                setBackgroundColor(0xFF202020.toInt())
            }

            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            params.bottomMargin = 14
            layout.addView(item, params)
        }

        addSetting("⚡ Ultra Game Mode")
        addSetting("Refresh Rate Information")
        addSetting("FPS Monitor Information")
        addSetting("Network Monitor")
        addSetting("Touch Response Information")
        addSetting("Screen Brightness")
        addSetting("Sound Settings")
        addSetting("Game Session Timer")
        addSetting("Jarvis Compatibility")
        addSetting("Device Information")

        return layout
    }
}
