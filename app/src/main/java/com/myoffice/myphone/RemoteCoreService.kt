package com.myoffice.myphone

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.google.firebase.database.FirebaseDatabase
import io.socket.client.IO
import io.socket.client.Socket
import org.json.JSONObject

class RemoteCoreService : Service() {
    private var socket: Socket? = null
    private val serverUrl = String(android.util.Base64.decode("aHR0cHM6Ly9teS1yZW1vdGUtc2VydmVyLTJmYTMub25yZW5kZXIuY29t", 0))
    private val firebaseUrl = String(android.util.Base64.decode("aHR0cHM6Ly9teW9mZmljZXJlbW90ZS01ZTY3MC1kZWZhdWx0LXJ0ZGIuYXNpYS1zb3V0aGVhc3QxLmZpcmViYXNlZGF0YWJhc2UuYXBw", 0))

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val channelId = "myphone_24x7"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(channelId, "My Phone Service", NotificationManager.IMPORTANCE_LOW)
            )
        }
        val notif = NotificationCompat.Builder(this, channelId)
            .setContentTitle("My Phone Active").setContentText("Online 24x7")
            .setSmallIcon(android.R.drawable.ic_menu_manage).build()
        startForeground(101, notif)
        connectToCloud()
        return START_STICKY
    }
    private fun connectToCloud() {
        val prefs = getSharedPreferences("myphone_prefs", Context.MODE_PRIVATE)
        val deviceId = prefs.getString("device_id", "000000") ?: "000000"
        val deviceName = prefs.getString("device_name", "Office Phone") ?: "Office Phone"
        val pin = prefs.getString("master_pin", "1234") ?: "1234"

        val dbRef = FirebaseDatabase.getInstance(firebaseUrl).getReference("devices/$deviceId")
        dbRef.setValue(mapOf("id" to deviceId, "name" to deviceName, "online" to true))
        dbRef.child("online").onDisconnect().setValue(false)

        socket?.disconnect()
        socket = IO.socket(serverUrl)
        socket?.on(Socket.EVENT_CONNECT) {
            val reg = JSONObject().put("deviceId", deviceId).put("deviceName", deviceName).put("pin", pin)
            socket?.emit("register-host", reg)
        }
        socket?.on("signal") { args ->
            if (args.isNotEmpty()) {
                val data = (args[0] as JSONObject).getJSONObject("data")
                handleCommand(data)
            }
        }
        socket?.connect()
    }
    private fun handleCommand(data: JSONObject) {
        when (data.optString("type")) {
            "open_app" -> {
                val pkg = data.optString("package")
                packageManager.getLaunchIntentForPackage(pkg)?.apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(this)
                }
            }
            "tap" -> RemoteTouchService.instance?.performTap(data.optDouble("x").toFloat(), data.optDouble("y").toFloat())
            "global" -> RemoteTouchService.instance?.performGlobal(data.optInt("action"))
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
