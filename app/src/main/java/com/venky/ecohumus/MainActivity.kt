package com.venky.ecohumus

import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.setupActionBarWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.venky.ecohumus.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var navController: NavController
    private lateinit var appBarConfiguration: AppBarConfiguration

    companion object {
        const val NAVIGATE_TO_NOTIFICATION = "NotificationFragment"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Set gradient background for the toolbar
        val gradientDrawable = resources.getDrawable(R.drawable.gradient_toolbar, theme)
        supportActionBar?.setBackgroundDrawable(gradientDrawable)

        val navView: BottomNavigationView = findViewById(R.id.bottom_navigation)
        navController = findNavController(R.id.nav_host_fragment)
        NavigationUI.setupWithNavController(navView, navController)

        appBarConfiguration = AppBarConfiguration(navController.graph)
        setupActionBarWithNavController(navController, appBarConfiguration) // Enable up navigation

        // Add destination change listener to hide/show bottom navigation and set titles
        navController.addOnDestinationChangedListener { _, destination, _ ->
            navView.visibility = if (destination.id in setOf(
                    R.id.moisture2, R.id.ph, R.id.tips2, R.id.temperature0,
                    R.id.notificationFragment, R.id.materials, R.id.gas
                )
            ) View.GONE else View.VISIBLE

            supportActionBar?.apply {
                setDisplayHomeAsUpEnabled(destination.id != R.id.home)
                title = getFragmentTitle(destination.id)
            }
        }

        // Listen for bottom navigation item clicks
        navView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    navController.navigate(R.id.home)
                    true
                }
                R.id.navigation_notifications -> {
                    // Directly navigate to NotificationsFragment when the notification icon is clicked
                    navController.navigate(R.id.notificationFragment)
                    true
                }
                else -> false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val navigateTo = intent.getStringExtra("navigateTo")
        if (navigateTo == NAVIGATE_TO_NOTIFICATION) {
            intent.removeExtra("navigateTo") // Clear to avoid repeated navigation
            navController.navigate(R.id.notificationFragment)
        }
    }

    private fun getFragmentTitle(destinationId: Int): String {
        return when (destinationId) {
            R.id.home -> "ECO HUMUS"
            R.id.moisture2 -> "Moisture"
            R.id.ph -> "pH Level"
            R.id.tips2 -> "Tips"
            R.id.temperature0 -> "Temperature"
            R.id.notificationFragment -> "Notifications"
            R.id.materials -> "Materials"
            R.id.gas -> "GASES"
            else -> "ECO HUMUS"
        }
    }
    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
