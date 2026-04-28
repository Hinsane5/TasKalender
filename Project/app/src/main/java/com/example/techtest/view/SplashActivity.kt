package com.example.techtest.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.techtest.model.repository.AuthRepository
import com.example.techtest.utils.LoginActivityViewModelFactory
import com.example.techtest.view_model.LoginActivityViewModel

class SplashActivity: ComponentActivity() {

    private val viewModel: LoginActivityViewModel by viewModels {
        LoginActivityViewModelFactory(AuthRepository())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel.checkLoginStatus()

        viewModel.isLoggedIn.observe(this) { isLoggedIn ->
            val intent = if (isLoggedIn) {
                Intent(this, MainActivity::class.java)
            } else {
                Intent(this, LoginActivity::class.java)
            }
            startActivity(intent)
            finish()
        }
    }

}