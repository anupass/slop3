package com.anupass.slop3.service

import android.content.Context
import android.util.Log
import com.anupass.slop3.db.AppDatabase
import com.anupass.slop3.db.entity.Settings
import com.anupass.slop3.db.entity.Statistics
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Provides the core filtering logic used by [InstagramA11yService].
 * Reads settings from Room and updates statistics.
 */
class ContentFilterService(context: Context) {

    private val db = AppDatabase.getInstance(context)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        private const val TAG = "ContentFilterService"
    }

    val settings: StateFlow<Settings> = db.settingsDao().observe()
        .map { it ?: Settings() }
        .stateIn(scope, SharingStarted.Eagerly, Settings())

    /** Returns true if the Reels feed should be blocked. */
    fun shouldBlockReelsFeed(): Boolean = settings.value.blockReels

    /** Returns true if the Explore page should be intercepted. */
    fun shouldFilterExplore(): Boolean = settings.value.filterExplore

    /** Returns true if swiping to the next Reel should be blocked. */
    fun shouldDisableReelScroll(): Boolean = settings.value.disableReelScroll

    fun onReelBlocked() {
        incrementStat { copy(reelsBlocked = reelsBlocked + 1) }
        Log.d(TAG, "Reel blocked")
    }

    fun onExploreIntercepted() {
        incrementStat { copy(exploreIntercepted = exploreIntercepted + 1) }
        Log.d(TAG, "Explore intercepted")
    }

    fun onScrollPrevented() {
        incrementStat { copy(scrollPrevented = scrollPrevented + 1) }
        Log.d(TAG, "Scroll prevented")
    }

    private fun incrementStat(transform: Statistics.() -> Statistics) {
        scope.launch {
            val current = db.statisticsDao().get() ?: Statistics()
            db.statisticsDao().upsert(current.transform())
        }
    }
}
