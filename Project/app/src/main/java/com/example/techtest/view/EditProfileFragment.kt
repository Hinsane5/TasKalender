package com.example.techtest.view

import android.app.DatePickerDialog
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModelProvider
import com.example.techtest.R
import com.example.techtest.databinding.FragmentEditProfileBinding
import com.example.techtest.databinding.FragmentProfileBinding
import com.example.techtest.model.repository.ProfileRepository
import com.example.techtest.utils.ProfileViewModelFactory
import com.example.techtest.view_model.ProfileViewModel
import java.util.Calendar

class EditProfileFragment : Fragment() {

    private val viewModel: ProfileViewModel by lazy {
        val repository = ProfileRepository()
        val factory = ProfileViewModelFactory(repository)
        ViewModelProvider(requireActivity(), factory)[ProfileViewModel::class.java]
    }

    private lateinit var binding: FragmentEditProfileBinding


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentEditProfileBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.userProfile.observe(viewLifecycleOwner) { user ->
            binding.etEmail.setText(user.email)
            binding.etUsername.setText(user.username)
            binding.etPhoneNumber.setText(user.phone)
            binding.etDob.setText(user.dob)

            viewModel.setEmail(binding.etEmail.text.toString())
            viewModel.setUsername(binding.etUsername.text.toString())
            viewModel.setPhoneNumber(binding.etPhoneNumber.text.toString())
            viewModel.setDob(binding.etDob.text.toString())
            viewModel.setOldPassword(binding.etOldPassword.text.toString())
            viewModel.setNewPassword(binding.etNewPassword.text.toString())
            viewModel.setConfirmPassword(binding.etConfirmPassword.text.toString())

        }

        viewModel.selectedDate.observe(viewLifecycleOwner) {
            binding.etDob.setText(it)
            viewModel.setDob(it)
        }

        viewModel.usernameError.observe(viewLifecycleOwner) {
            binding.tilUsername.error = it
        }

        viewModel.phoneNumberError.observe(viewLifecycleOwner) {
            binding.tilPhoneNumber.error = it
        }

        viewModel.emailError.observe(viewLifecycleOwner) {
            binding.tilEmail.error = it
        }

        viewModel.dobError.observe(viewLifecycleOwner) {
            binding.tilDob.error = it
        }

        viewModel.confirmPasswordError.observe(viewLifecycleOwner) {
            binding.tilConfirmPassword.error = it
        }

        viewModel.oldPasswordError.observe(viewLifecycleOwner) {
            binding.tilOldPassword.error = it
        }

        binding.etDob.setOnClickListener {
            showDatePicker()
        }

        binding.btnEditProfile.setOnClickListener{
            viewModel.setEmail(binding.etEmail.text.toString())
            viewModel.setUsername(binding.etUsername.text.toString())
            viewModel.setPhoneNumber(binding.etPhoneNumber.text.toString())
            viewModel.setDob(binding.etDob.text.toString())


            viewModel.validateInputsForProfile {
                val profile = viewModel.userProfile.value?.copy(
                    email = viewModel.email.value.orEmpty(),
                    username = viewModel.username.value.orEmpty(),
                    phone = viewModel.phoneNumber.value.orEmpty(),
                    dob = viewModel.dob.value.orEmpty()
                )

                if (profile != null) {
                    viewModel.updateProfile(profile).observe(viewLifecycleOwner) { success ->
                        if (success) {
                            Toast.makeText(requireContext(), "Update Successfully", Toast.LENGTH_SHORT)
                                .show()
                            parentFragmentManager.beginTransaction()
                                .replace(R.id.frame_layout, ProfileFragment())
                                .addToBackStack(null)
                                .commit()
                        } else {
                            Toast.makeText(requireContext(), "Failed to update", Toast.LENGTH_SHORT)
                                .show()
                        }
                    }
                }
            }
        }

        binding.btnChangePassword.setOnClickListener{
            viewModel.setOldPassword(binding.etOldPassword.text.toString())
            viewModel.setNewPassword(binding.etNewPassword.text.toString())
            viewModel.setConfirmPassword(binding.etConfirmPassword.text.toString())

            viewModel.validateInputsForPassword {
                viewModel.updatePassword(
                    viewModel.oldPassword.value.orEmpty(),
                    viewModel.newPassword.value.orEmpty()
                ).observe(viewLifecycleOwner) { success ->
                    if (success) {
                        Toast.makeText(requireContext(), "Password changed", Toast.LENGTH_SHORT).show()
                        parentFragmentManager.beginTransaction()
                            .replace(R.id.frame_layout, ProfileFragment())
                            .addToBackStack(null)
                            .commit()
                    }
                }
            }
        }

        binding.ivBack.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.frame_layout, ProfileFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val dialog = DatePickerDialog(requireContext(), { _, selectedYear, selectedMonth, selectedDay ->
            viewModel.onDateSelected(selectedYear, selectedMonth, selectedDay)
        }, year, month, day)

        dialog.show()
    }

}