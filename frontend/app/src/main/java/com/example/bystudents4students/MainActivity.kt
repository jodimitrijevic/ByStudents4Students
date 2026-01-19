package com.example.bystudents4students

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.bystudents4students.data.helpers.TokenManager
import com.example.bystudents4students.ui.my_profile.MyProfileScreen
import com.example.bystudents4students.ui.navigation.AppNavHost
import com.example.bystudents4students.ui.user_profile.UserProfileScreen
import com.example.bystudents4students.ui.profile_creation.ProfileCreationScreen
import com.example.bystudents4students.ui.register_password.RegisterPasswordScreen
import com.example.bystudents4students.ui.meeting_creation.CreateMeetingScreen
import com.example.bystudents4students.ui.meeting_update.EditMeetingScreen
import com.example.bystudents4students.ui.notifications.NotificationsScreen
import com.example.bystudents4students.ui.theme.ByStudents4StudentsTheme
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import androidx.compose.runtime.LaunchedEffect
import com.example.bystudents4students.data.signalR.SignalRChatManager
import com.example.bystudents4students.ui.navigation.AppDestinations

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var tokenManager: TokenManager
    private var navController: NavHostController? = null
    @Inject lateinit var signalRChatManager: SignalRChatManager
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        signalRChatManager.connect()
        enableEdgeToEdge()
        setContent {
            ByStudents4StudentsTheme {
                val currentNavController = rememberNavController()
                navController = currentNavController
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavHost(navController = currentNavController, tokenManager = tokenManager);
                }
                LaunchedEffect(intent) {
                    processIntent(intent)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent) // Ažuriramo intent aktivnosti novim podacima
        processIntent(intent)
    }

    private fun processIntent(intent: Intent?) {
        // Izvlačimo meetingId i type iz intenta
        val meetingId =
            intent?.getStringExtra("meetingId") ?: intent?.extras?.getString("meetingId")
        val type = intent?.getStringExtra("type") ?: intent?.extras?.getString("type")

        if (!meetingId.isNullOrEmpty()) {
            Log.d("NotificationNav", "Pokušaj navigacije: Tip=$type, ID=$meetingId")

            // Koristimo tvoj navController za prebacivanje na ekran
            when (type) {
                "CHAT" -> {
                    navController?.navigate("chat/$meetingId") {
                        popUpTo(AppDestinations.HOME_ROUTE) { saveState = true }
                        launchSingleTop = true
                    }
                }

                "INVITATION" -> {
                    val id = meetingId.toIntOrNull() ?: 0
                    navController?.navigate(AppDestinations.activeMeetingDetailsRouteWithArg(id)) {
                        launchSingleTop = true
                    }
                }
            }
        }
    }
}