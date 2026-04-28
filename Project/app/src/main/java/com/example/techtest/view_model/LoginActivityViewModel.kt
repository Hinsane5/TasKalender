package com.example.techtest.view_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.techtest.model.repository.AuthRepository
import com.example.techtest.utils.Resource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

class LoginActivityViewModel(private val authRepository: AuthRepository): ViewModel() {
    private val _loginResult = MutableLiveData<Resource<FirebaseUser?>>()
    val loginResult: LiveData<Resource<FirebaseUser?>> get() = _loginResult

    private val _isLoggedIn = MutableLiveData<Boolean>()
    val isLoggedIn: LiveData<Boolean> get() = _isLoggedIn

    fun login(email: String, password: String){
        _loginResult.value = Resource.Loading
        authRepository.login(email, password).observeForever{
            _loginResult.value = it
        }
    }

    fun validateEmail(email: String): Boolean{
        if(email.isEmpty()){
            return false
        }
        return true
    }

    fun validatePassword(password: String): Boolean{
        if(password.isEmpty()){
            return false
        }

        return true
    }

    fun checkLoginStatus() {
        _isLoggedIn.value = authRepository.isUserLoggedIn()
    }
}

