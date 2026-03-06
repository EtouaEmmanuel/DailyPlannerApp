package com.example.dailyplannerapp

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.io.Serializable
import java.text.SimpleDateFormat
import java.util.*

class AnalyticsActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView
    private var allPlans: List<Plan> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_analytics)

        val totalPlansText = findViewById<TextView>(R.id.totalPlansText)
        val createdTodayText = findViewById<TextView>(R.id.createdTodayText)
        val scheduledTodayText = findViewById<TextView>(R.id.scheduledTodayText)
        bottomNav = findViewById(R.id.bottom_navigation)

        @Suppress("UNCHECKED_CAST")
        allPlans = intent.getSerializableExtra("PLANS_LIST") as? List<Plan> ?: emptyList()

        val todayStr = SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date())

        val totalPlans = allPlans.size
        val createdToday = allPlans.count { it.creationTime.startsWith(todayStr) }
        val scheduledToday = allPlans.count { it.executionTime.startsWith(todayStr) }

        totalPlansText.text = totalPlans.toString()
        createdTodayText.text = createdToday.toString()
        scheduledTodayText.text = scheduledToday.toString()

        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        bottomNav.selectedItemId = R.id.nav_analytics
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
                R.id.nav_analytics -> true
                R.id.nav_settings -> {
                    val intent = Intent(this, SettingsActivity::class.java)
                    intent.putExtra("PLANS_LIST", allPlans as Serializable)
                    startActivity(intent)
                    finish()
                    true
                }
                else -> false
            }
        }
    }
}
