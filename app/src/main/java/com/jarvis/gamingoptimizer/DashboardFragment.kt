package com.jarvis.gamingoptimizer

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment

class DashboardFragment : Fragment() {

    override fun onCreateView(
        inflater: android.view.LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 32, 24, 24)
            setBackgroundColor(0xFF000000.toInt())
        }

        fun addText(text: String, size: Float) {
            val item = TextView(requireContext()).apply {
                this.text = text
                textSize = size
                setTextColor(0xFFFFFFFF.toInt())
                gravity = Gravity.CENTER_VERTICAL
                setPadding(20, 18, 20, 18)
                setBackgroundColor(0xFF202020.toInt())
            }

            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            params.bottomMargin = 16
            layout.addView(item, params)
        }

        addText("GAMING DASHBOARD", 23f)
        addText("Ultra Game Mode", 20f)
        addText("RAM Monitor", 18f)
        addText("Battery Monitor", 18f)
        addText("Gaming Session", 18f)
        addText("Optimizer Status", 18f)

        return layout
    }
}
