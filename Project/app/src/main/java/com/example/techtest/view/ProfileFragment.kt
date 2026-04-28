package com.example.techtest.view

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import com.example.techtest.R
import com.example.techtest.databinding.FragmentProfileBinding
import com.example.techtest.model.repository.ProfileRepository
import com.example.techtest.utils.ProfileViewModelFactory
import com.example.techtest.view_model.ProfileViewModel


class ProfileFragment : Fragment() {

    private val viewModel: ProfileViewModel by lazy {
        val repository = ProfileRepository()
        val factory = ProfileViewModelFactory(repository)
        ViewModelProvider(requireActivity(), factory)[ProfileViewModel::class.java]
    }

    private lateinit var binding: FragmentProfileBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentProfileBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.userProfile.observe(viewLifecycleOwner) { user ->
            binding.tvName.text = user.username
            binding.tvEmail.text = user.email
            binding.tvPhoneNumber.text = user.phone
        }

        binding.ivEdit.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.frame_layout, EditProfileFragment())
                .addToBackStack(null)
                .commit()
        }

        binding.btnLogout.setOnClickListener {
            viewModel.logout()
        }

        viewModel.logoutEvent.observe(viewLifecycleOwner) { loggedOut ->
            if (loggedOut) {
                val intent = Intent(requireContext(), LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
        }

    }

}