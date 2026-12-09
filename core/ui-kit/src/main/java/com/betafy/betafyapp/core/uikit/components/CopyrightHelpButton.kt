package com.betafy.betafyapp.core.uikit.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CopyrightHelpButton() {
    var visible by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { visible = !visible }, modifier = Modifier.size(48.dp)) {
            Icon(
                Icons.Outlined.Info,
                contentDescription = "Об авторском праве",
                modifier = Modifier.size(16.dp)
            )
        }
        DropdownMenu(
            expanded = visible,
            onDismissRequest = { visible = false },
            modifier = Modifier.width(280.dp).heightIn(max = 240.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Ориджинал — самостоятельная история. Права на текст принадлежат автору; использование чужих материалов требует законных оснований.",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "Фанфик использует чужой мир, сюжет или персонажей. Для публикации или продажи может потребоваться согласие правообладателя — это зависит от использованных элементов и применимого закона.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
