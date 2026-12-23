package com.sanketra.app.ui.screens.sos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sanketra.app.data.history.EmergencyHistoryRepository
import com.sanketra.app.data.location.LocationResult
import com.sanketra.app.data.location.PhoneLocationRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SosViewModel(application: Application) : AndroidViewModel(application) {
    private val historyRepository = EmergencyHistoryRepository(application)
    private val _uiState = MutableStateFlow(SosUiState(history = historyRepository.getEvents()))
    val uiState: StateFlow<SosUiState> = _uiState.asStateFlow()
    private var countdownJob: Job? = null

    fun startCountdown() {
        if (!SosCountdownRules.canStart(_uiState.value.stage)) return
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
            val events = historyRepository.addEvent(
                if (hasFreshLocation) current.latitude else null,
                if (hasFreshLocation) current.longitude else null
            )
            _uiState.value = current.copy(
                stage = SosStage.TRIGGERED,
                secondsRemaining = 0,
                history = events
            )
        }
    }

    fun cancelCountdown() {
        countdownJob?.cancel()
        countdownJob = null
        _uiState.value = SosCountdownRules.cancel(_uiState.value)
    }

    fun captureLocation() {
        if (_uiState.value.isLocating) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLocating = true,
                latitude = null,
                longitude = null,
                accuracyMeters = null,
                locationCapturedAtMillis = null,
                locationMessage = "Getting phone location..."
            )
            val result = PhoneLocationRepository(getApplication()).getCurrentLocation()
            _uiState.value = when (result) {
                is LocationResult.Success -> _uiState.value.copy(
                    isLocating = false,
                    latitude = result.latitude,
                    longitude = result.longitude,
                    accuracyMeters = result.accuracyMeters,
                    locationCapturedAtMillis = System.currentTimeMillis(),
                    locationMessage = "Location captured from this phone"
                )
                LocationResult.PermissionDenied -> _uiState.value.copy(
                    isLocating = false,
                    locationMessage = "Location permission denied. Allow location to continue."
                )
                LocationResult.GpsDisabled -> _uiState.value.copy(
                    isLocating = false,
                    locationMessage = "Location is turned off. Enable GPS/location services and retry."
                )
                LocationResult.TimedOut -> _uiState.value.copy(
                    isLocating = false,
                    locationMessage = "Could not get a location within 20 seconds. Move near a window and retry."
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
