
package com.bluelink.app

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build

data class DiscoveredDevice(
    val name: String,
    val address: String,
    val device: BluetoothDevice
)

class DeviceDiscovery(
    private val context: Context,
    private val onDeviceFound: (DiscoveredDevice) -> Unit
) {

    private val manager =
        context.getSystemService(Context.BLUETOOTH_SERVICE)
                as BluetoothManager

    private val adapter: BluetoothAdapter?
        get() = manager.adapter

    private var receiverRegistered = false

    private val receiver = object : BroadcastReceiver() {

        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action != BluetoothDevice.ACTION_FOUND) return

            try {
                val device: BluetoothDevice =
                    if (Build.VERSION.SDK_INT >= 33) {
                        intent.getParcelableExtra(
                            BluetoothDevice.EXTRA_DEVICE,
                            BluetoothDevice::class.java
                        ) ?: return
                    } else {
                        @Suppress("DEPRECATION")
                        (intent.getParcelableExtra(
                            BluetoothDevice.EXTRA_DEVICE
                        ) as? BluetoothDevice) ?: return
                    }

                val name = device.name ?: "Unknown device"

                onDeviceFound(
                    DiscoveredDevice(
                        name = name,
                        address = device.address,
                        device = device
                    )
                )

            } catch (e: SecurityException) {
                e.printStackTrace()
            }
        }
    }

    fun startDiscovery(): Boolean {
        if (!BluetoothPermissions.hasPermissions(context)) {
            return false
        }

        return try {
            val bluetooth = adapter ?: return false

            if (!bluetooth.isEnabled) return false

            if (!receiverRegistered) {
                val filter = IntentFilter(
                    BluetoothDevice.ACTION_FOUND
                )

                if (Build.VERSION.SDK_INT >= 33) {
                    context.registerReceiver(
                        receiver,
                        filter,
                        Context.RECEIVER_NOT_EXPORTED
                    )
                } else {
                    context.registerReceiver(receiver, filter)
                }

                receiverRegistered = true
            }

            bluetooth.startDiscovery()

        } catch (e: SecurityException) {
            false
        }
    }

    fun stopDiscovery() {
        try {
            adapter?.cancelDiscovery()
        } catch (e: SecurityException) {
            // Permission may have been revoked.
        }

        if (receiverRegistered) {
            try {
                context.unregisterReceiver(receiver)
            } catch (e: IllegalArgumentException) {
                // Receiver was already unregistered.
            }

            receiverRegistered = false
        }
    }
}
