package com.sanketra.app.ui.screens.sos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sanketra.app.SanketraApplication
import com.sanketra.app.data.location.LocationResult
import com.sanketra.app.data.location.PhoneLocationRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SosViewModel(application: Application) : AndroidViewModel(application) {
    private val historyRepository = (application as SanketraApplication).emergencyHistoryRepository
    private val _uiState = MutableStateFlow(SosUiState())
    val uiState: StateFlow<SosUiState> = _uiState.asStateFlow()
    private var countdownJob: Job? = null
    private var historyReady = false

    init {
        viewModelScope.launch {
            try {
                historyRepository.migrateLegacyIfNeeded()
                historyReady = true
                _uiState.value = _uiState.value.copy(isHistoryReady = true)
                historyRepository.observeEvents().collect { events ->
                    _uiState.value = _uiState.value.copy(history = events)
                }
            } catch (error: Exception) {
                _uiState.value = _uiState.value.copy(
                    historyError = error.localizedMessage ?: "Local history could not be opened. No event was written."
                )
            }
        }
    }

    fun startCountdown() {
        if (!historyReady || !SosCountdownRules.canStart(_uiState.value.stage)) return
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            var secondsRemaining = 5
            while (secondsRemaining > 0) {
                _uiState.value = _uiState.value.copy(
                    stage = SosStage.COUNTDOWN,
                    secondsRemaining = secondsRemaining
                )
                delay(1_000)
                secondsRemaining = SosCountdownRules.tick(secondsRemaining)
            }
            val current = _uiState.value
            val hasFreshLocation = SosCountdownRules.hasFreshLocation(
                current.locationCapturedAtMillis,
                System.currentTimeMillis()
            )
            try {
                historyRepository.addEvent(
                    if (hasFreshLocation) current.latitude else null,
                    if (hasFreshLocation) current.longitude else null,
                    if (hasFreshLocation) current.locationCapturedAtMillis else null,
                    if (hasFreshLocation) current.accuracyMeters else null
                )
                _uiState.value = current.copy(stage = SosStage.TRIGGERED, secondsRemaining = 0)
            } catch (error: Exception) {
                _uiState.value = current.copy(
                    stage = SosStage.IDLE,
                    secondsRemaining = 5,
                    historyError = error.localizedMessage ?: "SOS event could not be saved locally."
                )
            }
        }
    }

    fun cancelCountdown() {
        countdownJob?.cancel()
        countdownJob = null
        if (_uiState.value.stage == SosStage.COUNTDOWN) {
            _uiState.value = SosCountdownRules.cancel(_uiState.value)
        }
    }

    fun onScreenStopped() = cancelCountdown()

    fun onLocationPermissionDenied() {
        _uiState.value = _uiState.value.copy(locationMessage = "Location permission denied. Open app settings to allow location.")
    }

    fun captureLocation() {
        if (_uiState.value.isLocating) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLocating = true,
                locationMessage = "Getting phone location..."
            )
            val result = PhoneLocationRepository(getApplication()).getCurrentLocation()
            _uiState.value = when (result) {
                is LocationResult.Success -> _uiState.value.copy(
                    isLocating = false,
                    latitude = result.latitude,
                    longitude = result.longitude,
                    accuracyMeters = result.accuracyMeters,
                    locationCapturedAtMillis = result.measuredAtMillis,
                    locationMessage = "Location captured from this phone"
                )
                LocationResult.PermissionDenied -> _uiState.value.copy(
                    isLocating = false,
                    locationMessage = "Location permission denied. Grant it in app settings if the prompt no longer appears."
                )
                LocationResult.GpsDisabled -> _uiState.value.copy(
                    isLocating = false,
                    locationMessage = "Location is turned off. Enable GPS/location services and retry."
                )
                LocationResult.TimedOut -> _uiState.value.copy(
                    isLocating = false,
                    locationMessage = "No recent fix with accuracy of 100 m or better was available within 20 seconds."
                )
                is LocationResult.Failure -> _uiState.value.copy(
                    isLocating = false,
                    locationMessage = result.message
                )
            }
        }
    }

    fun reset() = cancelCountdown()

    override fun onCleared() {
        countdownJob?.cancel()
        super.onCleared()
    }
}
