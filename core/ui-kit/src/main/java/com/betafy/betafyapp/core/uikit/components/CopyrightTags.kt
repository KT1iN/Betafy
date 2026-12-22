package com.betafy.betafyapp.core.uikit.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.betafy.betafyapp.core.uikit.theme.BetafySpacing

@Composable
fun CopyrightChip(type: String, selected: Boolean = true, onClick: (() -> Unit)? = null) {
    val colors = MaterialTheme.colorScheme
    val label = type.replaceFirstChar { it.uppercase() }
    if (onClick == null) {
        Surface(
            shape = CircleShape,
            color = colors.secondaryContainer,
            contentColor = colors.onSecondaryContainer
        ) {
            Row(
                modifier = Modifier.padding(start = 12.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label, style = MaterialTheme.typography.labelLarge)
                CopyrightHelpButton(compact = true)
            }
        }
    } else {
        FilterChip(
            selected = selected,
            onClick = onClick,
            label = { Text(label) },
            trailingIcon = { CopyrightHelpButton(compact = true) },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = colors.secondaryContainer,
                selectedLabelColor = colors.onSecondaryContainer
            )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CopyrightTags(types: Collection<String>) {
    if (types.isEmpty()) return
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs),
        verticalArrangement = Arrangement.spacedBy(BetafySpacing.xs),
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        types.forEach { CopyrightChip(it) }
    }
}
