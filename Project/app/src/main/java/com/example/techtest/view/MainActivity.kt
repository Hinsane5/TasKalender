package com.example.techtest.view

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.techtest.R
import com.example.techtest.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var mBinding : ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(mBinding.root)
        replaceFragment(HomeFragment())

        mBinding.buttomNavigationView.setOnItemSelectedListener{
            when (it.itemId){
                R.id.ic_home -> {
                    replaceFragment(HomeFragment())
                    true
                }
                R.id.ic_task -> {
                    replaceFragment(TaskFragment())
                    true
                }

                R.id.ic_money -> {
                    replaceFragment(TransactionFragment())
                    true
                }

                R.id.ic_document -> {
                    replaceFragment(FolderFragment())
                    true
                }

                R.id.ic_profile -> {
                    replaceFragment(ProfileFragment())
                    true
                }

                else -> false
            }
        }
    }

    private fun replaceFragment(fragment: Fragment){
        val fragmentManager = supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.replace(R.id.frame_layout, fragment)
        fragmentTransaction.commit()
    }

}