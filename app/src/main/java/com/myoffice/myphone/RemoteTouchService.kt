package com.myoffice.myphone

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent

class RemoteTouchService : AccessibilityService() {
    companion object { var instance: RemoteTouchService? = null }
    override fun onServiceConnected() { super.onServiceConnected(); instance = this }
    fun performTap(normX: Float, normY: Float) {
        val m = resources.displayMetrics
        val p = Path().apply { moveTo(normX * m.widthPixels, normY * m.heightPixels) }
        dispatchGesture(GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(p, 0, 50)).build(), null, null)
    }
    fun performGlobal(action: Int) { performGlobalAction(action) }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
}
