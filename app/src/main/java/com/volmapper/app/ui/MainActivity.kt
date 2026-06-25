package com.volmapper.app.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.volmapper.app.R
import com.volmapper.app.databinding.ActivityMainBinding
import com.volmapper.app.ui.dashboard.DashboardFragment
import com.volmapper.app.ui.settings.SettingsFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            showFragment(FRAG_DASHBOARD)
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> showFragment(FRAG_DASHBOARD)
                R.id.nav_settings -> showFragment(FRAG_SETTINGS)
            }
            true
        }
    }

    private fun showFragment(tag: String) {
        val existing = supportFragmentManager.findFragmentByTag(tag)
        if (existing != null && existing.isVisible) return

        supportFragmentManager.beginTransaction().apply {
            supportFragmentManager.fragments.forEach { hide(it) }
            if (existing != null) {
                show(existing)
            } else {
                val fragment = when (tag) {
                    FRAG_DASHBOARD -> DashboardFragment()
                    FRAG_SETTINGS -> SettingsFragment()
                    else -> return@apply
                }
                add(R.id.fragmentContainer, fragment, tag)
            }
            commit()
        }
    }

    private companion object {
        const val FRAG_DASHBOARD = "dashboard"
        const val FRAG_SETTINGS = "settings"
    }
}
