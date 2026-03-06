package com.example.dailyplannerapp

import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.io.Serializable
import java.text.SimpleDateFormat
import java.util.*

class PlanActivity : AppCompatActivity() {

    private lateinit var planTitleInput: EditText
    private lateinit var planDescriptionInput: EditText
    private lateinit var planExecutionTimeInput: EditText
    private lateinit var savePlanButton: Button
    private lateinit var bottomNav: BottomNavigationView
    private var selectedCalendar = Calendar.getInstance()
    private var allPlans: List<Plan> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_plan)

        planTitleInput = findViewById(R.id.planTitleInput)
        planDescriptionInput = findViewById(R.id.planDescriptionInput)
        planExecutionTimeInput = findViewById(R.id.planExecutionTimeInput)
        savePlanButton = findViewById(R.id.savePlanButton)
        bottomNav = findViewById(R.id.bottom_navigation)

        @Suppress("UNCHECKED_CAST")
        allPlans = intent.getSerializableExtra("PLANS_LIST") as? List<Plan> ?: emptyList()

        planExecutionTimeInput.isFocusable = false
        planExecutionTimeInput.isClickable = true
        planExecutionTimeInput.setOnClickListener {
            showDateTimePicker()
        }

        savePlanButton.setOnClickListener {
            val title = planTitleInput.text.toString()
            val description = planDescriptionInput.text.toString()
            val executionTime = planExecutionTimeInput.text.toString()

            if (title.isEmpty() || executionTime.isEmpty()) {
                Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show()
            } else {
                val currentTime = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date())
                
                val plan = Plan(
                    title = title,
                    description = description,
                    executionTime = executionTime,
                    creationTime = currentTime
                )

                val resultIntent = Intent()
                resultIntent.putExtra("NEW_PLAN_OBJ", plan)
                setResult(Activity.RESULT_OK, resultIntent)
                finish()
            }
        }

        setupBottomNavigation()
    }

    private fun showDateTimePicker() {
        val calendar = Calendar.getInstance()
        DatePickerDialog(this, { _, year, month, dayOfMonth ->
            selectedCalendar.set(Calendar.YEAR, year)
            selectedCalendar.set(Calendar.MONTH, month)
            selectedCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)

            TimePickerDialog(this, { _, hourOfDay, minute ->
                selectedCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                selectedCalendar.set(Calendar.MINUTE, minute)

                val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
                planExecutionTimeInput.setText(sdf.format(selectedCalendar.time))
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show()

        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun setupBottomNavigation() {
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
