package com.learn.imajireborn

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.learn.imajireborn.notif.AlarmScheduler

class MainActivity : AppCompatActivity() {

    private var backPressedOnce = false

    override fun onBackPressed() {
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val currentDestinationId = navHostFragment.navController.currentDestination?.id

        val mainFragments = listOf(
            R.id.homeFragment,
            R.id.notificationsFragment,
            R.id.galleryFragment,
            R.id.profileFragment
        )

        if (currentDestinationId in mainFragments) {
            if (backPressedOnce) {
                finishAffinity()
            } else {
                backPressedOnce = true
                Toast.makeText(this, "Tekan sekali lagi untuk keluar", Toast.LENGTH_SHORT).show()
                Handler(Looper.getMainLooper()).postDelayed({
                    backPressedOnce = false
                }, 2000)
            }
        } else {
            super.onBackPressed()
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        val bottomNav: BottomNavigationView = findViewById(R.id.bottom_navigation)

        // Ambil role dari SharedPreferences
        val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
        val role = prefs.getString("role", "pengguna")

        // Setup bottom nav hanya untuk user biasa
        if (role == "admin") {
            bottomNav.visibility = View.GONE
        } else {
            bottomNav.setupWithNavController(navController)
        }

        // Kontrol visibilitas bottom nav saat fragment berubah
        navController.addOnDestinationChangedListener { _, destination, _ ->
            bottomNav.visibility = when {
                role == "admin" -> View.GONE
                destination.id in listOf(
                    R.id.cameraFragment,
                    R.id.guideFragment,
                    R.id.loginFragment,
                    R.id.registerFragment
                ) -> View.GONE
                else -> View.VISIBLE
            }
        }

        // Arahkan fragment berdasarkan intent dari SplashScreen
        intent.getStringExtra("navigate_to")?.let { destination ->
            when (destination) {
                "monitoring" -> navController.navigate(R.id.monitoringFragment)
                "home" -> navController.navigate(R.id.homeFragment)
            }
        }

        // Minta permission jika Android 13 ke atas
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
        }

        // Set alarm pengingat harian
        AlarmScheduler.scheduleDailyReminder(this)
    }
}
