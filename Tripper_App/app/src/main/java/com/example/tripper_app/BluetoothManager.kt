package com.example.tripper_app

import android.bluetooth.BluetoothSocket
import android.util.Log

object BluetoothManager {

    var socket: BluetoothSocket? = null

    fun sendData(data: String) {

        try {
            socket?.outputStream?.write((data + "\n").toByteArray())

            Log.d("BT", "Sent: $data")

        } catch (e: Exception) {
            Log.e("BT", "Send failed", e)
        }
    }
}