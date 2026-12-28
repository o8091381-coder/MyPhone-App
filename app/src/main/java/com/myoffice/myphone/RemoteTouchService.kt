package com.myoffice.myphone

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent

class RemoteTouchService : AccessibilityService() {
    companion object { var instance: RemoteTouchService? = null }
    override fun onServiceConnected() { super.onServiceConnected(); instance = this }
    fun performSwipe(x1: Float, y1: Float, x2: Float, y2: Float, dur: Long) {
        val m = resources.displayMetrics
        val p = Path().apply { moveTo(x1 * m.widthPixels, y1 * m.heightPixels); lineTo(x2 * m.widthPixels, y2 * m.heightPixels) }
        dispatchGesture(GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(p, 0, dur.coerceIn(40L, 1000L))).build(), null, null)
    }
    fun performGlobal(action: Int) { performGlobalAction(action) }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
}
