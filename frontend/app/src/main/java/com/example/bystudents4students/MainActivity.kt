package com.example.bystudents4students

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.bystudents4students.ui.my_profile.MyProfileScreen
import com.example.bystudents4students.ui.navigation.AppNavHost
import com.example.bystudents4students.ui.user_profile.UserProfileScreen
import com.example.bystudents4students.ui.profile_creation.ProfileCreationScreen
import com.example.bystudents4students.ui.register_password.RegisterPasswordScreen
import com.example.bystudents4students.ui.meeting_creation.CreateMeetingScreen
import com.example.bystudents4students.ui.meeting_update.EditMeetingScreen
import com.example.bystudents4students.ui.notifications.NotificationsScreen
import com.example.bystudents4students.ui.theme.ByStudents4StudentsTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ByStudents4StudentsTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
//                    UserProfileScreen()
//                    ProfileCreationScreen()
//                    EmailRegistrationScreen();
//                    AppNavGraph()
//                    RegisterPasswordScreen("44-2022@pmf.kg.ac.rs") { }
//                   CreateMeetingScreen()
                    AppNavHost()
//                   EditMeetingScreen()
//                    NotificationsScreen()

                }
            }
        }
    }
}