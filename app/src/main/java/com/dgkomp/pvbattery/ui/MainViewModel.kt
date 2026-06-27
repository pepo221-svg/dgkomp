package com.dgkomp.pvbattery.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dgkomp.pvbattery.data.AppSettings
import com.dgkomp.pvbattery.data.PvApiClient
import com.dgkomp.pvbattery.data.SettingsStore
import com.dgkomp.pvbattery.notification.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    val isLoading: Boolean = false,
    val batteryPercent: Int? = null,
    val message: String = "Skonfiguruj URL API, aby pobierać dane.",
    val apiUrl: String = "",
    val apiToken: String = "",
    val lowThreshold: String = "20",
    val highThreshold: String = "90"
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val settingsStore = SettingsStore(application)
    private val apiClient = PvApiClient()
    private val notificationHelper = NotificationHelper(application)

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        notificationHelper.ensureChannel()
        viewModelScope.launch {
            settingsStore.settingsFlow.collect { settings ->
                _uiState.update {
                    it.copy(
                        apiUrl = settings.apiUrl,
                        apiToken = settings.apiToken,
                        lowThreshold = settings.lowThreshold.toString(),
                        highThreshold = settings.highThreshold.toString()
                    )
                }
            }
        }
    }

    fun onApiUrlChange(value: String) {
        _uiState.update { it.copy(apiUrl = value) }
    }

    fun onApiTokenChange(value: String) {
        _uiState.update { it.copy(apiToken = value) }
    }

    fun onLowThresholdChange(value: String) {
        _uiState.update { it.copy(lowThreshold = value.filter { ch -> ch.isDigit() }) }
    }

    fun onHighThresholdChange(value: String) {
        _uiState.update { it.copy(highThreshold = value.filter { ch -> ch.isDigit() }) }
    }

    fun saveSettings() {
        viewModelScope.launch {
            val current = _uiState.value
            settingsStore.update(
                apiUrl = current.apiUrl,
                apiToken = current.apiToken,
                lowThreshold = current.lowThreshold.toIntOrNull() ?: 20,
                highThreshold = current.highThreshold.toIntOrNull() ?: 90
            )
            _uiState.update { it.copy(message = "Ustawienia zapisane.") }
        }
    }

    fun refreshNow() {
        viewModelScope.launch {
            val settings: AppSettings = settingsStore.settingsFlow.first()
            _uiState.update { it.copy(isLoading = true, message = "Pobieram dane...") }

            val result = apiClient.fetchBatteryStatus(settings.apiUrl, settings.apiToken)
            _uiState.update { state ->
                result.fold(
                    onSuccess = { status ->
                        val thresholdMessage = when {
                            status.percent <= settings.lowThreshold -> "Uwaga: niski poziom baterii."
                            status.percent >= settings.highThreshold -> "Bateria prawie pełna."
                            else -> "Poziom baterii w normie."
                        }
                        state.copy(
                            isLoading = false,
                            batteryPercent = status.percent,
                            message = "Stan baterii: ${status.percent}%. $thresholdMessage"
                        )
                    },
                    onFailure = { error ->
                        state.copy(
                            isLoading = false,
                            message = "Nie udało się pobrać danych: ${error.message}"
                        )
                    }
                )
            }
        }
    }
}
