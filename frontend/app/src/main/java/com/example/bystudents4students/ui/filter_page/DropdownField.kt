@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.bystudents4students.ui.filter_page

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*

@Composable
fun <T> DropdownField(
    label: String,
    items: List<T>,
    selectedItemId: Int?,
    itemId: (T) -> Int,
    itemLabel: (T) -> String,
    enabled: Boolean = true,
    onItemSelected: (Int?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium)

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { if (enabled) expanded = !expanded }
        ) {
            OutlinedTextField(
                value = items
                    .firstOrNull { itemId(it) == selectedItemId }
                    ?.let(itemLabel) ?: "",
                onValueChange = {},
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                enabled = enabled,
                readOnly = true
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                items.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(itemLabel(item)) },
                        onClick = {
                            onItemSelected(itemId(item))
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
