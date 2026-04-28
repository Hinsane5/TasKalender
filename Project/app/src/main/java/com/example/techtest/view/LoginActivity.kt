package com.example.techtest.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.techtest.model.repository.AuthRepository
import com.example.techtest.databinding.ActivityLoginBinding
import com.example.techtest.utils.LoginActivityViewModelFactory
import com.example.techtest.utils.Resource
import com.example.techtest.view_model.LoginActivityViewModel

class LoginActivity : AppCompatActivity() {
    private val viewModel: LoginActivityViewModel by viewModels {
            LoginActivityViewModelFactory(AuthRepository())
    }

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegister.setOnClickListener{
            val email = binding.etEmail.text.toString()
            val password = binding.etPassword.text.toString()

            val isEmailValid = viewModel.validateEmail(email)
            val isPasswordValid = viewModel.validatePassword(password)

            if(isEmailValid && isPasswordValid){
                viewModel.login(email, password)
            }

            else{
                Toast.makeText(this, "All field must be fill", Toast.LENGTH_SHORT).show()
            }

        }

        viewModel.loginResult.observe(this){ result ->
            when(result){
                is Resource.Loading -> {

                }

                is Resource.Success -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }

                is Resource.Error -> {
                    Toast.makeText(this, result.message ?: "Login gagal", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.tvRegister.setOnClickListener{
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }


}