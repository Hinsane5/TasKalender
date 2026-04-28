package com.example.techtest.view

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import com.example.techtest.model.repository.AuthRepository
import com.example.techtest.databinding.ActivitySignupBinding
import com.example.techtest.utils.RegisterActivityViewModelFactory
import com.example.techtest.utils.Resource
import com.example.techtest.view_model.RegisterActivityViewModel
import java.util.Calendar

class RegisterActivity : AppCompatActivity(){

    private lateinit var mBinding: ActivitySignupBinding
    private val viewModel: RegisterActivityViewModel by viewModels{
        RegisterActivityViewModelFactory(AuthRepository())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(mBinding.root)

        observerViewModel()
        setupListeners()

        mBinding.btnRegister.setOnClickListener{
            val email = mBinding.etEmail.text.toString()
            val password = mBinding.etPassword.text.toString()
            val confirmPassword = mBinding.etConfirmPassword.text.toString()
            val phoneNumber = mBinding.etPhone.text.toString()
            val username = mBinding.etUsername.text.toString()

            val isEmailValid = viewModel.validateEmail(email)
            val isUsernameValid = viewModel.validateUsername(username)
            val isPhoneValid = viewModel.validatePhoneNumber(phoneNumber)
            val isPasswordValid = viewModel.validatePassword(password)

            val isConfirmValid = viewModel.validateConfirmPassword(confirmPassword)

            val isMatch = if (isConfirmValid){
                viewModel.validateConfirmAndPassword(password, confirmPassword)
            }else{
                false
            }

            val isDobValid = viewModel.validateDOB()

            if (isEmailValid && isUsernameValid && isPhoneValid &&
                isPasswordValid && isConfirmValid && isMatch && isDobValid) {

                val dob = viewModel.selectedDate.value ?: ""
                viewModel.register(email, password, username, phoneNumber, dob)
            }
        }

        viewModel.registerResult.observe(this){result ->
            when(result){
                is Resource.Loading -> {

                }

                is Resource.Success -> {
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                }

                is Resource.Error -> {
                    Toast.makeText(this, result.message ?: "Error during registration", Toast.LENGTH_SHORT).show()
                }
            }
        }

        mBinding.tvLogin.setOnClickListener{
            startActivity(Intent(this, LoginActivity::class.java))
        }

        viewModel.selectedDate.observe(this, Observer { date ->
            mBinding.etDob.setText(date)
        })

        mBinding.etDob.setOnClickListener {
            showDatePicker()
        }
    }

    private fun observerViewModel(){
        viewModel.emailError.observe(this){ error ->
            mBinding.tilEmail.error = error
            mBinding.tilEmail.isErrorEnabled = error != null
        }

        viewModel.usernameError.observe(this){ error ->
            mBinding.tilUsername.error = error
            mBinding.tilUsername.isErrorEnabled = error != null
        }

        viewModel.passwordError.observe(this){error ->
            mBinding.tilPassword.error = error
            mBinding.tilPassword.isErrorEnabled = error != null
        }

        viewModel.confirmPasswordError.observe(this){error ->
            mBinding.tilConfirmPassword.error = error
            mBinding.tilConfirmPassword.isErrorEnabled = error != null
        }

        viewModel.phoneNumberError.observe(this){error ->
            mBinding.tilPhoneNumber.error = error
            mBinding.tilPhoneNumber.isErrorEnabled = error != null
        }

        viewModel.confirmPasswordAndPasswordError.observe(this){error ->
            mBinding.tilConfirmPassword.error = error
            mBinding.tilConfirmPassword.isErrorEnabled = error != null
        }

        viewModel.dobError.observe(this){error ->
            mBinding.tilDob.error = error
            mBinding.tilDob.isErrorEnabled = error != null
        }
    }

    private fun setupListeners(){
        mBinding.etEmail.setOnFocusChangeListener{ _, hasFocus ->
            if(!hasFocus){
                viewModel.validateEmail(mBinding.etEmail.text.toString())
            }
        }

        mBinding.etUsername.setOnFocusChangeListener{ _, hasFocus ->
            if(!hasFocus){
                viewModel.validateUsername(mBinding.etUsername.text.toString())
            }
        }

        mBinding.etPhone.setOnFocusChangeListener{_, hasFocus ->
            if(!hasFocus){
                viewModel.validatePhoneNumber(mBinding.etPhone.text.toString())
            }
        }

        mBinding.etPassword.setOnFocusChangeListener{_, hasFocus ->
            if(!hasFocus){
                viewModel.validatePassword(mBinding.etPassword.text.toString())
            }
        }

        mBinding.etConfirmPassword.setOnFocusChangeListener{_, hasFocus ->
            if(!hasFocus){
                if(viewModel.validateConfirmPassword(mBinding.etConfirmPassword.text.toString())){
                    viewModel.validateConfirmAndPassword(mBinding.etPassword.text.toString(), mBinding.etConfirmPassword.text.toString())
                }
            }
        }

        mBinding.etDob.setOnFocusChangeListener{_, hasFocus ->
            if(!hasFocus){
                viewModel.validateDOB()
            }
        }

    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val dialog = DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
            viewModel.onDateSelected(selectedYear, selectedMonth, selectedDay)
        }, year, month, day)

        dialog.show()
    }


}