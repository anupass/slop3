package com.anupass.slop3.monitor

import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Analyses the Instagram accessibility tree to detect what screen is currently
 * visible and whether the user arrived there through a direct-message link.
 */
object InstagramMonitor {

    private const val TAG = "InstagramMonitor"
    const val INSTAGRAM_PACKAGE = "com.instagram.android"

    // Resource-id fragments used to identify screens inside Instagram.
    // These are best-effort heuristics that may need updating as Instagram evolves.
    private const val REELS_TAB_ID_FRAGMENT = "reels_tray"
    private const val EXPLORE_ID_FRAGMENT = "action_bar_search_results_text_view"
    private const val DM_THREAD_ID_FRAGMENT = "direct_thread"
    private const val REEL_VIEWER_ID_FRAGMENT = "reel_viewer"

    enum class ScreenType {
        REELS_FEED,
        EXPLORE,
        DM_THREAD,
        REEL_FROM_DM,
        OTHER
    }

    /**
     * Examines the given root node and returns the detected Instagram screen type.
     *
     * @param root The root [AccessibilityNodeInfo] of the current window.
     * @param fromDm   Whether the current view was opened from a DM thread.
     */
    fun detectScreen(root: AccessibilityNodeInfo?, fromDm: Boolean): ScreenType {
        if (root == null) return ScreenType.OTHER

        return when {
            hasNodeWithIdFragment(root, REELS_TAB_ID_FRAGMENT) && !fromDm -> {
                Log.d(TAG, "Detected: REELS_FEED")
                ScreenType.REELS_FEED
            }
            hasNodeWithIdFragment(root, EXPLORE_ID_FRAGMENT) -> {
                Log.d(TAG, "Detected: EXPLORE")
                ScreenType.EXPLORE
            }
            hasNodeWithIdFragment(root, DM_THREAD_ID_FRAGMENT) -> {
                Log.d(TAG, "Detected: DM_THREAD")
                ScreenType.DM_THREAD
            }
            hasNodeWithIdFragment(root, REEL_VIEWER_ID_FRAGMENT) && fromDm -> {
                Log.d(TAG, "Detected: REEL_FROM_DM")
                ScreenType.REEL_FROM_DM
            }
            hasNodeWithIdFragment(root, REEL_VIEWER_ID_FRAGMENT) && !fromDm -> {
                Log.d(TAG, "Detected: REELS_FEED (viewer)")
                ScreenType.REELS_FEED
            }
            else -> {
                Log.v(TAG, "Detected: OTHER")
                ScreenType.OTHER
            }
        }
    }

    /**
     * Returns true if any node in the tree has a viewId that contains [idFragment].
     */
    @Suppress("DEPRECATION") // getChild() is deprecated in API 33+ but still required for
    // API 29+ compatibility. The newer alternative (AccessibilityNodeInfo traversal callbacks)
    // is not available on minSdk 29.
    private fun hasNodeWithIdFragment(node: AccessibilityNodeInfo, idFragment: String): Boolean {
        val viewId = node.viewIdResourceName
        if (viewId != null && viewId.contains(idFragment)) return true

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = hasNodeWithIdFragment(child, idFragment)
            child.recycle()
            if (found) return true
        }
        return false
    }
}
