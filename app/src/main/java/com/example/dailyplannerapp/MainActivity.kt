package com.example.dailyplannerapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.io.*

class MainActivity : AppCompatActivity() {

    private lateinit var openPlanButton: Button
    private lateinit var taskList: ListView
    private lateinit var bottomNav: BottomNavigationView

    private lateinit var adapter: PlanAdapter
    private val plans = mutableListOf<Plan>()

    private val getPlanResult = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val data: Intent? = result.data
            val newPlan = data?.getSerializableExtra("NEW_PLAN_OBJ") as? Plan
            if (newPlan != null) {
                plans.add(newPlan)
                savePlans() // Local Storage: Save after adding
                adapter.notifyDataSetChanged()
            }
        }
    }

    private val getSettingsResult = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val data: Intent? = result.data
            if (data?.getBooleanExtra("CLEAR_ALL_PLANS", false) == true) {
                plans.clear()
                savePlans() // Local Storage: Save after clearing
                adapter.notifyDataSetChanged()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        loadPlans() // Local Storage: Load on start

        openPlanButton = findViewById(R.id.openPlanButton)
        taskList = findViewById(R.id.taskList)
        bottomNav = findViewById(R.id.bottom_navigation)

        adapter = PlanAdapter(this, plans) { position ->
            // Delete plan logic
            plans.removeAt(position)
            savePlans() // Local Storage: Save after deleting
            adapter.notifyDataSetChanged()
            Toast.makeText(this, "Plan deleted", Toast.LENGTH_SHORT).show()
        }
        taskList.adapter = adapter

        openPlanButton.setOnClickListener {
            val intent = Intent(this, PlanActivity::class.java)
            intent.putExtra("PLANS_LIST", plans as Serializable)
            getPlanResult.launch(intent)
        }

        setupBottomNavigation()
    }

    private fun savePlans() {
        try {
            val fileOutputStream = openFileOutput("plans.dat", Context.MODE_PRIVATE)
            val objectOutputStream = ObjectOutputStream(fileOutputStream)
            objectOutputStream.writeObject(ArrayList(plans)) // Convert to ArrayList for serialization safety
            objectOutputStream.close()
            fileOutputStream.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadPlans() {
        try {
            val fileInputStream = openFileInput("plans.dat")
            val objectInputStream = ObjectInputStream(fileInputStream)
            val loadedPlans = objectInputStream.readObject() as? List<Plan>
            if (loadedPlans != null) {
                plans.clear()
                plans.addAll(loadedPlans)
            }
            objectInputStream.close()
            fileInputStream.close()
        } catch (e: Exception) {
            // File might not exist on first run
        }
    }

    private fun setupBottomNavigation() {
        bottomNav.selectedItemId = R.id.nav_home
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_calendar -> {
                    val intent = Intent(this, CalendarActivity::class.java)
                    intent.putExtra("PLANS_LIST", plans as Serializable)
                    startActivity(intent)
                    false
                }
                R.id.nav_analytics -> {
                    val intent = Intent(this, AnalyticsActivity::class.java)
                    intent.putExtra("PLANS_LIST", plans as Serializable)
                    startActivity(intent)
                    false
                }
                R.id.nav_settings -> {
                    val intent = Intent(this, SettingsActivity::class.java)
                    intent.putExtra("PLANS_LIST", plans as Serializable)
                    getSettingsResult.launch(intent)
                    false
                }
                else -> false
            }
        }
    }
}
