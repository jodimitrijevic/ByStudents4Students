package com.example.bystudents4students.ui.map

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Paint
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.bystudents4students.data.model.Map.NearbyUser
import com.example.bystudents4students.ui.common.BottomBar
import com.example.bystudents4students.ui.filter_page.SharedFilterViewModel
import com.example.bystudents4students.ui.navigation.AppDestinations
import com.google.android.gms.location.LocationServices
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    navController: NavController,
    sharedFilterViewModel: SharedFilterViewModel,
    onUserClick: (Int) -> Unit,
    viewModel: MapViewModel = hiltViewModel(),
    isInviteMode: Boolean = false,
    meetingId: Int? = null,
    activityTypeId: Int = -1,
    interestId: Int = -1,
    gender: String = "Svi",
    maxParticipants: Int = 2,
    currentParticipantsCount: Int = 1
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val filters by sharedFilterViewModel.filters.collectAsState()

    val selectedUsers = remember { mutableStateListOf<Int>() }

    val availableSlots = (maxParticipants - currentParticipantsCount).coerceAtLeast(0)

    val remainingInvites = (availableSlots - uiState.pendingRequestUserIds.size).coerceAtLeast(0)

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasLocationPermission = isGranted
        if (isGranted) {
            getCurrentLocation(context) { lat, lon ->
                viewModel.setLocation(lat, lon)
                viewModel.setFilters(filters)
                viewModel.saveCurrentLocation()
                viewModel.loadNearbyUsers()
            }
        }
    }

    LaunchedEffect(isInviteMode, meetingId) {
        if (isInviteMode && meetingId != null) {
            viewModel.loadPendingRequestsForMeeting(meetingId)
        }
    }

    LaunchedEffect(Unit) {
        Configuration.getInstance().userAgentValue = context.packageName

        if (hasLocationPermission) {
            getCurrentLocation(context) { lat, lon ->
                viewModel.setLocation(lat, lon)
                viewModel.setFilters(filters)
                viewModel.saveCurrentLocation()
                viewModel.loadNearbyUsers()
            }
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    LaunchedEffect(filters) {
        viewModel.setFilters(filters)
        if (uiState.currentLatitude != null && uiState.currentLongitude != null) {
            viewModel.loadNearbyUsers()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isInviteMode) "Pozovi korisnike" else "Mapa") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Nazad")
                    }
                }
            )
        },
        bottomBar = {
            if (!isInviteMode) {
                BottomBar(navController)
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (!hasLocationPermission) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "Potrebna je dozvola za pristup lokaciji",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            locationPermissionLauncher.launch(
                                Manifest.permission.ACCESS_FINE_LOCATION
                            )
                        }
                    ) {
                        Text("Dozvoli pristup")
                    }
                }
            } else if (uiState.currentLatitude != null && uiState.currentLongitude != null) {
                var currentMapView by remember { mutableStateOf<MapView?>(null) }

                OpenStreetMapView(
                    latitude = uiState.currentLatitude!!,
                    longitude = uiState.currentLongitude!!,
                    nearbyUsers = uiState.nearbyUsers,
                    onMarkerClick = { userId ->
                        if (isInviteMode) {
                            // Provera da li je korisniku već poslat zahtev
                            if (uiState.pendingRequestUserIds.contains(userId)) {
                                Toast.makeText(context, "Ovom korisniku je već poslat zahtev!", Toast.LENGTH_SHORT).show()
                            } else {
                                if (selectedUsers.contains(userId)) {
                                    selectedUsers.remove(userId)
                                } else {
                                    // Provera da li ima mesta za još poziva
                                    if (selectedUsers.size < remainingInvites) {
                                        selectedUsers.add(userId)
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "Ne možete pozvati više korisnika. Slobodnih mesta: $remainingInvites",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        } else {
                            onUserClick(userId)
                        }
                    },
                    onMapReady = { mapView ->
                        currentMapView = mapView
                    }
                )

                if (isInviteMode) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(16.dp)
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "Preostalo mesta: $remainingInvites",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                if (uiState.pendingRequestUserIds.isNotEmpty()) {
                                    Text(
                                        "Poslato zahteva: ${uiState.pendingRequestUserIds.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                    }
                }else {
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(16.dp)
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Korisnika u blizini: ${uiState.nearbyUsers.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FloatingActionButton(
                        onClick = {
                            currentMapView?.controller?.animateTo(
                                GeoPoint(
                                    uiState.currentLatitude!!,
                                    uiState.currentLongitude!!
                                )
                            )
                        }
                    ) {
                        Icon(Icons.Default.MyLocation, "Moja lokacija")
                    }

                    if (uiState.nearbyUsers.isNotEmpty()) {
                        FloatingActionButton(
                            onClick = { viewModel.toggleUserList() }
                        ) {
                            Icon(Icons.Default.Person, "Lista korisnika")
                        }
                    }
                }

                if (isInviteMode && meetingId != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 80.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.sendInvites(
                                    meetingId = meetingId,
                                    userIds = selectedUsers.toList()
                                ) { success ->
                                    if (success) {
                                        navController.navigate(AppDestinations.activeMeetingDetailsRouteWithArg(meetingId)) {
                                            popUpTo(AppDestinations.RECOMMEND_USERS_ROUTE) { inclusive = true }
                                        }
                                    } else {
                                        Toast.makeText(context, "Greška pri slanju zahteva!", Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth(),
                            enabled = selectedUsers.isNotEmpty() && selectedUsers.size <= remainingInvites && !uiState.isLoading && remainingInvites > 0,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            contentPadding = PaddingValues(vertical = 16.dp)
                        ) {
                            if (uiState.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    if (remainingInvites == 0) "Nema više mesta"
                                    else "Pošalji zahtev (${selectedUsers.size}/$remainingInvites)"
                                )
                            }
                        }
                    }
                }

                if (uiState.showUserList) {
                    NearbyUsersBottomSheet(
                        users = uiState.nearbyUsers,
                        onDismiss = { viewModel.hideUserList() },
                        onUserClick = { userId ->
                            if (isInviteMode) {
                                if (uiState.pendingRequestUserIds.contains(userId)) {
                                    Toast.makeText(context, "Ovom korisniku je već poslat zahtev!", Toast.LENGTH_SHORT).show()
                                } else {
                                    if (selectedUsers.contains(userId)) {
                                        selectedUsers.remove(userId)
                                    } else {
                                        if (selectedUsers.size < remainingInvites) {
                                            selectedUsers.add(userId)
                                        } else {
                                            Toast.makeText(
                                                context,
                                                "Ne možete pozvati više korisnika. Slobodnih mesta: $remainingInvites",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }
                            } else {
                                onUserClick(userId)
                                viewModel.hideUserList()
                            }
                        },
                        isInviteMode = isInviteMode,
                        selectedUsers = selectedUsers,
                        pendingRequestUserIds = uiState.pendingRequestUserIds
                    )
                }
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            uiState.errorMessage?.let { error ->
                Snackbar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                ) {
                    Text(error)
                }
            }
        }
    }
}

@Composable
fun OpenStreetMapView(
    latitude: Double,
    longitude: Double,
    nearbyUsers: List<NearbyUser>,
    onMarkerClick: (Int) -> Unit,
    onMapReady: (MapView) -> Unit = {}
) {
    AndroidView(
        factory = { context ->
            MapView(context).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                controller.setZoom(15.0)
                controller.setCenter(GeoPoint(latitude, longitude))
                onMapReady(this)
            }
        },
        update = { mapView ->
            mapView.overlays.clear()

            val circle = Polygon(mapView).apply {
                points = Polygon.pointsAsCircle(
                    GeoPoint(latitude, longitude),
                    2000.0
                )

                fillPaint.color = android.graphics.Color.argb(51, 135, 206, 250)
                fillPaint.style = Paint.Style.FILL

                outlinePaint.color = android.graphics.Color.argb(128, 100, 149, 237)
                outlinePaint.strokeWidth = 3f
                outlinePaint.style = Paint.Style.STROKE
            }
            mapView.overlays.add(circle)

            val currentMarker = Marker(mapView).apply {
                position = GeoPoint(latitude, longitude)
                title = "Ja"
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }
            mapView.overlays.add(currentMarker)

            nearbyUsers.forEach { user ->
                val marker = Marker(mapView).apply {
                    title = "${user.firstName} ${user.lastName}"
                    snippet = "${user.distanceKm}km"
                    setOnMarkerClickListener { _, _ ->
                        onMarkerClick(user.id)
                        true
                    }
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }
                mapView.overlays.add(marker)
            }

            mapView.invalidate()
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NearbyUsersBottomSheet(
    users: List<NearbyUser>,
    onDismiss: () -> Unit,
    onUserClick: (Int) -> Unit,
    isInviteMode: Boolean = false,
    selectedUsers: List<Int> = emptyList(),
    pendingRequestUserIds: Set<Int> = emptySet()
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = if (isInviteMode) "Pozovi korisnike" else "Korisnici u blizini",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn {
                items(users) { user ->
                    NearbyUserItem(
                        user = user,
                        onClick = { onUserClick(user.id) },
                        isInviteMode = isInviteMode,
                        isSelected = selectedUsers.contains(user.id),
                        hasBeenInvited = pendingRequestUserIds.contains(user.id)
                    )
                }
            }
        }
    }
}

@Composable
fun NearbyUserItem(
    user: NearbyUser,
    onClick: () -> Unit,
    isInviteMode: Boolean = false,
    isSelected: Boolean = false,
    hasBeenInvited: Boolean = false
) {
    val profileImageUrl = remember(user.profileImage) {
        user.profileImage.takeIf { !it.isNullOrBlank() }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick, enabled = !hasBeenInvited),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (hasBeenInvited)
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            else
                MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (profileImageUrl != null) {
                AsyncImage(
                    model = profileImageUrl,
                    contentDescription = "Profilna slika",
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFBBDEFB)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFBBDEFB)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${user.firstName} ${user.lastName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (hasBeenInvited)
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    else
                        MaterialTheme.colorScheme.onSurface
                )

                if (user.facultyName != null) {
                    Text(
                        text = user.facultyName,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (hasBeenInvited)
                            Color.Gray.copy(alpha = 0.5f)
                        else
                            Color.Gray
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${user.distanceKm} km",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (hasBeenInvited)
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        else
                            MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (isInviteMode) {
                if (hasBeenInvited) {
                    Text(
                        text = "Poslat zahtev",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                } else {
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = null
                    )
                }
            } else {
                Button(
                    onClick = onClick,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("Detalji")
                }
            }
        }
    }
}

private fun getCurrentLocation(
    context: android.content.Context,
    onLocationReceived: (Double, Double) -> Unit
) {
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    try {
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                onLocationReceived(location.latitude, location.longitude)
            }
        }
    } catch (e: SecurityException) {
        // Permission denied
    }
}