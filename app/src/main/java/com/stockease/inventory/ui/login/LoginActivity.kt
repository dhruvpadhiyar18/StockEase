package com.stockease.inventory.ui.login

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import com.stockease.inventory.databinding.ActivityLoginBinding
import com.stockease.inventory.ui.dashboard.DashboardActivity
import com.stockease.inventory.viewmodel.LoginViewModel

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel.loginResult.observe(this, Observer {
            val loginSuccessful = it ?: return@Observer
            if (loginSuccessful) {
                handleTrialPeriod()
                val intent = Intent(this, DashboardActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Invalid phone number or password", Toast.LENGTH_SHORT).show()
            }
        })

        binding.loginButton.setOnClickListener {
            val phoneNumber = binding.loginPhone.text.toString()
            val password = binding.loginPassword.text.toString()
            viewModel.login(phoneNumber, password)
        }
    }

    private fun handleTrialPeriod() {
        val prefs = getSharedPreferences("TRIAL_PREFS", Context.MODE_PRIVATE)
        val trialStartDate = prefs.getLong("TRIAL_START_DATE", 0L)

        if (trialStartDate == 0L) {
            // It's the first time, so save the start date of the trial.
            prefs.edit().putLong("TRIAL_START_DATE", System.currentTimeMillis()).apply()
        }
    }
}
