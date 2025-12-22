package com.example.bystudents4students.ui.home

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import com.example.bystudents4students.data.model.RecommendedUser

@Composable
fun RecommendedUsersList(
    users: List<RecommendedUser>,
    onUserClick: (Int) -> Unit
) {
    LazyColumn {
        items(
            items = users,
            key = { it.userId }   // 👈 BITNO
        ) { user ->
            RecommendedUserItem(
                user = user,
                onUserClick = onUserClick
            )
        }
    }
}
