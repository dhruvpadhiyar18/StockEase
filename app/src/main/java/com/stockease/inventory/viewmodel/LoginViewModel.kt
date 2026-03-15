package com.stockease.inventory.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.stockease.inventory.data.database.AppDatabase
import com.stockease.inventory.data.model.User
import kotlinx.coroutines.launch
import java.security.MessageDigest

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val userDao = AppDatabase.getInstance(application).userDao()

    // LiveData to hold the login result. true for success, false for failure.
    private val _loginResult = MutableLiveData<Boolean>()
    val loginResult: LiveData<Boolean> = _loginResult

    /**
     * Attempts to log in a user with the given credentials.
     * This function now also handles the creation of a default user.
     */
    fun login(phoneNumber: String, password: String) {
        // Run the database query on a background thread.
        viewModelScope.launch {
            try {
                // --- FIX FOR RACE CONDITION --- 
                // Ensure the default user exists before attempting to log in.
                ensureDefaultUserExists()

                val user = userDao.getUserByPhoneNumber(phoneNumber)
                if (user != null && user.passwordHash == hashPassword(password)) {
                    _loginResult.postValue(true) // Login success
                } else {
                    _loginResult.postValue(false) // Login failed
                }
            } catch (e: Exception) {
                Log.e("LoginViewModel", "Error during login", e)
                _loginResult.postValue(false) // Post failure on any error
            }
        }
    }

    /**
     * Checks for the default user and creates it if it doesn't exist.
     * This is a suspend function to ensure it completes before moving on.
     */
    private suspend fun ensureDefaultUserExists() {
        val user = userDao.getUserByPhoneNumber("1234567890")
        if (user == null) {
            val defaultUser = User(
                phoneNumber = "1234567890",
                passwordHash = hashPassword("password")
            )
            userDao.insertUser(defaultUser)
        }
    }

    /**
     * Hashes a password using SHA-256 for secure storage.
     */
    private fun hashPassword(password: String): String {
        val bytes = password.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return digest.fold("") { str, it -> str + "%02x".format(it) }
    }
}