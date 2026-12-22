package com.betafy.feature.profile.presentation.profileEdit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.Alignment
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.betafy.betafyapp.core.uikit.components.CopyrightChip
import com.betafy.betafyapp.core.uikit.components.CopyrightHelpButton
import com.betafy.betafyapp.core.uikit.theme.BetafySpacing
import com.betafy.feature.profile.domain.model.ProfileChoices

@Composable
fun CopyrightTypeSelector(selected: Set<String>, onToggle: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(BetafySpacing.xs)) {
        Text(
            text = "Можно выбрать один или оба варианта",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs),
            verticalArrangement = Arrangement.spacedBy(BetafySpacing.xs),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            ProfileChoices.copyrightTypes.forEach { option ->
                CopyrightChip(option, selected = option in selected, onClick = { onToggle(option) })
            }
        }
    }
}
