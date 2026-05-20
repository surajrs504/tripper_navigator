package com.example.tripper_app

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothSocket
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.tripper_app.ui.theme.Tripper_AppTheme
import java.util.UUID


import android.provider.Settings

class MainActivity : ComponentActivity() {

    private var bluetoothAdapter: BluetoothAdapter? = null
    private var socket: BluetoothSocket? = null

    var logText by mutableStateOf("Logs:\n")

    private val uuid: UUID =
        UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        android.util.Log.d("MAIN_TEST", "MainActivity started")
        enableEdgeToEdge()

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()

        requestPermissions()

        addLog("Enable notification access in phone settings")

        setContent {
            val latestNotification =
                NotificationRepository.latestNotification.value
            Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        startActivity(
                            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                        )
                    }
                ) {
                    Text("Grant Notification Access")
                }

                Spacer(modifier = Modifier.height(16.dp))


            }
            Tripper_AppTheme {

                BluetoothUI(
                    latestNotification = latestNotification,
                    onConnect = {
                        connectToESP32("1C:C3:AB:BB:3E:A6")
                    },

                    // Manual test buttons
                    onSendLeft = {
                        sendData("LEFT,100")
                    },

                    onSendRight = {
                        sendData("RIGHT,50")
                    },

                    onSendStraight = {
                        sendData("STRAIGHT,200")
                    },

                    onSendUTurn = {
                        sendData("UTURN,30")
                    },



                    logs = logText,
                    onTestNotification = {

                        addLog("----- NOTIFICATION -----")
                        addLog(MapsNotificationListener.latestNotification)
                    },
                )
            }

        }
    }

    override fun onDestroy() {
        super.onDestroy()

    }

    private fun requestPermissions() {

        val permissions = mutableListOf<String>()

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.BLUETOOTH_CONNECT
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
        }

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }

        // Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissions.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        if (permissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(
                this,
                permissions.toTypedArray(),
                1
            )
        }
    }

    fun addLog(message: String) {
        logText += "$message\n"
    }

    fun connectToESP32(address: String) {

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.BLUETOOTH_CONNECT
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            addLog("Bluetooth permission missing")
            return
        }

        val device = bluetoothAdapter?.getRemoteDevice(address)

        Thread {

            try {

                addLog("Connecting...")

                socket = device?.createRfcommSocketToServiceRecord(uuid)

                socket?.connect()

                BluetoothManager.socket = socket

                runOnUiThread {
                    addLog("✅ Connected to ESP32")
                }

            } catch (e: Exception) {

                runOnUiThread {
                    addLog("❌ Connection failed: ${e.message}")
                }
            }

        }.start()
    }

    fun sendData(message: String) {

        if (socket == null || socket?.isConnected != true) {
            addLog("⚠️ Not connected")
            return
        }

        try {

            socket?.outputStream?.write((message + "\n").toByteArray())

            addLog("📤 Sent: $message")

        } catch (e: Exception) {

            addLog("❌ Send failed: ${e.message}")
        }
    }
}

@Composable
fun BluetoothUI(
    modifier: Modifier = Modifier,
    onConnect: () -> Unit,
    onSendLeft: () -> Unit,
    onSendRight: () -> Unit,
    onSendStraight: () -> Unit,
    onSendUTurn: () -> Unit,
    logs: String,
    onTestNotification: () -> Unit,
    latestNotification: String,

) {

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),

        verticalArrangement = Arrangement.Top,

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Button(onClick = onConnect) {
            Text("Connect ESP32")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row {

            Button(onClick = onSendLeft) {
                Text("LEFT")
            }

            Spacer(modifier = Modifier.width(10.dp))

            Button(onClick = onSendRight) {
                Text("RIGHT")
            }
        }
        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                onTestNotification()
            }
        ) {
            Text("TEST NOTIFICATION")
        }
        Spacer(modifier = Modifier.height(10.dp))

        Row {

            Button(onClick = onSendStraight) {
                Text("STRAIGHT")
            }

            Spacer(modifier = Modifier.width(10.dp))

            Button(onClick = onSendUTurn) {
                Text("U-TURN")
            }
        }

        Text(
            text = latestNotification,
            modifier = Modifier.verticalScroll(
                rememberScrollState()
            )
        )
        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Logs:",
            style = MaterialTheme.typography.titleMedium
        )

    }
}
