
package com.bluelink.app

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class ChatView(
    context: Context,
    private val onSendMessage: (String) -> Unit
) : LinearLayout(context) {

    private val messagesContainer = LinearLayout(context)
    private val inputField = EditText(context)
    private val scrollView = ScrollView(context)

    init {
        orientation = VERTICAL
        setPadding(16, 16, 16, 16)
        setBackgroundColor(Color.rgb(10, 14, 30))

        val title = TextView(context).apply {
            text = "BlueLink Chat"
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(0, 10, 0, 20)
        }

        addView(title)

        scrollView.apply {
            isFillViewport = true
            addView(messagesContainer)
        }

        messagesContainer.orientation = VERTICAL
        messagesContainer.setPadding(4, 8, 4, 8)

        addView(
            scrollView,
            LayoutParams(
                LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        val bottomBar = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        inputField.apply {
            hint = "Write a message..."
            setHintTextColor(Color.LTGRAY)
            setTextColor(Color.WHITE)
            textSize = 15f
            setSingleLine(true)
            setPadding(14, 12, 14, 12)

            background = GradientDrawable().apply {
                setColor(Color.rgb(30, 38, 60))
                cornerRadius = 22f
            }
        }

        bottomBar.addView(
            inputField,
            LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
        )

        val sendButton = Button(context).apply {
            text = "SEND"
            setTextColor(Color.WHITE)
            setOnClickListener {
                val message = inputField.text.toString().trim()

                if (message.isNotEmpty()) {
                    onSendMessage(message)
                    inputField.text.clear()
                }
            }
        }

        bottomBar.addView(
            sendButton,
            LayoutParams(
                LayoutParams.WRAP_CONTENT,
                LayoutParams.WRAP_CONTENT
            )
        )

        addView(bottomBar)
    }

    fun addMessage(message: String, sentByMe: Boolean) {

        val bubble = TextView(context).apply {
            text = message
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(16, 12, 16, 12)

            background = GradientDrawable().apply {
                setColor(
                    if (sentByMe)
                        Color.rgb(40, 105, 220)
                    else
                        Color.rgb(35, 45, 68)
                )
                cornerRadius = 20f
            }
        }

        val container = LinearLayout(context).apply {
            gravity = if (sentByMe)
                Gravity.END else Gravity.START
            setPadding(0, 5, 0, 5)
            addView(
                bubble,
                LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
        }

        messagesContainer.addView(container)

        scrollView.post {
            scrollView.fullScroll(ScrollView.FOCUS_DOWN)
        }
    }

    fun clearMessages() {
        messagesContainer.removeAllViews()
    }
}
