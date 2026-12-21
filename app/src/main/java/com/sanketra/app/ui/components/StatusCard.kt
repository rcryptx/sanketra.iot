package com.sanketra.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sanketra.app.model.CapabilityItem
import com.sanketra.app.model.ImplementationStatus

/**
 * Displays a concise status badge matching a capability's real implementation stage.
 */
@Composable
fun StatusBadge(
    status: ImplementationStatus,
    modifier: Modifier = Modifier
) {
    val containerColor = when (status) {
        ImplementationStatus.FOUNDATION_READY -> MaterialTheme.colorScheme.primaryContainer
        ImplementationStatus.PROTOTYPE_SCOPE -> MaterialTheme.colorScheme.secondaryContainer
        ImplementationStatus.PLANNED -> MaterialTheme.colorScheme.tertiaryContainer
    }
    val contentColor = when (status) {
        ImplementationStatus.FOUNDATION_READY -> MaterialTheme.colorScheme.onPrimaryContainer
        ImplementationStatus.PROTOTYPE_SCOPE -> MaterialTheme.colorScheme.onSecondaryContainer
        ImplementationStatus.PLANNED -> MaterialTheme.colorScheme.onTertiaryContainer
    }
    val icon = when (status) {
        ImplementationStatus.FOUNDATION_READY -> Icons.Rounded.CheckCircle
        ImplementationStatus.PROTOTYPE_SCOPE,
        ImplementationStatus.PLANNED -> Icons.Rounded.Info
    }

    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(100.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = status.label,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor
            )
        }
    }
}

/**
 * Reusable bordered card for showing factual prototype or roadmap information.
 */
@Composable
fun CapabilityStatusCard(
    item: CapabilityItem,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            StatusBadge(status = item.status)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
