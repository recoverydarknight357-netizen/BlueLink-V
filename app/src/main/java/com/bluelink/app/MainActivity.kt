
package com.bluelink.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private val backgroundColor = Color.rgb(10, 14, 30)
    private val accentColor = Color.rgb(65, 130, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 35, 24, 24)
            setBackgroundColor(backgroundColor)
        }

        val logo = TextView(this).apply {
            text = "BlueLink"
            textSize = 34f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "PRIVATE. LOCAL. CONNECTED."
            textSize = 11f
            letterSpacing = 0.2f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(20, 30, 20, 30)
            background = GradientDrawable().apply {
                setColor(Color.rgb(24, 32, 55))
                cornerRadius = 28f
                setStroke(1, Color.rgb(55, 75, 115))
            }
        }

        val statusTitle = TextView(this).apply {
            text = "Bluetooth Status"
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val status = TextView(this).apply {
            text = "● Not Connected"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 15, 0, 0)
        }

        val description = TextView(this).apply {
            text = "Connect nearby Android devices\nwithout internet or mobile data."
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 0)
        }

        statusCard.addView(statusTitle)
        statusCard.addView(status)
        statusCard.addView(description)

        val heading = TextView(this).apply {
            text = "Your Connections"
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(0, 35, 0, 15)
        }

        val emptyState = TextView(this).apply {
            text = "No devices connected yet.\n\nYour nearby devices will appear here."
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(15, 35, 15, 35)
        }

        root.addView(logo)
        root.addView(subtitle)

        root.addView(
            statusCard,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 45
            }
        )

        root.addView(heading)
        root.addView(emptyState)

        setContentView(root)
    }
}
