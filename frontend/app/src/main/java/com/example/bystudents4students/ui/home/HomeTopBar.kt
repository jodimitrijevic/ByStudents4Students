@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.bystudents4students.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter

@Composable
fun HomeTopBar(
    userName: String,
    userProfileImage: String?,
    onMapClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onFilterClick: () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {}
) {
    val baseUrl = "http://10.0.2.2:5049"
    val profileImageUrl = remember(userProfileImage){
        when{
            userProfileImage.isNullOrBlank() -> null
            userProfileImage.startsWith("http") -> userProfileImage
            else -> baseUrl + userProfileImage
        }
    }
    val painter = rememberAsyncImagePainter(model = profileImageUrl)

    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        ),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (profileImageUrl != null){
                    androidx.compose.foundation.Image(
                        painter = painter,
                        contentDescription = "Profilna slika",
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                    )
                } else{
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profil",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Ime korisnika
                Text(
                    text = userName,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        },
        actions = {

            // MAPA
            IconButton(onClick = onMapClick) {
                Icon(
                    imageVector = Icons.Default.Map,
                    contentDescription = "Mapa",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            // OBAVEŠTENJA
            IconButton(onClick = onNotificationsClick) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Obaveštenja",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            // FILTER
            IconButton(onClick = onFilterClick) {
                Icon(
                    imageVector = Icons.Default.FilterList,
                    contentDescription = "Filter",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            actions()
        }
    )
}
