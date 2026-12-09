package com.betafy.feature.profile.presentation.profileEdit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import com.betafy.betafyapp.core.uikit.components.CopyrightHelpButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.betafy.betafyapp.core.uikit.theme.BetafySpacing
import com.betafy.feature.profile.domain.model.ProfileChoices

@Composable
fun CopyrightTypeSelector(selected: Set<String>, onToggle: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(BetafySpacing.xs)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "АВТОРСКОЕ ПРАВО",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            CopyrightHelpButton()
        }
        Text(
            text = "Можно выбрать один или оба варианта",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs),
            verticalArrangement = Arrangement.spacedBy(BetafySpacing.xs)
        ) {
            ProfileChoices.copyrightTypes.forEach { option ->
                FilterChip(
                    selected = option in selected,
                    onClick = { onToggle(option) },
                    label = { Text(option.replaceFirstChar { it.uppercase() }) }
                )
            }
        }
    }
}
