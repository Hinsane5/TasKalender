package com.example.techtest.view_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.techtest.model.data.UserProfile
import com.example.techtest.model.repository.ProfileRepository
import com.example.techtest.utils.Resource
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ProfileViewModel(private val repository: ProfileRepository): ViewModel() {
    val userProfile: LiveData<UserProfile> = repository.getUserProfile()

    val email = MutableLiveData<String>()
    val username = MutableLiveData<String>()
    val phoneNumber = MutableLiveData<String>()
    val dob = MutableLiveData<String>()
    val oldPassword = MutableLiveData<String>()
    val newPassword = MutableLiveData<String>()
    val confirmPassword = MutableLiveData<String>()

    val emailError = MutableLiveData<String?>()
    val oldPasswordError = MutableLiveData<String?>()
    val confirmPasswordError = MutableLiveData<String?>()
    val dobError = MutableLiveData<String?>()
    val usernameError = MutableLiveData<String?>()
    val phoneNumberError = MutableLiveData<String?>()

    private val _selectedDate = MutableLiveData<String>()
    val selectedDate: LiveData<String> get() = _selectedDate

    private val _logoutEvent = MutableLiveData<Boolean>()
    val logoutEvent: LiveData<Boolean> = _logoutEvent

    fun updateProfile(profile: UserProfile): LiveData<Boolean>{
        return repository.updatedProfile(profile)
    }

    fun updateEmail(newEmail: String): LiveData<Boolean> {
        return repository.updateEmail(newEmail)
    }

    fun updatePassword(oldPass: String, newPass: String): LiveData<Boolean> {
        return repository.updatePassword(oldPass, newPass)
    }

    fun onDateSelected(year: Int, month: Int, day: Int) {
        val calendar = Calendar.getInstance()
        calendar.set(year, month, day)

        val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        _selectedDate.value = formatter.format(calendar.time)
    }

    fun validateInputsForProfile(onSuccess: () -> Unit){
        var valid = true

        if (username.value.isNullOrBlank()) {
            usernameError.value = "Username must be fill"
            valid = false
        } else {
            usernameError.value = null
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.value.orEmpty()).matches()) {
            emailError.value = "Invalid email format"
            valid = false
        } else {
            emailError.value = null
        }

        if (phoneNumber.value.isNullOrBlank()) {
            phoneNumberError.value = "Must be fill"
            valid = false
        } else {
            phoneNumberError.value = null
        }

        if (dob.value.isNullOrEmpty()) {
            dobError.value = "Must be Fill"
            valid = false
        } else {
            dobError.value = null
        }

        if (valid) onSuccess()
    }

    fun validateInputsForPassword(onSuccess: () -> Unit){
        var valid = true

        if (newPassword.value != confirmPassword.value) {
            confirmPasswordError.value = "Password not match"
            valid = false
        } else {
            confirmPasswordError.value = null
        }

        if (!oldPassword.value.isNullOrBlank()) {
            repository.validateOldPassword(oldPassword.value!!) { isCorrect ->
                if (!isCorrect) {
                    oldPasswordError.value = "Wrong Password"
                } else {
                    oldPasswordError.postValue(null)
                    if (valid) onSuccess()
                }
            }
        } else {
            valid = false
        }

        if (valid) onSuccess()
    }

    fun logout() {
        repository.logout()
        _logoutEvent.value = true
    }

    fun checkLoginStatus(): Boolean {
        return repository.isUserLoggedIn()
    }

    fun setEmail(value: String) {
        email.value = value
    }

    fun setUsername(value: String) {
        username.value = value
    }

    fun setPhoneNumber(value: String) {
        phoneNumber.value = value
    }

    fun setDob(value: String) {
        dob.value = value
    }

    fun setOldPassword(value: String) {
        oldPassword.value = value
    }

    fun setNewPassword(value: String) {
        newPassword.value = value
    }

    fun setConfirmPassword(value: String) {
        confirmPassword.value = value
    }


}