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
import androidx.compose.ui.draw.clip
import coil.compose.rememberAsyncImagePainter

@Composable
fun RecommendedUserItem(
    user: RecommendedUser,
    onUserClick: (Int) -> Unit
) {
    val baseUrl = "http://10.0.2.2:5049"

    val profileImageUrl = remember(user.profileImage) {
        when {
            user.profileImage.isNullOrBlank() -> null
            user.profileImage.startsWith("http") -> user.profileImage
            else -> baseUrl + user.profileImage
        }
    }

    val painter = rememberAsyncImagePainter(model = profileImageUrl)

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
            if(profileImageUrl != null){
                androidx.compose.foundation.Image(
                    painter = painter,
                    contentDescription = "Profilna slika",
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                )
            } else{
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "${user.firstName} ${user.lastName}",
                modifier = Modifier.weight(1f)
            )

            OutlinedButton(
                onClick = { onUserClick(user.userId) }
            ) {
                Text("Detalji")
            }
        }
    }
}
