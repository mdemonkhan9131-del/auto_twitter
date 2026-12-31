package com.example.firefoxhelper

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.util.Log

class MyAccessibilityService : AccessibilityService() {

    companion object {
        var shouldWatchTwitter = false
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || !shouldWatchTwitter) return

        val packageName = event.packageName?.toString() ?: return
        if (packageName == "org.mozilla.firefox") {
            val rootNode = rootInActiveWindow ?: return
            Log.d("MyAccessibility", "Firefox ওপেন হয়েছে!")
        }
    }

    override fun onInterrupt() {
    }
}
