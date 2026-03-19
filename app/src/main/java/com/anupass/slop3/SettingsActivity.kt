package com.anupass.slop3

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.anupass.slop3.databinding.ActivitySettingsBinding
import com.anupass.slop3.db.AppDatabase
import com.anupass.slop3.db.entity.Settings
import com.anupass.slop3.db.entity.WhitelistEntry
import com.anupass.slop3.ui.WhitelistAdapter
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private val db by lazy { AppDatabase.getInstance(this) }
    private lateinit var whitelistAdapter: WhitelistAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupRecyclerView()
        setupClickListeners()
        observeSettings()
        observeWhitelist()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    // -------------------------------------------------------------------------
    // Setup
    // -------------------------------------------------------------------------

    private fun setupRecyclerView() {
        whitelistAdapter = WhitelistAdapter { entry ->
            removeFromWhitelist(entry)
        }
        binding.rvWhitelist.apply {
            adapter = whitelistAdapter
            layoutManager = LinearLayoutManager(this@SettingsActivity)
        }
    }

    private fun setupClickListeners() {
        binding.switchBlockReels.setOnCheckedChangeListener { _, isChecked ->
            saveSetting { copy(blockReels = isChecked) }
        }
        binding.switchFilterExplore.setOnCheckedChangeListener { _, isChecked ->
            saveSetting { copy(filterExplore = isChecked) }
        }
        binding.switchDisableScroll.setOnCheckedChangeListener { _, isChecked ->
            saveSetting { copy(disableReelScroll = isChecked) }
        }

        binding.btnAddWhitelist.setOnClickListener { addToWhitelist() }

        binding.etWhitelist.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addToWhitelist()
                true
            } else false
        }

        binding.btnClearStats.setOnClickListener {
            lifecycleScope.launch {
                db.statisticsDao().clear()
                Snackbar.make(binding.root, R.string.settings_stats_cleared, Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    // -------------------------------------------------------------------------
    // Observers
    // -------------------------------------------------------------------------

    private fun observeSettings() {
        lifecycleScope.launch {
            db.settingsDao().observe().collectLatest { settings ->
                val s = settings ?: Settings()
                binding.switchBlockReels.setOnCheckedChangeListener(null)
                binding.switchFilterExplore.setOnCheckedChangeListener(null)
                binding.switchDisableScroll.setOnCheckedChangeListener(null)

                binding.switchBlockReels.isChecked = s.blockReels
                binding.switchFilterExplore.isChecked = s.filterExplore
                binding.switchDisableScroll.isChecked = s.disableReelScroll

                binding.switchBlockReels.setOnCheckedChangeListener { _, checked ->
                    saveSetting { copy(blockReels = checked) }
                }
                binding.switchFilterExplore.setOnCheckedChangeListener { _, checked ->
                    saveSetting { copy(filterExplore = checked) }
                }
                binding.switchDisableScroll.setOnCheckedChangeListener { _, checked ->
                    saveSetting { copy(disableReelScroll = checked) }
                }
            }
        }
    }

    private fun observeWhitelist() {
        lifecycleScope.launch {
            db.whitelistDao().observeAll().collectLatest { entries ->
                whitelistAdapter.submitList(entries)
                binding.tvWhitelistEmpty.visibility =
                    if (entries.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private fun saveSetting(transform: Settings.() -> Settings) {
        lifecycleScope.launch {
            val current = db.settingsDao().get() ?: Settings()
            db.settingsDao().upsert(current.transform())
        }
    }

    private fun addToWhitelist() {
        val username = binding.etWhitelist.text?.toString()?.trim() ?: return
        if (username.isBlank()) return

        lifecycleScope.launch {
            val inserted = db.whitelistDao().insert(WhitelistEntry(username))
            binding.etWhitelist.text?.clear()
            val msgRes = if (inserted != -1L) {
                R.string.settings_whitelist_added
            } else {
                R.string.settings_whitelist_exists
            }
            Snackbar.make(binding.root, msgRes, Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun removeFromWhitelist(entry: WhitelistEntry) {
        lifecycleScope.launch {
            db.whitelistDao().delete(entry)
            Snackbar.make(binding.root, R.string.settings_whitelist_removed, Snackbar.LENGTH_SHORT).show()
        }
    }
}
