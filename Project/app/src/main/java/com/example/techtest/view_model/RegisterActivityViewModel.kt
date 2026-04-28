package com.example.techtest.view_model

import android.util.Patterns
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.techtest.model.repository.AuthRepository
import com.example.techtest.utils.Resource
import com.google.firebase.auth.FirebaseUser
import java.text.SimpleDateFormat
import java.util.*

class RegisterActivityViewModel(private val authRepository: AuthRepository): ViewModel() {

    val emailError = MutableLiveData<String?>()
    val usernameError = MutableLiveData<String?>()
    val phoneNumberError = MutableLiveData<String?>()
    val passwordError = MutableLiveData<String?>()
    val confirmPasswordError = MutableLiveData<String?>()
    val confirmPasswordAndPasswordError = MutableLiveData<String?>()
    val dobError = MutableLiveData<String?>()

    private val _registerResult = MutableLiveData<Resource<FirebaseUser?>>()
    val registerResult: LiveData<Resource<FirebaseUser?>> get() = _registerResult

    private val _selectedDate = MutableLiveData<String>()
    val selectedDate: LiveData<String> get() = _selectedDate

    private val _isDateValid = MutableLiveData<Boolean>()

    init {
        val calendar = Calendar.getInstance()
        val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        _selectedDate.value = formatter.format(calendar.time)
    }


    fun register(email: String, password: String, username: String, phoneNumber: String, dob: String){
        _registerResult.value = Resource.Loading
        authRepository.register(email, password, phoneNumber, username, dob).observeForever(){
            _registerResult.value = it
        }
    }

    fun validateEmail(email: String): Boolean{
        if(email.isEmpty()){
            emailError.value = "Email is required"
        }

        else if(!Patterns.EMAIL_ADDRESS.matcher(email).matches()){
            emailError.value = "Invalid email format"
        }

        else{
            emailError.value = null
            return true
        }

        return false
    }

    fun validateUsername(username: String): Boolean{
        if(username.isEmpty()){
            usernameError.value = "Username is required"
        }

        else{
            usernameError.value = null
            return true
        }

        return false
    }

    fun validatePhoneNumber(phoneNumber: String): Boolean{
        if(phoneNumber.isEmpty()){
            phoneNumberError.value = "Phone number required"
        }

        else{
            phoneNumberError.value = null
            return true
        }

        return false
    }

    fun validatePassword(password: String): Boolean{
        if(password.isEmpty()){
            passwordError.value = "Password required"
        }

        else{
            passwordError.value = null
            return true
        }

        return false
    }

    fun validateConfirmPassword(confirmPassword: String): Boolean{
        if(confirmPassword.isEmpty()){
            confirmPasswordError.value = "Confirm password required"
        }

        else{
            confirmPasswordError.value = null
            return true
        }

        return false
    }

    fun validateConfirmAndPassword(password: String, confirmPassword: String): Boolean{
        if(password != confirmPassword){
            confirmPasswordAndPasswordError.value = "Confirm password does not matched"
        }

        else{
            confirmPasswordAndPasswordError.value = null
            return true
        }

        return false
    }

    fun validateDOB(): Boolean{
        val isValid = !(_selectedDate.value.isNullOrEmpty())
        _isDateValid.value = isValid

        if (!isValid) {
            dobError.value = "Must input DOB"
        } else {
            dobError.value = null
        }

        return isValid

    }

    fun onDateSelected(year: Int, month: Int, day: Int) {
        val calendar = Calendar.getInstance()
        calendar.set(year, month, day)

        val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        _selectedDate.value = formatter.format(calendar.time)
    }



}