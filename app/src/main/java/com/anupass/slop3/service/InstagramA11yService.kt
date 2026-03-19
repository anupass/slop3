package com.anupass.slop3.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.graphics.PixelFormat
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.anupass.slop3.R
import com.anupass.slop3.monitor.InstagramMonitor
import com.anupass.slop3.monitor.InstagramMonitor.ScreenType

/**
 * Accessibility service that monitors Instagram and applies content filters:
 *
 *  1. Navigates back when the Reels feed is detected.
 *  2. Navigates back when the Explore page is detected.
 *  3. Shows a transparent overlay that intercepts scroll events when a Reel
 *     opened from a DM is visible.
 */
class InstagramA11yService : AccessibilityService() {

    companion object {
        private const val TAG = "InstagramA11yService"

        /** Exposed so other components can check whether the service is running. */
        @Volatile
        var isRunning = false
            private set
    }

    private lateinit var filterService: ContentFilterService
    private var windowManager: WindowManager? = null
    private var scrollOverlay: View? = null

    /** True while the user is inside a DM thread. */
    private var inDmThread = false

    // -------------------------------------------------------------------------
    // Lifecycle
    // -------------------------------------------------------------------------

    override fun onServiceConnected() {
        super.onServiceConnected()
        isRunning = true
        filterService = ContentFilterService(applicationContext)
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        Log.i(TAG, "Service connected")
    }

    override fun onUnbind(intent: Intent?): Boolean {
        isRunning = false
        removeScrollOverlay()
        Log.i(TAG, "Service unbound")
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        isRunning = false
        removeScrollOverlay()
        super.onDestroy()
    }

    // -------------------------------------------------------------------------
    // Event handling
    // -------------------------------------------------------------------------

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (event.packageName?.toString() != InstagramMonitor.INSTAGRAM_PACKAGE) return

        val root: AccessibilityNodeInfo = rootInActiveWindow ?: return

        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> handleWindowChange(root)

            AccessibilityEvent.TYPE_VIEW_SCROLLED -> handleScroll()

            else -> { /* ignore */ }
        }
    }

    override fun onInterrupt() {
        Log.w(TAG, "Service interrupted")
    }

    // -------------------------------------------------------------------------
    // Internal helpers
    // -------------------------------------------------------------------------

    private fun handleWindowChange(root: AccessibilityNodeInfo) {
        val screen = InstagramMonitor.detectScreen(root, inDmThread)

        when (screen) {
            ScreenType.REELS_FEED -> {
                if (filterService.shouldBlockReelsFeed()) {
                    Log.d(TAG, "Blocking Reels feed – pressing back")
                    filterService.onReelBlocked()
                    performGlobalAction(GLOBAL_ACTION_BACK)
                }
            }

            ScreenType.EXPLORE -> {
                if (filterService.shouldFilterExplore()) {
                    Log.d(TAG, "Intercepting Explore page – pressing back")
                    filterService.onExploreIntercepted()
                    performGlobalAction(GLOBAL_ACTION_BACK)
                }
            }

            ScreenType.DM_THREAD -> {
                inDmThread = true
                removeScrollOverlay()
            }

            ScreenType.REEL_FROM_DM -> {
                if (filterService.shouldDisableReelScroll()) {
                    showScrollOverlay()
                }
            }

            ScreenType.OTHER -> {
                // If we left a DM context, reset the flag
                if (inDmThread) {
                    inDmThread = false
                    removeScrollOverlay()
                }
            }
        }
    }

    private fun handleScroll() {
        if (scrollOverlay != null && filterService.shouldDisableReelScroll()) {
            filterService.onScrollPrevented()
            Log.d(TAG, "Scroll event intercepted via overlay")
        }
    }

    // -------------------------------------------------------------------------
    // Overlay management
    // -------------------------------------------------------------------------

    private fun showScrollOverlay() {
        if (scrollOverlay != null) return

        val wm = windowManager ?: return
        val overlay = LayoutInflater.from(this).inflate(R.layout.overlay_scroll_disabled, null)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        try {
            wm.addView(overlay, params)
            scrollOverlay = overlay
            Log.d(TAG, "Scroll overlay shown")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to add scroll overlay", e)
        }
    }

    private fun removeScrollOverlay() {
        scrollOverlay?.let {
            try {
                windowManager?.removeView(it)
            } catch (e: Exception) {
                Log.w(TAG, "Failed to remove scroll overlay", e)
            }
            scrollOverlay = null
            Log.d(TAG, "Scroll overlay removed")
        }
    }
}
