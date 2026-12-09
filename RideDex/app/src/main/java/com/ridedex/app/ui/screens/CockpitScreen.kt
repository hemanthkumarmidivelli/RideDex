package com.ridedex.app.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.ridedex.app.model.CockpitTab
import com.ridedex.app.model.RideThemeMode
import com.ridedex.app.ui.theme.*
import com.ridedex.app.viewmodel.RideDexViewModel
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView

@Composable
fun RideDexRoot(vm: RideDexViewModel, onCallNumber: (String) -> Unit) {
    val activeTab by vm.activeTab.collectAsState()
    val themeMode by vm.themeMode.collectAsState()
    val telemetry by vm.telemetry.collectAsState()
    val media by vm.mediaState.collectAsState()
    val rainLock by vm.rainLock.collectAsState()
    val hazard by vm.hazardActive.collectAsState()
    val telPage by vm.telemetryPage.collectAsState()
    val maneuverIdx by vm.maneuverIndex.collectAsState()

    val isDark = themeMode == RideThemeMode.MIDNIGHT_CARBON
    val isWide = LocalConfiguration.current.screenWidthDp >= 640

    RideDexTheme(themeMode) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // MapLibre Vector Map Stage
            MapLibreStage(
                latitude = telemetry.latitude,
                longitude = telemetry.longitude,
                bearing = telemetry.bearingDeg,
                isDark = isDark
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Status & Quick Action Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .obsidianGlass(isDark, 50.dp)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (telemetry.hasGpsFix) EmeraldAccent else AmberAccent)
                        )
                        Text("RideDex", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                        Text(
                            if (telemetry.hasGpsFix) "GPS 5Hz" else "Searching GPS",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MagneticPillButton(isDark, onClick = { vm.toggleHazard() }) {
                            Icon(Icons.Rounded.Warning, null, tint = if (hazard) CrimsonAccent else AmberAccent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("SOS", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        MagneticPillButton(isDark, onClick = { vm.toggleTheme() }) {
                            Icon(
                                if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                null,
                                tint = AmberAccent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                if (hazard) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                            .obsidianGlass(isDark, 16.dp)
                            .background(AmberAccent.copy(alpha = 0.18f))
                            .padding(12.dp)
                    ) {
                        Text(
                            "HAZARD BEACON ACTIVE • Sharing GPS coordinates",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = AmberAccent
                        )
                    }
                }

                // Swipeable Next-Turn Nav Pill
                val maneuver = remember(maneuverIdx) { vm.currentManeuver() }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures { _, dragAmount ->
                                if (dragAmount < -28f) vm.cycleManeuver(1)
                                else if (dragAmount > 28f) vm.cycleManeuver(-1)
                            }
                        }
                        .obsidianGlass(isDark, 20.dp)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(CyanAccent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.TurnRight, null, tint = CyanAccent, modifier = Modifier.size(28.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                "${maneuver.distanceLabel}  •  ${maneuver.etaLabel}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = CyanAccent
                            )
                            Text(
                                maneuver.streetName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Center Workspace
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when (activeTab) {
                        CockpitTab.COCKPIT -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                                if (isWide) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Bottom
                                    ) {
                                        TelemetryCard(
                                            isDark = isDark,
                                            telemetry = telemetry,
                                            page = telPage,
                                            onSwipe = { vm.cycleTelemetryPage(it) },
                                            modifier = Modifier.width(300.dp)
                                        )
                                        MediaPlayerCard(
                                            isDark = isDark,
                                            media = media,
                                            onPlayPause = { vm.toggleMedia() },
                                            onNext = { vm.nextTrack() },
                                            onPrev = { vm.prevTrack() },
                                            modifier = Modifier.width(320.dp)
                                        )
                                    }
                                } else {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        TelemetryCard(
                                            isDark = isDark,
                                            telemetry = telemetry,
                                            page = telPage,
                                            onSwipe = { vm.cycleTelemetryPage(it) },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        MediaPlayerCard(
                                            isDark = isDark,
                                            media = media,
                                            onPlayPause = { vm.toggleMedia() },
                                            onNext = { vm.nextTrack() },
                                            onPrev = { vm.prevTrack() },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                        CockpitTab.FULL_MAP -> Spacer(Modifier.fillMaxSize())
                        CockpitTab.APPS -> AppsLauncherGrid(isDark, vm)
                        CockpitTab.CALLS -> QuickDialGrid(isDark, vm.contacts, onCallNumber)
                        CockpitTab.TRIP -> TripHistoryScreen(isDark, vm)
                    }
                }

                // Magnetic Floating Dock
                Spacer(Modifier.height(8.dp))
                MagneticDock(
                    isDark = isDark,
                    activeTab = activeTab,
                    onSelectTab = { vm.selectTab(it) },
                    onVoice = { vm.startVoice() },
                    onRainLock = { vm.setRainLock(true) }
                )
            }

            if (rainLock) {
                RainLockOverlay(isDark = isDark, onUnlock = { vm.setRainLock(false) })
            }
        }
    }
}

@Composable
private fun MapLibreStage(latitude: Double, longitude: Double, bearing: Float, isDark: Boolean) {
    val context = LocalContext.current
    val styleUrl = if (isDark) {
        "https://demotiles.maplibre.org/style.json"
    } else {
        "https://demotiles.maplibre.org/style.json"
    }

    val mapView = remember {
        MapLibre.getInstance(context)
        MapView(context).apply { onCreate(null) }
    }

    DisposableEffect(mapView) {
        mapView.onStart()
        mapView.onResume()
        onDispose {
            mapView.onPause()
            mapView.onStop()
            mapView.onDestroy()
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = Modifier.fillMaxSize(),
        update = { view ->
            view.getMapAsync { map ->
                if (map.style == null) {
                    map.setStyle(styleUrl)
                }
                map.cameraPosition = CameraPosition.Builder()
                    .target(LatLng(latitude, longitude))
                    .zoom(15.5)
                    .tilt(45.0)
                    .bearing(bearing.toDouble())
                    .build()
            }
        }
    )
}

@Composable
private fun TelemetryCard(
    isDark: Boolean,
    telemetry: com.ridedex.app.model.RideTelemetry,
    page: Int,
    onSwipe: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .pointerInput(Unit) {
                detectHorizontalDragGestures { _, drag ->
                    if (drag < -28f) onSwipe(1) else if (drag > 28f) onSwipe(-1)
                }
            }
            .clickable { onSwipe(1) }
            .obsidianGlass(isDark, 22.dp)
            .padding(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                when (page) {
                    0 -> "SPEED & TRIP"
                    1 -> "HEADING & GPS"
                    else -> "SPEED STATS"
                },
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
            )
            Text("Swipe ⇆", fontSize = 10.sp, color = CyanAccent, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        when (page) {
            0 -> Row(verticalAlignment = Alignment.CenterVertically) {
                val speedInt = telemetry.speedKmh.toInt()
                val arcColor = when {
                    speedInt > 95 -> CrimsonAccent
                    speedInt > telemetry.speedLimitKmh -> AmberAccent
                    else -> CyanAccent
                }
                Box(modifier = Modifier.size(68.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(Color.White.copy(alpha = 0.14f), -90f, 360f, false, style = Stroke(10f, cap = StrokeCap.Round))
                        drawArc(arcColor, -90f, (telemetry.speedKmh / 140f).coerceIn(0f, 1f) * 360f, false, style = Stroke(10f, cap = StrokeCap.Round))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$speedInt", fontSize = 20.sp, fontWeight = FontWeight.Black)
                        Text("KM/H", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Trip: ${"%.1f".format(telemetry.tripDistanceKm)} km", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Time: ${telemetry.tripDurationMin} min", fontSize = 12.sp)
                    Text("Limit: ${telemetry.speedLimitKmh} km/h", fontSize = 12.sp, color = AmberAccent)
                }
            }
            1 -> Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Bearing", fontSize = 11.sp)
                    Text("${telemetry.bearingDeg.toInt()}°", fontSize = 22.sp, fontWeight = FontWeight.Black, color = CyanAccent)
                }
                Column {
                    Text("GPS", fontSize = 11.sp)
                    Text(if (telemetry.hasGpsFix) "Locked" else "Wait", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = EmeraldAccent)
                }
            }
            else -> Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Top Speed", fontSize = 11.sp)
                    Text("${telemetry.maxSpeedKmh.toInt()} km/h", fontSize = 20.sp, fontWeight = FontWeight.Black, color = AmberAccent)
                }
                Column {
                    Text("Avg Speed", fontSize = 11.sp)
                    Text("${telemetry.avgSpeedKmh.toInt()} km/h", fontSize = 20.sp, fontWeight = FontWeight.Black, color = CyanAccent)
                }
            }
        }
    }
}

