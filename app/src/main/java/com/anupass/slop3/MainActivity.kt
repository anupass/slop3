package com.anupass.slop3

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.anupass.slop3.databinding.ActivityMainBinding
import com.anupass.slop3.db.AppDatabase
import com.anupass.slop3.db.entity.Settings as AppSettings
import com.anupass.slop3.service.InstagramA11yService
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val db by lazy { AppDatabase.getInstance(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        setupClickListeners()
        observeSettings()
        observeStatistics()
    }

    override fun onResume() {
        super.onResume()
        updateServiceStatusUi()
    }

    // -------------------------------------------------------------------------
    // Setup
    // -------------------------------------------------------------------------

    private fun setupClickListeners() {
        binding.btnEnableAccessibility.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        binding.switchBlockReels.setOnCheckedChangeListener { _, isChecked ->
            saveSettings { copy(blockReels = isChecked) }
        }

        binding.switchFilterExplore.setOnCheckedChangeListener { _, isChecked ->
            saveSettings { copy(filterExplore = isChecked) }
        }

        binding.switchDisableScroll.setOnCheckedChangeListener { _, isChecked ->
            saveSettings { copy(disableReelScroll = isChecked) }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            R.id.action_clear_stats -> {
                clearStats()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    // -------------------------------------------------------------------------
    // Observers
    // -------------------------------------------------------------------------

    private fun observeSettings() {
        lifecycleScope.launch {
            db.settingsDao().observe().collectLatest { settings ->
                val s = settings ?: AppSettings()
                // Update UI without triggering the listeners
                binding.switchBlockReels.setOnCheckedChangeListener(null)
                binding.switchFilterExplore.setOnCheckedChangeListener(null)
                binding.switchDisableScroll.setOnCheckedChangeListener(null)

                binding.switchBlockReels.isChecked = s.blockReels
                binding.switchFilterExplore.isChecked = s.filterExplore
                binding.switchDisableScroll.isChecked = s.disableReelScroll

                // Re-attach listeners after updating checked state
                binding.switchBlockReels.setOnCheckedChangeListener { _, checked ->
                    saveSettings { copy(blockReels = checked) }
                }
                binding.switchFilterExplore.setOnCheckedChangeListener { _, checked ->
                    saveSettings { copy(filterExplore = checked) }
                }
                binding.switchDisableScroll.setOnCheckedChangeListener { _, checked ->
                    saveSettings { copy(disableReelScroll = checked) }
                }
            }
        }
    }

    private fun observeStatistics() {
        lifecycleScope.launch {
            db.statisticsDao().observe().collectLatest { stats ->
                binding.tvReelsBlocked.text = (stats?.reelsBlocked ?: 0).toString()
                binding.tvExploreBlocked.text = (stats?.exploreIntercepted ?: 0).toString()
                binding.tvScrollPrevented.text = (stats?.scrollPrevented ?: 0).toString()
            }
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private fun updateServiceStatusUi() {
        val active = InstagramA11yService.isRunning
        binding.tvServiceStatus.text = if (active) {
            getString(R.string.service_status_active)
        } else {
            getString(R.string.service_status_inactive)
        }
        binding.btnEnableAccessibility.visibility =
            if (active) View.GONE else View.VISIBLE
    }

    private fun saveSettings(transform: AppSettings.() -> AppSettings) {
        lifecycleScope.launch {
            val current = db.settingsDao().get() ?: AppSettings()
            db.settingsDao().upsert(current.transform())
        }
    }

    private fun clearStats() {
        lifecycleScope.launch {
            db.statisticsDao().clear()
        }
    }
}
