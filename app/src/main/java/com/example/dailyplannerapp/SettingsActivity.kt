package com.example.dailyplannerapp

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.switchmaterial.SwitchMaterial
import java.io.Serializable

class SettingsActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView
    private var allPlans: List<Plan> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val darkModeSwitch = findViewById<SwitchMaterial>(R.id.darkModeSwitch)
        val themeStatusText = findViewById<TextView>(R.id.themeStatusText)
        val clearDataLayout = findViewById<LinearLayout>(R.id.clearDataLayout)
        val logoutLayout = findViewById<LinearLayout>(R.id.logoutLayout)
        bottomNav = findViewById(R.id.bottom_navigation)

        @Suppress("UNCHECKED_CAST")
        allPlans = intent.getSerializableExtra("PLANS_LIST") as? List<Plan> ?: emptyList()

        // Initial Theme State
        val isDarkMode = AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES
        darkModeSwitch.isChecked = isDarkMode
        themeStatusText.text = if (isDarkMode) "Dark Mode" else "Light Mode"

        darkModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                themeStatusText.text = "Dark Mode"
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                themeStatusText.text = "Light Mode"
            }
        }

        clearDataLayout.setOnClickListener {
            val resultIntent = Intent()
            resultIntent.putExtra("CLEAR_ALL_PLANS", true)
            setResult(Activity.RESULT_OK, resultIntent)
            Toast.makeText(this, "All plans have been cleared", Toast.LENGTH_SHORT).show()
        }

        logoutLayout.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        bottomNav.selectedItemId = R.id.nav_settings
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    finish()
                    true
                }
                R.id.nav_calendar -> {
                    val intent = Intent(this, CalendarActivity::class.java)
                    intent.putExtra("PLANS_LIST", allPlans as Serializable)
                    startActivity(intent)
                    finish()
                    true
                }
                R.id.nav_analytics -> {
                    val intent = Intent(this, AnalyticsActivity::class.java)
                    intent.putExtra("PLANS_LIST", allPlans as Serializable)
                    startActivity(intent)
                    finish()
                    true
                }
                R.id.nav_settings -> true
                else -> false
            }
        }
    }
}
