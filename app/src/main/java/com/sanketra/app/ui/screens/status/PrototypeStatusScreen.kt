package com.sanketra.app.ui.screens.status

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sanketra.app.R
import com.sanketra.app.model.CapabilityItem
import com.sanketra.app.model.ImplementationStatus
import com.sanketra.app.ui.components.CapabilityStatusCard
import com.sanketra.app.ui.theme.SanketraTheme

/**
 * Stateful destination showing the first hardware prototype scope and planned features.
 */
@Composable
fun PrototypeStatusScreen(
    onNavigateBack: () -> Unit,
    viewModel: PrototypeStatusViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PrototypeStatusContent(
        uiState = uiState,
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrototypeStatusContent(
    uiState: PrototypeStatusUiState,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.prototype_details_title),
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.nav_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "First Hardware Prototype",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            items(
                items = uiState.hardwareItems,
                key = { it.title }
            ) { item ->
                CapabilityStatusCard(item = item)
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Planned (Not Yet Implemented)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }

            items(
                items = uiState.plannedItems,
                key = { it.title }
            ) { item ->
                CapabilityStatusCard(item = item)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PrototypeStatusScreenPreview() {
    SanketraTheme {
        PrototypeStatusContent(
            uiState = PrototypeStatusUiState(
                hardwareItems = listOf(
                    CapabilityItem(
                        title = "ESP32-C3 + MPU6050",
                        description = "Calibrated deterministic rule-based gesture detection target.",
                        status = ImplementationStatus.PROTOTYPE_SCOPE
                    )
                ),
                plannedItems = listOf(
                    CapabilityItem(
                        title = "BLE Wearable Connectivity",
                        description = "Planned for a later phase.",
                        status = ImplementationStatus.PLANNED
                    )
                )
            ),
            onNavigateBack = {}
        )
    }
}
