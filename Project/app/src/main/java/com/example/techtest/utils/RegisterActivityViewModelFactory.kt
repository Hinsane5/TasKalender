package com.example.techtest.utils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.techtest.model.repository.AuthRepository
import com.example.techtest.view_model.RegisterActivityViewModel

class RegisterActivityViewModelFactory(private val repository: AuthRepository) : ViewModelProvider.Factory {
    override fun <T: ViewModel> create(modelClass: Class<T>): T{
        return RegisterActivityViewModel(repository) as T
    }

}