@Composable
private fun MediaPlayerCard(
    isDark: Boolean,
    media: com.ridedex.app.model.MediaState,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .pointerInput(Unit) {
                detectHorizontalDragGestures { _, drag ->
                    if (drag < -32f) onNext() else if (drag > 32f) onPrev()
                }
            }
            .obsidianGlass(isDark, 22.dp)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.linearGradient(listOf(CyanAccent, Color(0xFF6366F1)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.MusicNote, null, tint = Color.White)
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(media.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${media.artist} • ${media.appName}", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onPrev, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Rounded.SkipPrevious, null)
                }
                IconButton(
                    onClick = onPlayPause,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(CyanAccent)
                ) {
                    Icon(if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = Color.Black)
                }
                IconButton(onClick = onNext, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Rounded.SkipNext, null)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { media.progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape),
            color = CyanAccent
        )
    }
}

@Composable
private fun MagneticPillButton(isDark: Boolean, onClick: () -> Unit, content: @Composable RowScope.() -> Unit) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "pillScale"
    )
    Row(
        modifier = Modifier
            .scale(scale)
            .obsidianGlass(isDark, 50.dp)
            .clickable {
                pressed = true
                onClick()
                pressed = false
            }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
private fun MagneticDock(
    isDark: Boolean,
    activeTab: CockpitTab,
    onSelectTab: (CockpitTab) -> Unit,
    onVoice: () -> Unit,
    onRainLock: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .obsidianGlass(isDark, 24.dp)
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val items = listOf(
            Triple(CockpitTab.COCKPIT, "Cockpit", Icons.Rounded.Explore),
            Triple(CockpitTab.APPS, "Apps", Icons.Rounded.Apps),
            Triple(CockpitTab.FULL_MAP, "Map", Icons.Rounded.Navigation),
            Triple(CockpitTab.CALLS, "Calls", Icons.Rounded.Phone),
            Triple(CockpitTab.TRIP, "Trip", Icons.Rounded.Speed)
        )
        items.forEach { (tab, label, icon) ->
            val selected = activeTab == tab
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (selected) CyanAccent.copy(alpha = 0.20f) else Color.Transparent)
                    .clickable { onSelectTab(tab) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(icon, null, tint = if (selected) CyanAccent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f), modifier = Modifier.size(20.dp))
                Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (selected) CyanAccent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
            }
        }

        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(listOf(CyanAccent, Color(0xFF6366F1))))
                .clickable { onVoice() },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Mic, null, tint = Color.Black, modifier = Modifier.size(24.dp))
        }

        Column(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.08f))
                .clickable { onRainLock() },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Rounded.WaterDrop, null, tint = CyanAccent, modifier = Modifier.size(20.dp))
            Text("Lock", fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}
