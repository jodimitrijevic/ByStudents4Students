package com.example.bystudents4students.ui.common

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.bystudents4students.data.api.NominatimLocation
import com.example.bystudents4students.data.api.NominatimService

private const val TAG = "LocationAutocomplete"

@Composable
fun LocationAutocompleteField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    enabled: Boolean = true
) {
    var suggestions by remember { mutableStateOf<List<NominatimLocation>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var showSuggestions by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(value) {
        if (value.length >= 3) {
            isSearching = true
            delay(600)

            scope.launch {
                try {
                    Log.d(TAG, "🔍 Pretraživanje: '$value'")
                    val locations = NominatimService.api.searchLocations(query = value)
                    Log.d(TAG, "✅ Pronađeno ${locations.size} lokacija")

                    locations.forEachIndexed { index, loc ->
                        Log.d(TAG, "  $index: ${loc.getShortDisplay()}")
                    }

                    suggestions = locations
                    showSuggestions = locations.isNotEmpty()

                } catch (e: Exception) {
                    Log.e(TAG, "❌ Greška pri pretraživanju", e)
                    suggestions = emptyList()
                    showSuggestions = false
                } finally {
                    isSearching = false
                }
            }
        } else {
            suggestions = emptyList()
            showSuggestions = false
            isSearching = false
        }
    }

    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = {
                onValueChange(it)
                if (it.length < 3) {
                    showSuggestions = false
                }
            },
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            isError = isError,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            trailingIcon = {
                Row {
                    if (isSearching) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    }
                    if (value.isNotEmpty() && !isSearching) {
                        IconButton(
                            onClick = {
                                onValueChange("")
                                showSuggestions = false
                            },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Obriši",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            },
            singleLine = true
        )

        if (showSuggestions && suggestions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 280.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(suggestions) { location ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val shortDisplay = location.getShortDisplay()
                                    Log.d(TAG, "✅ Izabrano: $shortDisplay")
                                    onValueChange(shortDisplay)
                                    showSuggestions = false
                                },
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = location.getShortDisplay(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    location.type?.let { type ->
                                        Text(
                                            text = formatLocationType(type),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        if (location != suggestions.last()) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                thickness = 0.5.dp
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatLocationType(type: String): String {
    return when (type.lowercase()) {
        "cafe", "restaurant", "bar" -> "☕ Kafić/Restoran"
        "school", "university", "college" -> "🎓 Obrazovna ustanova"
        "park", "garden" -> "🌳 Park"
        "building", "house" -> "🏢 Zgrada"
        "road", "street", "pedestrian" -> "🛣️ Ulica"
        "city", "town", "village" -> "🏙️ Grad/Naselje"
        "amenity" -> "📍 Javno mesto"
        "stadium", "sports_centre" -> "⚽ Sportski objekat"
        "hospital", "clinic" -> "🏥 Zdravstvena ustanova"
        "shop", "mall" -> "🛍️ Prodavnica"
        else -> "📍 ${type.replaceFirstChar { it.uppercase() }}"
    }
}