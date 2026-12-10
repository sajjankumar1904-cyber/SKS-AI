package com.sksai.assistant
import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class SksAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Privacy-first: no screen content is collected, stored, or uploaded.
    }
    override fun onInterrupt() {}
    fun goBack(): Boolean = performGlobalAction(GLOBAL_ACTION_BACK)
    fun goHome(): Boolean = performGlobalAction(GLOBAL_ACTION_HOME)
    companion object { @Volatile var instance: SksAccessibilityService? = null }
    override fun onServiceConnected() { super.onServiceConnected(); instance = this }
    override fun onDestroy() { if (instance === this) instance = null; super.onDestroy() }
}
