package com.stockease.inventory.ui.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.stockease.inventory.databinding.ActivitySettingsBinding
import com.stockease.inventory.ui.login.LoginActivity
import com.stockease.inventory.utils.AppPreferences
import com.stockease.inventory.viewmodel.SettingsState
import com.stockease.inventory.viewmodel.SettingsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private val viewModel: SettingsViewModel by viewModels()
    private val gson = Gson()
    private var unlockCounter = 0

    private val exportBackupLauncher = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let {
            if (viewModel.uiState.value is SettingsState.ExportBackupSuccess) {
                val backupData = (viewModel.uiState.value as SettingsState.ExportBackupSuccess).backupData
                writeBackupToUri(it, gson.toJson(backupData))
            }
        }
        viewModel.onOperationFinished()
    }

    private val exportCsvLauncher = registerForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        uri?.let {
            if (viewModel.uiState.value is SettingsState.ExportCsvSuccess) {
                val csvData = (viewModel.uiState.value as SettingsState.ExportCsvSuccess).csvData
                writeCsvToUri(it, csvData)
            }
        }
        viewModel.onOperationFinished()
    }

    private val importLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { showRestoreConfirmationDialog(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupUnlockTrigger()
        setupLanguageSelection()
        setupClickListeners()
        observeViewModel()
        displayLastBackupDate()
    }

    private fun setupUnlockTrigger() {
        binding.toolbar.setOnClickListener {
            unlockCounter++
            if (unlockCounter >= 7) {
                showUnlockDialog()
                unlockCounter = 0
            }
        }
    }

    private fun showUnlockDialog() {
        val editText = EditText(this)
        AlertDialog.Builder(this)
            .setTitle("Enter Unlock Code")
            .setView(editText)
            .setPositiveButton("Unlock") { _, _ ->
                val code = editText.text.toString()
                // For demonstration, the code is hardcoded. In a real app, you might use a more secure method.
                if (code == "UNLOCK_PREMIUM_2024") {
                    val prefs = getSharedPreferences("TRIAL_PREFS", Context.MODE_PRIVATE)
                    prefs.edit().putBoolean("IS_PREMIUM", true).apply()
                    Toast.makeText(this, "Premium unlocked! App will restart.", Toast.LENGTH_LONG).show()
                    restartApp()
                } else {
                    Toast.makeText(this, "Invalid code", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun displayLastBackupDate() {
        val lastBackupTimestamp = AppPreferences.getLastBackupTimestamp(this)
        if (lastBackupTimestamp == 0L) {
            binding.lastBackupText.text = "Last backup: No backup taken yet"
        } else {
            val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            binding.lastBackupText.text = "Last backup: ${sdf.format(Date(lastBackupTimestamp))}"
        }
    }

    private fun setupLanguageSelection() {
        val currentLanguage = AppPreferences.getLanguage(this) ?: "en"
        if (currentLanguage == "gu") {
            binding.radioGujarati.isChecked = true
        } else {
            binding.radioEnglish.isChecked = true
        }

        binding.languageRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            val newLanguage = when (checkedId) {
                binding.radioGujarati.id -> "gu"
                else -> "en"
            }
            if (newLanguage != currentLanguage) {
                AppPreferences.setLanguage(this, newLanguage)
                restartApp()
            }
        }
    }

    private fun setupClickListeners() {
        binding.exportButton.setOnClickListener { viewModel.onExportBackupClicked() }
        binding.importButton.setOnClickListener { importLauncher.launch("application/json") }
        binding.undoSaleButton.setOnClickListener { showUndoConfirmationDialog() }
        binding.exportCsvButton.setOnClickListener { viewModel.onExportCsvClicked() }
    }

    private fun observeViewModel() {
        viewModel.uiState.observe(this) { state ->
            val isLoading = state is SettingsState.Loading
            binding.importButton.isEnabled = !isLoading
            binding.exportButton.isEnabled = !isLoading
            binding.undoSaleButton.isEnabled = !isLoading
            binding.exportCsvButton.isEnabled = !isLoading

            when (state) {
                is SettingsState.ExportBackupSuccess -> {
                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                    val fileName = "StockEase_Backup_${sdf.format(Date())}.json"
                    exportBackupLauncher.launch(fileName)
                }
                is SettingsState.ExportCsvSuccess -> {
                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                    val fileName = "StockEase_Sales_Report_${sdf.format(Date())}.csv"
                    exportCsvLauncher.launch(fileName)
                }
                is SettingsState.RestoreSuccess -> {
                    Toast.makeText(this, "Data restored. App will restart.", Toast.LENGTH_LONG).show()
                    restartApp()
                }
                is SettingsState.UndoSuccess -> {
                    Toast.makeText(this, "Last sale has been undone.", Toast.LENGTH_SHORT).show()
                    viewModel.onOperationFinished()
                }
                is SettingsState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                    viewModel.onOperationFinished()
                }
                else -> {}
            }
        }
    }

    private fun showUndoConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Undo Last Sale")
            .setMessage("This will delete the most recent sale and restore the stock. This action cannot be reversed. Continue?")
            .setPositiveButton("Undo") { _, _ -> viewModel.onUndoLastSaleClicked() }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showRestoreConfirmationDialog(uri: Uri) {
        AlertDialog.Builder(this)
            .setTitle("Restore Backup")
            .setMessage("Restoring will replace ALL current data. This cannot be undone. Continue?")
            .setPositiveButton("Restore") { _, _ ->
                try {
                    val json = readBackupFromUri(uri)
                    if (isBackupValid(json)) {
                        viewModel.onRestoreClicked(json)
                    } else {
                        Toast.makeText(this, "This backup is from a different installation and cannot be restored.", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Failed to read or validate backup file.", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun writeBackupToUri(uri: Uri, json: String) {
        try {
            val prefs = getSharedPreferences("TRIAL_PREFS", Context.MODE_PRIVATE)
            val trialStartDate = prefs.getLong("TRIAL_START_DATE", 0L)

            if (trialStartDate == 0L) {
                Toast.makeText(this, "Cannot create backup. Trial information is missing.", Toast.LENGTH_LONG).show()
                return
            }

            val jsonObject = JsonParser.parseString(json).asJsonObject
            jsonObject.addProperty("trial_start_date", trialStartDate)

            contentResolver.openOutputStream(uri)?.use { it.write(gson.toJson(jsonObject).toByteArray()) }
            Toast.makeText(this, "Backup saved successfully", Toast.LENGTH_SHORT).show()
            AppPreferences.saveLastBackupTimestamp(this)
            displayLastBackupDate()
        } catch (e: Exception) {
            Toast.makeText(this, "Failed to save backup.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun isBackupValid(json: String): Boolean {
        val prefs = getSharedPreferences("TRIAL_PREFS", Context.MODE_PRIVATE)
        val localTrialStartDate = prefs.getLong("TRIAL_START_DATE", 0L)

        if (localTrialStartDate == 0L) return false

        return try {
            val jsonObject = JsonParser.parseString(json).asJsonObject
            val backupTrialStartDate = jsonObject.get("trial_start_date")?.asLong
            localTrialStartDate == backupTrialStartDate
        } catch (e: Exception) {
            false
        }
    }

    private fun writeCsvToUri(uri: Uri, csv: String) {
        try {
            contentResolver.openOutputStream(uri)?.use { it.write(csv.toByteArray()) }
            Toast.makeText(this, "Report exported successfully", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Failed to export report.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun readBackupFromUri(uri: Uri): String {
        return contentResolver.openInputStream(uri)?.bufferedReader().use {
            it?.readText() ?: throw IllegalStateException("Cannot read file")
        }
    }

    private fun restartApp() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
        finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
