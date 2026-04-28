package com.example.techtest.utils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.techtest.model.repository.ProfileRepository
import com.example.techtest.view_model.ProfileViewModel

class ProfileViewModelFactory(private val repository: ProfileRepository):ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if(modelClass.isAssignableFrom(ProfileViewModel::class.java)){
            @Suppress("UNCHECKED_CAST")
            return ProfileViewModel(repository) as T
        }

        throw IllegalArgumentException("unknown ViewModel Class")
    }
}