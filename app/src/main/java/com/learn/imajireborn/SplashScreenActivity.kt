package com.learn.imajireborn

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.learn.imajireborn.fragments.MonitoringFragment
import com.learn.imajireborn.ui.auth.SessionManager
import com.learn.imajireborn.ui.auth.AuthActivity

class SplashScreenActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash_screen)

        Handler(Looper.getMainLooper()).postDelayed({
            val session = SessionManager(this)
            val userId = session.getUserId()
            val token = session.getAccessToken()
            val role = session.getRole()

            val intent = when {
                userId != null && token != null -> {
                    // Sudah login, arahkan ke MainActivity
                    Intent(this, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        putExtra("navigate_to", if (role == "admin") "monitoring" else "home")
                    }
                }
                else -> {
                    // Belum login, arahkan ke AuthActivity dengan bersih juga
                    Intent(this, AuthActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                }
            }

            startActivity(intent)
            finish()
        }, 2000)
    }
}
