package com.myoffice.myphone

import android.app.AlertDialog
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val prefs = getSharedPreferences("myphone_prefs", Context.MODE_PRIVATE)
        val deviceId = prefs.getString("device_id", null) ?: (100000000..999999999).random().toString().also {
            prefs.edit().putString("device_id", it).apply()
        }
        val etName = findViewById<EditText>(R.id.etDeviceName)
        val etPin = findViewById<EditText>(R.id.etPin)
        etName.setText(prefs.getString("device_name", "Office Phone 1"))
        etPin.setText(prefs.getString("master_pin", ""))
        findViewById<TextView>(R.id.tvStatus).text = "ID: $deviceId | Status: Ready 24x7"
        findViewById<Button>(R.id.btnSaveStart).setOnClickListener {
            val name = etName.text.toString().trim()
            val pin = etPin.text.toString().trim()
            if (name.isEmpty() || pin.length < 4) return@setOnClickListener
            prefs.edit().putString("device_name", name).putString("master_pin", pin).apply()
            startForegroundService(Intent(this, RemoteCoreService::class.java))
            Toast.makeText(this, "24x7 Service Started!", Toast.LENGTH_SHORT).show()
        }
        findViewById<Button>(R.id.btnShortcutAdmin).setOnClickListener {
            val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
            intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, ComponentName(this, AdminLockReceiver::class.java))
            startActivity(intent)
        }
        findViewById<Button>(R.id.btnShortcutTouch).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        findViewById<Button>(R.id.btnShortcutBattery).setOnClickListener {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            if (!pm.isIgnoringBatteryOptimizations(packageName)) {
                startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:$packageName")))
            }
        }
        findViewById<Button>(R.id.btnUnlockUninstall).setOnClickListener {
            val savedPin = prefs.getString("master_pin", "")
            val input = EditText(this)
            AlertDialog.Builder(this).setTitle("Enter Master PIN").setView(input)
                .setPositiveButton("Unlock") { _, _ ->
                    if (input.text.toString() == savedPin) {
                        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
                        dpm.removeActiveAdmin(ComponentName(this, AdminLockReceiver::class.java))
                        Toast.makeText(this, "Unlocked!", Toast.LENGTH_SHORT).show()
                    }
                }.setNegativeButton("Cancel", null).show()
        }
    }
}
