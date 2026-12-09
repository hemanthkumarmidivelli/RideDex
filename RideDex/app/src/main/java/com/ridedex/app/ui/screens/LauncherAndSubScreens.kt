package com.ridedex.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ridedex.app.model.CockpitTab
import com.ridedex.app.model.RiderContact
import com.ridedex.app.ui.theme.*
import com.ridedex.app.viewmodel.RideDexViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AppsLauncherGrid(isDark: Boolean, vm: RideDexViewModel) {
    val tiles = listOf(
        Triple("MapLibre Nav", "3D Turn-by-Turn", Icons.Rounded.Navigation) to { vm.selectTab(CockpitTab.FULL_MAP) },
        Triple("Media Control", "Play / Pause", Icons.Rounded.MusicNote) to { vm.toggleMedia(); vm.selectTab(CockpitTab.COCKPIT) },
        Triple("Quick Dial", "Helmet Calls", Icons.Rounded.Phone) to { vm.selectTab(CockpitTab.CALLS) },
        Triple("Trip Logs", "History & Stats", Icons.Rounded.Speed) to { vm.selectTab(CockpitTab.TRIP) },
        Triple("Voice Assist", "Hands-Free", Icons.Rounded.Mic) to { vm.startVoice() },
        Triple("SOS Beacon", "Hazard Ping", Icons.Rounded.Warning) to { vm.toggleHazard() }
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .obsidianGlass(isDark, 24.dp)
            .padding(16.dp)
    ) {
        Text("RideDex Launcher", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        Spacer(Modifier.height(12.dp))
        LazyVerticalGrid(
            columns = GridCells.Adaptive(140.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(tiles) { (meta, action) ->
                Column(
                    modifier = Modifier
                        .obsidianGlass(isDark, 18.dp)
                        .clickable { action() }
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(meta.third, null, tint = CyanAccent, modifier = Modifier.size(28.dp))
                    Text(meta.first, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(meta.second, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                }
            }
        }
    }
}

@Composable
fun QuickDialGrid(isDark: Boolean, contacts: List<RiderContact>, onCall: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .obsidianGlass(isDark, 24.dp)
            .padding(16.dp)
    ) {
        Text("Glove-Friendly Quick Dial", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        Spacer(Modifier.height(12.dp))
        LazyVerticalGrid(
            columns = GridCells.Adaptive(150.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(contacts) { c ->
                Column(
                    modifier = Modifier
                        .obsidianGlass(isDark, 18.dp)
                        .clickable { onCall(c.phoneNumber) }
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Call, null, tint = EmeraldAccent, modifier = Modifier.size(26.dp))
                    Text(c.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(c.role, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                }
            }
        }
    }
}

@Composable
fun TripHistoryScreen(isDark: Boolean, vm: RideDexViewModel) {
    val trips by vm.trips.collectAsState()
    val autoLaunch by vm.autoLaunch.collectAsState()
    val fmt = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .obsidianGlass(isDark, 24.dp)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Trip History", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            Button(onClick = { vm.resetAndSaveTrip() }) {
                Text("Save & Reset")
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .obsidianGlass(isDark, 16.dp)
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Auto-Launch on Helmet Bluetooth", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Switch(checked = autoLaunch, onCheckedChange = { vm.toggleAutoLaunch() })
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(trips) { t ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .obsidianGlass(isDark, 14.dp)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(fmt.format(Date(t.timestampMs)), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("${"%.1f".format(t.distanceKm)} km • Max ${t.maxSpeedKmh.toInt()} km/h", fontSize = 12.sp, color = CyanAccent)
                }
            }
        }
    }
}

@Composable
fun RainLockOverlay(isDark: Boolean, onUnlock: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .pointerInput(Unit) { detectTapGestures { /* Swallow raindrop taps */ } },
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .padding(bottom = 42.dp, start = 24.dp, end = 24.dp)
                .obsidianGlass(isDark, 22.dp)
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Rain Touch-Lock Active", fontWeight = FontWeight.ExtraBold, color = CyanAccent)
            Spacer(Modifier.height(6.dp))
            Text("Long-press below to unlock", fontSize = 12.sp)
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(CyanAccent)
                    .pointerInput(Unit) {
                        detectTapGestures(onLongPress = { onUnlock() })
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("Hold to Unlock", color = Color.Black, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
