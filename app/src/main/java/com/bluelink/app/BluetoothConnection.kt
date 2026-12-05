
package com.bluelink.app

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothServerSocket
import android.bluetooth.BluetoothSocket
import android.content.Context
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID
import kotlin.concurrent.thread

class BluetoothConnection(
    context: Context,
    private val onConnected: () -> Unit,
    private val onMessageReceived: (String) -> Unit,
    private val onDisconnected: () -> Unit,
    private val onError: (String) -> Unit
) {

    companion object {
        private const val SERVICE_NAME = "BlueLink"
        private val APP_UUID: UUID =
            UUID.fromString("7b6a2c10-9f31-4d82-a541-8c7e2b6d9010")
    }

    private val manager =
        context.getSystemService(Context.BLUETOOTH_SERVICE)
                as BluetoothManager

    private val adapter: BluetoothAdapter?
        get() = manager.adapter

    @Volatile
    private var socket: BluetoothSocket? = null

    @Volatile
    private var serverSocket: BluetoothServerSocket? = null

    @Volatile
    private var running = false

    private var outputStream: OutputStream? = null

    fun startServer() {
        if (!BluetoothPermissions.hasPermissions(managerContext())) {
            onError("Bluetooth permissions not granted")
            return
        }

        thread {
            try {
                val server = adapter?.listenUsingRfcommWithServiceRecord(
                    SERVICE_NAME,
                    APP_UUID
                ) ?: throw IOException("Bluetooth unavailable")

                serverSocket = server
                val connectedSocket = server.accept()

                server.close()
                serverSocket = null

                setupConnection(connectedSocket)

            } catch (e: Exception) {
                if (running) onError(
                    e.message ?: "Server connection failed"
                )
            }
        }
    }

    fun connectToDevice(device: BluetoothDevice) {
        if (!BluetoothPermissions.hasPermissions(managerContext())) {
            onError("Bluetooth permissions not granted")
            return
        }

        thread {
            try {
                adapter?.cancelDiscovery()

                val clientSocket =
                    device.createRfcommSocketToServiceRecord(APP_UUID)

                clientSocket.connect()
                setupConnection(clientSocket)

            } catch (e: Exception) {
                onError(e.message ?: "Connection failed")
            }
        }
    }

    @Synchronized
    private fun setupConnection(connectedSocket: BluetoothSocket) {
        try {
            socket = connectedSocket
            outputStream = connectedSocket.outputStream
            running = true

            onConnected()

            thread {
                listenForMessages(connectedSocket)
            }

        } catch (e: IOException) {
            onError("Could not initialize connection")
            close()
        }
    }

    private fun listenForMessages(
        connectedSocket: BluetoothSocket
    ) {
        val input: InputStream = connectedSocket.inputStream
        val buffer = ByteArray(1024)

        try {
            while (running) {
                val count = input.read(buffer)

                if (count == -1) break

                val message = String(buffer, 0, count, Charsets.UTF_8)
                onMessageReceived(message)
            }
        } catch (e: IOException) {
            if (running) onError("Connection interrupted")
        } finally {
            close()
            onDisconnected()
        }
    }

    @Synchronized
    fun sendMessage(message: String): Boolean {
        return try {
            val data = (message + "\n").toByteArray(Charsets.UTF_8)
            outputStream?.write(data)
            outputStream?.flush()
            true
        } catch (e: IOException) {
            false
        }
    }

    @Synchronized
    fun close() {
        running = false

        try {
            serverSocket?.close()
            socket?.close()
        } catch (e: IOException) {
            onError("Error closing connection")
        }

        serverSocket = null
        socket = null
        outputStream = null
    }

    private fun managerContext(): Context {
        return contextReference
    }

    private val contextReference = context
}
