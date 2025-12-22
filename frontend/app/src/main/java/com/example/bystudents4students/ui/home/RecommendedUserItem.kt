@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.bystudents4students.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bystudents4students.data.model.RecommendedUser
import androidx.compose.foundation.shape.CircleShape

@Composable
fun RecommendedUserItem(
    user: RecommendedUser,
    onUserClick: (Int) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                Icons.Default.Person,
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "${user.firstName} ${user.lastName}",
                modifier = Modifier.weight(1f)
            )

            OutlinedButton(
                onClick = { onUserClick(user.userId) } // ✅ TAČNO
            ) {
                Text("Detalji")
            }
        }
    }
}
