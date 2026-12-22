package com.betafy.betafyapp.core.uikit.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowOverflow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import com.betafy.betafyapp.core.uikit.theme.BetafySpacing

@Composable
fun ExpandableText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    var expanded by rememberSaveable(text) { mutableStateOf(false) }
    var overflows by remember(text, style) { mutableStateOf(false) }
    Column(modifier) {
        Text(
            text = text,
            style = style,
            color = color,
            maxLines = if (expanded) Int.MAX_VALUE else 2,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { if (!expanded) overflows = it.hasVisualOverflow }
        )
        if (expanded || overflows) ExpandToggle(expanded) { expanded = !expanded }
    }
}

@Suppress("DEPRECATION")
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExpandableTagRow(items: List<String>, container: Color, content: Color) {
    var expanded by rememberSaveable(items) { mutableStateOf(false) }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs),
        verticalArrangement = Arrangement.spacedBy(BetafySpacing.xs),
        maxLines = if (expanded) Int.MAX_VALUE else 2,
        overflow = FlowRowOverflow.expandOrCollapseIndicator(
            minRowsToShowCollapse = 3,
            expandIndicator = { ExpandToggle(false) { expanded = true } },
            collapseIndicator = { ExpandToggle(true) { expanded = false } }
        )
    ) {
        items.forEach { TagChip(it, container, content) }
    }
}

@Composable
private fun ExpandToggle(expanded: Boolean, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.semantics {
            stateDescription = if (expanded) "Развёрнуто" else "Свёрнуто"
        }
    ) {
        Text(if (expanded) "Свернуть" else "Показать ещё")
        Icon(
            if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
            contentDescription = null
        )
    }
}
