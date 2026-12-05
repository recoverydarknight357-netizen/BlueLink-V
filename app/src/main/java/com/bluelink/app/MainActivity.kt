
package com.bluelink.app

import android.Manifest
import android.app.Activity
import android.bluetooth.BluetoothDevice
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var root: LinearLayout
    private lateinit var statusText: TextView
    private lateinit var deviceList: DeviceListView
    private lateinit var chatView: ChatView

    private var discovery: DeviceDiscovery? = null
    private var connection: BluetoothConnection? = null

    private val bg = Color.rgb(10, 14, 30)
    private val blue = Color.rgb(40, 105, 220)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        buildInterface()
    }

    private fun buildInterface() {

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 25, 20, 15)
            setBackgroundColor(bg)
        }

        val title = TextView(this).apply {
            text = "BlueLink"
            textSize = 32f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 10, 0, 5)
        }

        val subtitle = TextView(this).apply {
            text = "PRIVATE • LOCAL • CONNECTED"
            textSize = 11f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        statusText = TextView(this).apply {
            text = "Bluetooth: Ready to check"
            textSize = 14f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(10, 20, 10, 20)
        }

        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val scanButton = Button(this).apply {
            text = "SCAN"
            setOnClickListener {
                checkPermissionsAndScan()
            }
        }

        val serverButton = Button(this).apply {
            text = "HOST"
            setOnClickListener {
                checkPermissionsAndHost()
            }
        }

        buttons.addView(
            scanButton,
            LinearLayout.LayoutParams(0, 55, 1f)
        )

        buttons.addView(
            serverButton,
            LinearLayout.LayoutParams(0, 55, 1f)
        )

        val deviceTitle = TextView(this).apply {
            text = "Nearby devices"
            textSize = 20f
            setTextColor(Color.WHITE)
            setPadding(0, 15, 0, 10)
        }

        deviceList = DeviceListView(this) { device ->
            connectToDevice(device)
        }

        val deviceScroll = ScrollView(this).apply {
            addView(deviceList)
        }

        chatView = ChatView(this) { message ->
            val sent = connection?.sendMessage(message) == true

            if (sent) {
                chatView.addMessage(message, true)
            } else {
                updateStatus("Message could not be sent")
            }
        }

        chatView.visibility = View.GONE

        root.addView(title)
        root.addView(subtitle)
        root.addView(statusText)
        root.addView(buttons)
        root.addView(deviceTitle)

        root.addView(
            deviceScroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        root.addView(
            chatView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                300
            )
        )

        setContentView(root)
    }

    private fun checkPermissionsAndScan() {

        if (!BluetoothPermissions.hasPermissions(this)) {
            BluetoothPermissions.requestPermissions(this)
            updateStatus("Grant Bluetooth permissions first")
            return
        }

        startScanning()
    }

    private fun checkPermissionsAndHost() {

        if (!BluetoothPermissions.hasPermissions(this)) {
            BluetoothPermissions.requestPermissions(this)
            updateStatus("Grant Bluetooth permissions first")
            return
        }

        startHosting()
    }

    private fun startScanning() {

        deviceList.clearDevices()

        val scanner = discovery ?: DeviceDiscovery(this) { device ->
            runOnUiThread {
                deviceList.addDevice(device)
            }
        }.also {
            discovery = it
        }

        val started = scanner.startDiscovery()

        updateStatus(
            if (started)
                "Searching for nearby devices..."
            else
                "Could not start scanning. Check Bluetooth."
        )
    }

    private fun startHosting() {

        closeConnection()

        connection = createConnection()

        connection?.startServer()

        updateStatus("Waiting for another BlueLink device...")
    }

    private fun connectToDevice(device: DiscoveredDevice) {

        if (!BluetoothPermissions.hasPermissions(this)) {
            BluetoothPermissions.requestPermissions(this)
            return
        }

        discovery?.stopDiscovery()

        closeConnection()

        connection = createConnection()

        updateStatus("Connecting to ${device.name}...")

        connection?.connectToDevice(device.device)
    }

    private fun createConnection(): BluetoothConnection {

        return BluetoothConnection(
            context = this,

            onConnected = {
                runOnUiThread {
                    updateStatus("Connected successfully")
                    chatView.visibility = View.VISIBLE
                }
            },

            onMessageReceived = { message ->
                runOnUiThread {
                    chatView.addMessage(message, false)
                }
            },

            onDisconnected = {
                runOnUiThread {
                    updateStatus("Device disconnected")
                }
            },

            onError = { error ->
                runOnUiThread {
                    updateStatus("Connection error: $error")
                }
            }
        )
    }

    private fun closeConnection() {
        connection?.close()
        connection = null
    }

    private fun updateStatus(message: String) {
        statusText.text = message
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (requestCode == 1001) {
            if (BluetoothPermissions.hasPermissions(this)) {
                updateStatus("Permissions granted. Ready to connect.")
            } else {
                updateStatus("Bluetooth permissions denied")
            }
        }
    }

    override fun onDestroy() {
        discovery?.stopDiscovery()
        closeConnection()
        super.onDestroy()
    }
}
