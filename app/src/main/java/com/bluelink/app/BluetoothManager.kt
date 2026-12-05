
package com.bluelink.app

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context

class BlueLinkBluetooth(context: Context) {

    private val bluetoothManager =
        context.getSystemService(Context.BLUETOOTH_SERVICE)
                as BluetoothManager

    val adapter: BluetoothAdapter?
        get() = bluetoothManager.adapter

    fun isBluetoothSupported(): Boolean {
        return adapter != null
    }

    fun isBluetoothEnabled(): Boolean {
        return adapter?.isEnabled == true
    }
}
