package com.stockease.inventory.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.stockease.inventory.data.model.BackupData
import com.stockease.inventory.data.repository.BackupRepository
import com.stockease.inventory.data.repository.ReportRepository
import com.stockease.inventory.data.repository.UndoRepository
import kotlinx.coroutines.launch

sealed class SettingsState {
    object Idle : SettingsState()
    object Loading : SettingsState()
    data class ExportBackupSuccess(val backupData: BackupData) : SettingsState()
    data class ExportCsvSuccess(val csvData: String) : SettingsState()
    object RestoreSuccess : SettingsState()
    object UndoSuccess : SettingsState()
    data class Error(val message: String) : SettingsState()
}

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val backupRepository = BackupRepository(application)
    private val undoRepository = UndoRepository(application)
    private val reportRepository = ReportRepository(application)
    private val _uiState = MutableLiveData<SettingsState>(SettingsState.Idle)
    val uiState: LiveData<SettingsState> = _uiState

    fun onExportBackupClicked() {
        _uiState.value = SettingsState.Loading
        viewModelScope.launch {
            try {
                val data = backupRepository.getBackupData()
                _uiState.postValue(SettingsState.ExportBackupSuccess(data))
            } catch (e: Exception) {
                _uiState.postValue(SettingsState.Error("Failed to create backup data."))
            }
        }
    }

    fun onRestoreClicked(backupJson: String) {
        _uiState.value = SettingsState.Loading
        viewModelScope.launch {
            try {
                backupRepository.restoreDataFromBackup(backupJson)
                _uiState.postValue(SettingsState.RestoreSuccess)
            } catch (e: Exception) {
                _uiState.postValue(SettingsState.Error(e.message ?: "Restore failed."))
            }
        }
    }

    fun onUndoLastSaleClicked() {
        _uiState.value = SettingsState.Loading
        viewModelScope.launch {
            val result = undoRepository.undoLastSale()
            result.onSuccess {
                _uiState.postValue(SettingsState.UndoSuccess)
            }.onFailure {
                _uiState.postValue(SettingsState.Error(it.message ?: "Failed to undo sale."))
            }
        }
    }

    fun onExportCsvClicked() {
        _uiState.value = SettingsState.Loading
        viewModelScope.launch {
            try {
                val csv = reportRepository.getSalesDataAsCsv()
                _uiState.postValue(SettingsState.ExportCsvSuccess(csv))
            } catch (e: Exception) {
                _uiState.postValue(SettingsState.Error("Failed to generate report."))
            }
        }
    }
    
    fun onOperationFinished() {
        _uiState.value = SettingsState.Idle
    }
}