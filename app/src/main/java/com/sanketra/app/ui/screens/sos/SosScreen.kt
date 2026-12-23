package com.sanketra.app.ui.screens.sos

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SosScreen(onNavigateBack: () -> Unit, viewModel: SosViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.captureLocation()
    }
    SosContent(
        state = state,
        onStart = viewModel::startCountdown,
        onCancel = viewModel::cancelCountdown,
        onReset = viewModel::reset,
        onGetLocation = {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        },
        onRetryLocation = viewModel::captureLocation,
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SosContent(
    state: SosUiState,
    onStart: () -> Unit,
    onCancel: () -> Unit,
    onReset: () -> Unit,
    onGetLocation: () -> Unit,
    onRetryLocation: () -> Unit,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Emergency SOS") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Icon(
                Icons.Rounded.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.height(44.dp)
            )
            Spacer(Modifier.height(18.dp))
            Text(
                text = when (state.stage) {
                    SosStage.IDLE -> "Manual emergency trigger"
                    SosStage.COUNTDOWN -> "SOS in ${state.secondsRemaining}"
                    SosStage.TRIGGERED -> "Demo countdown completed"
                },
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = when (state.stage) {
                    SosStage.IDLE -> "Tap START SOS to begin a 5-second countdown. You can cancel before it completes."
                    SosStage.COUNTDOWN -> "If this was accidental, cancel now. No message is sent during this countdown."
                    SosStage.TRIGGERED -> "Local demonstration only. No emergency alert is sent and no trusted contact is notified."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            when (state.stage) {
                SosStage.IDLE -> Button(
                    onClick = onStart,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("START SOS", style = MaterialTheme.typography.titleMedium) }
                SosStage.COUNTDOWN -> Button(
                    onClick = onCancel,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) { Text("CANCEL SOS", style = MaterialTheme.typography.titleMedium) }
                SosStage.TRIGGERED -> Button(
                    onClick = onReset,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) { Text("RESET DEMO", style = MaterialTheme.typography.titleMedium) }
            }
            Spacer(Modifier.height(20.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Phone location", style = MaterialTheme.typography.titleMedium)
                    Text(
                        state.locationMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    if (state.latitude != null && state.longitude != null) {
                        Text(
                            "${state.latitude}, ${state.longitude}",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                        state.accuracyMeters?.let {
                            Text("Accuracy: +/- ${it.toInt()} m", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Button(
                        onClick = if (state.locationMessage.contains("permission denied", true) ||
                            state.locationMessage == "Location has not been requested"
                        ) onGetLocation else onRetryLocation,
                        enabled = !state.isLocating,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            when {
                                state.isLocating -> "GETTING LOCATION..."
                                state.latitude == null -> "GET PHONE LOCATION"
                                else -> "REFRESH LOCATION"
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("Local emergency history", style = MaterialTheme.typography.titleMedium)
            if (state.history.isEmpty()) {
                Text(
                    "No local SOS events recorded yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                state.history.take(5).forEach { event ->
                    Text(
                        text = "${event.formattedTime} - ${if (event.latitude != null && event.longitude != null) "Location saved" else "No location"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "SANKETRA prototype - Local demonstration only - Not an emergency service",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
