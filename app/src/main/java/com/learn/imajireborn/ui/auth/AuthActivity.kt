package com.learn.imajireborn.ui.auth

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.learn.imajireborn.R

class AuthActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth) // berisi NavHostFragment ke Login/Register
    }
}
