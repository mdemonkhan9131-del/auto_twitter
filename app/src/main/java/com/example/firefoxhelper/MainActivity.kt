package com.example.firefoxhelper

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var btnOverlay: Button
    private lateinit var btnAccessibility: Button
    private lateinit var btnOpenFirefox: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        btnOverlay = findViewById(R.id.btnOverlayPermission)
        btnAccessibility = findViewById(R.id.btnAccessibilityPermission)
        btnOpenFirefox = findViewById(R.id.btnOpenFirefox)

        btnOverlay.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivity(intent)
            } else {
                Toast.makeText(this, "Display over other apps পারমিশন দেওয়া আছে!", Toast.LENGTH_SHORT).show()
            }
        }

        btnAccessibility.setOnClickListener {
            if (!isAccessibilityEnabled(this)) {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                Toast.makeText(this, "Firefox Browser Helper অন করে দিন", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, "Accessibility পারমিশন দেওয়া আছে!", Toast.LENGTH_SHORT).show()
            }
        }

        btnOpenFirefox.setOnClickListener {
            startFloatingService()
            moveTaskToBack(true)
        }
    }

    override fun onResume() {
        super.onResume()
        updatePermissionUI()
    }

    private fun updatePermissionUI() {
        val overlayGranted = Settings.canDrawOverlays(this)
        val accessibilityGranted = isAccessibilityEnabled(this)

        btnOverlay.isEnabled = !overlayGranted
        btnAccessibility.isEnabled = !accessibilityGranted

        if (overlayGranted && accessibilityGranted) {
            tvStatus.text = "সব পারমিশন দেওয়া হয়েছে! ফ্লোটিং লোগো চালু হচ্ছে..."
            btnOpenFirefox.isEnabled = true
            startFloatingService()
        } else {
            val missing = mutableListOf<String>()
            if (!overlayGranted) missing.add("Display over other apps")
            if (!accessibilityGranted) missing.add("Accessibility")
            tvStatus.text = "বাকি পারমিশন: ${missing.joinToString(", ")}"
            btnOpenFirefox.isEnabled = false
        }
    }

    private fun startFloatingService() {
        val intent = Intent(this, FloatingLogoService::class.java)
        startService(intent)
    }

    private fun isAccessibilityEnabled(context: Context): Boolean {
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val serviceName = "${context.packageName}/${MyAccessibilityService::class.java.name}"
        return enabledServices.contains(serviceName, ignoreCase = true)
    }
}
