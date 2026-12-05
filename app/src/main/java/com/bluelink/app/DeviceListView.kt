
package com.bluelink.app

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView

class DeviceListView(
    context: Context,
    private val onDeviceClick: (DiscoveredDevice) -> Unit
) : LinearLayout(context) {

    private val deviceAddresses = mutableSetOf<String>()

    init {
        orientation = VERTICAL
    }

    fun addDevice(device: DiscoveredDevice) {

        if (!deviceAddresses.add(device.address)) return

        val card = LinearLayout(context).apply {
            orientation = VERTICAL
            setPadding(20, 16, 20, 16)
            gravity = Gravity.CENTER_VERTICAL

            background = GradientDrawable().apply {
                setColor(Color.rgb(24, 32, 55))
                cornerRadius = 22f
                setStroke(1, Color.rgb(55, 75, 115))
            }

            isClickable = true
            isFocusable = true

            setOnClickListener {
                onDeviceClick(device)
            }
        }

        val name = TextView(context).apply {
            text = device.name
            textSize = 17f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }

        val address = TextView(context).apply {
            text = device.address
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(0, 6, 0, 0)
        }

        card.addView(name)
        card.addView(address)

        addView(
            card,
            LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 12
            }
        )
    }

    fun clearDevices() {
        removeAllViews()
        deviceAddresses.clear()
    }
}
