package com.example.tripper_app

import android.content.Intent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log


//class MapsNotificationListener : NotificationListenerService() {
//
//    companion object {
//        val notifications = mutableListOf<String>()
//    }
//
//    override fun onNotificationPosted(sbn: StatusBarNotification?) {
//        sbn?.let {
//
//            val extras = it.notification.extras
//
//            val title = extras.getString("android.title") ?: "No Title"
//            val text = extras.getCharSequence("android.text") ?: "No Text"
//
//            val message = "$title : $text"
//
//            notifications.add(message)
//        }
//    }
//}
class MapsNotificationListener : NotificationListenerService() {

    companion object {
        var latestNotification = "No notification yet"
    }
    override fun onCreate() {
        super.onCreate()

        Log.d("MAPS_TEST", "SERVICE CREATED")
    }
    override fun onListenerConnected() {
        super.onListenerConnected()

        Log.d("MAPS", "✅ Notification Listener Connected")
    }

//    override fun onNotificationPosted(sbn: StatusBarNotification) {
//
//
//        Log.d("MAPS", "📩 Notification received")
//
//        val packageName = sbn.packageName
//
//        val extras = sbn.notification.extras
//
//        val title = extras.getString("android.title") ?: ""
//        val text = extras.getCharSequence("android.text")?.toString() ?: ""
//
//        val msg = """
//APP: $packageName
//TITLE: $title
//TEXT: $text
//    """.trimIndent()
////        BluetoothManager.socket
////            ?.outputStream
////            ?.write((msg + "\n").toByteArray())
//
//
//        val textLines =
//            extras.getCharSequenceArray("android.textLines")
//
//        if (textLines != null) {
//
//            for (line in textLines) {
//
//                Log.d(
//                    "FULL_NOTIFICATION",
//                    "LINE = $line"
//                )
//            }
//        }
//
//
//        val latestMessage = if (
//            textLines != null &&
//            textLines.isNotEmpty()
//        ) {
//
//            textLines.last().toString()
//
//        } else {
//
//            extras.getCharSequence("android.text")
//                ?.toString() ?: ""
//        }
////        BluetoothManager.socket
////            ?.outputStream
////            ?.write((text + "\n").toByteArray())
//
//        BluetoothManager.socket
//            ?.outputStream
//            ?.write((latestMessage + "\n").toByteArray())
//        NotificationRepository.latestNotification.value = msg
//        Log.d("MAPS", "✅ Broadcast sent")
//        Log.d("MAPS_TEST", "NOTIFICATION ARRIVED")
//
//    }

    // notificaiton logging code
//    override fun onNotificationPosted(sbn: StatusBarNotification) {
//
//        Log.d("FULL_NOTIFICATION", "========================")
//        Log.d("FULL_NOTIFICATION", "NEW NOTIFICATION")
//        Log.d("FULL_NOTIFICATION", "========================")
//
//        // Basic info
//        Log.d("FULL_NOTIFICATION", "PACKAGE = ${sbn.packageName}")
//        Log.d("FULL_NOTIFICATION", "POST TIME = ${sbn.postTime}")
//        Log.d("FULL_NOTIFICATION", "ID = ${sbn.id}")
//        Log.d("FULL_NOTIFICATION", "TAG = ${sbn.tag}")
//        Log.d("FULL_NOTIFICATION", "KEY = ${sbn.key}")
//
//        val notification = sbn.notification
//
//        // Notification flags
//        Log.d("FULL_NOTIFICATION", "FLAGS = ${notification.flags}")
//
//        // Category
//        Log.d(
//            "FULL_NOTIFICATION",
//            "CATEGORY = ${notification.category}"
//        )
//
//        // Channel ID
//        Log.d(
//            "FULL_NOTIFICATION",
//            "CHANNEL ID = ${notification.channelId}"
//        )
//
//        // Group info
//        Log.d(
//            "FULL_NOTIFICATION",
//            "GROUP KEY = ${notification.group}"
//        )
//
//        // Notification extras
//        val extras = notification.extras
//
//        Log.d(
//            "FULL_NOTIFICATION",
//            "------ EXTRAS START ------"
//        )
//
//        for (key in extras.keySet()) {
//
//            try {
//
//                val value = extras.get(key)
//
//                when (value) {
//
//                    is Array<*> -> {
//
//                        Log.d(
//                            "FULL_NOTIFICATION",
//                            "ARRAY KEY = $key"
//                        )
//
//                        value.forEachIndexed { index, item ->
//
//                            Log.d(
//                                "FULL_NOTIFICATION",
//                                "[$index] = $item"
//                            )
//                        }
//                    }
//
//                    else -> {
//
//                        Log.d(
//                            "FULL_NOTIFICATION",
//                            "$key = $value"
//                        )
//                    }
//                }
//
//            } catch (e: Exception) {
//
//                Log.d(
//                    "FULL_NOTIFICATION",
//                    "$key = ERROR READING VALUE"
//                )
//            }
//        }
//
//        Log.d(
//            "FULL_NOTIFICATION",
//            "------ EXTRAS END ------"
//        )
//
//        // Specifically inspect textLines
//        val textLines =
//            extras.getCharSequenceArray("android.textLines")
//
//        if (textLines != null) {
//
//            Log.d(
//                "FULL_NOTIFICATION",
//                "------ TEXT LINES ------"
//            )
//
//            textLines.forEachIndexed { index, line ->
//
//                Log.d(
//                    "FULL_NOTIFICATION",
//                    "LINE[$index] = $line"
//                )
//            }
//        }
//
//        // Messaging style messages
//        val messages = extras.getParcelableArray(
//            "android.messages"
//        )
//
//        if (messages != null) {
//
//            Log.d(
//                "FULL_NOTIFICATION",
//                "------ MESSAGES ------"
//            )
//
//            for (msg in messages) {
//
//                Log.d(
//                    "FULL_NOTIFICATION",
//                    msg.toString()
//                )
//            }
//        }
//
//        Log.d(
//            "FULL_NOTIFICATION",
//            "========================"
//        )
//    }
//
    override fun onNotificationPosted(
        sbn: StatusBarNotification
    ) {

        if (
            sbn.packageName !=
            "com.google.android.apps.maps"
        ) {
            return
        }

        val extras = sbn.notification.extras

        val distance =
            extras.getString("android.title") ?: ""

        val instruction =
            extras.getCharSequence("android.text")
                ?.toString() ?: ""

        Log.d("MAPS", "DISTANCE = $distance")
        Log.d("MAPS", "INSTRUCTION = $instruction")

        val direction = when {

            instruction.contains("keep left", true)
                -> "SLIGHT_LEFT"

            instruction.contains("keep right", true)
                -> "SLIGHT_RIGHT"

            instruction.contains("U-turn", true)
                    && instruction.contains("left", true)
                -> "UTURN_LEFT"

            instruction.contains("U-turn", true)
                    && instruction.contains("right", true)
                -> "UTURN_RIGHT"

            instruction.contains("left", true)
                -> "LEFT"

            instruction.contains("right", true)
                -> "RIGHT"

            else -> "STRAIGHT"
        }

        val cleanDistance =
            distance.replace("[^0-9]".toRegex(), "")

        val finalCommand =
            "$direction,$cleanDistance"

        Log.d("MAPS", "FINAL = $finalCommand")

        BluetoothManager.socket
            ?.outputStream
            ?.write((finalCommand + "\n").toByteArray())
    }
    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        super.onNotificationRemoved(sbn)

        Log.d("MAPS", "❌ Notification removed")
    }
}