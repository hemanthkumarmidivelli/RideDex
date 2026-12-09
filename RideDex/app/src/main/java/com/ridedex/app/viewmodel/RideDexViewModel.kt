package com.ridedex.app.viewmodel

import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import com.ridedex.app.data.TripRepository
import com.ridedex.app.model.CockpitTab
import com.ridedex.app.model.MediaState
import com.ridedex.app.model.NavManeuver
import com.ridedex.app.model.RideTelemetry
import com.ridedex.app.model.RideThemeMode
import com.ridedex.app.model.RiderContact
import com.ridedex.app.model.TripRecord
import com.ridedex.app.service.LocationTracker
import com.ridedex.app.service.RideMediaListenerService
import com.ridedex.app.service.VoiceCommandManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.max

class RideDexViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = TripRepository(application)
    private var lastLocation: Location? = null
    private val tripStartMs = System.currentTimeMillis()
    private var speedSamples = 0
    private var speedSum = 0f

    private val _activeTab = MutableStateFlow(CockpitTab.COCKPIT)
    val activeTab: StateFlow<CockpitTab> = _activeTab.asStateFlow()

    private val _themeMode = MutableStateFlow(RideThemeMode.MIDNIGHT_CARBON)
    val themeMode: StateFlow<RideThemeMode> = _themeMode.asStateFlow()

    private val _telemetry = MutableStateFlow(RideTelemetry())
    val telemetry: StateFlow<RideTelemetry> = _telemetry.asStateFlow()

    private val _telemetryPage = MutableStateFlow(0)
    val telemetryPage: StateFlow<Int> = _telemetryPage.asStateFlow()

    private val _rainLock = MutableStateFlow(false)
    val rainLock: StateFlow<Boolean> = _rainLock.asStateFlow()

    private val _hazardActive = MutableStateFlow(false)
    val hazardActive: StateFlow<Boolean> = _hazardActive.asStateFlow()

    private val _autoLaunch = MutableStateFlow(repo.autoLaunchEnabled)
    val autoLaunch: StateFlow<Boolean> = _autoLaunch.asStateFlow()

    private val _trips = MutableStateFlow(repo.getRecentTrips())
    val trips: StateFlow<List<TripRecord>> = _trips.asStateFlow()

    private val maneuvers = listOf(
        NavManeuver("240 m", "ETA 18 min • 11.4 km", "Turn right onto Outer Ring Rd"),
        NavManeuver("1.2 km", "ETA 12 min • 7.8 km", "Keep left toward Jubilee Hills"),
        NavManeuver("480 m", "ETA 5 min • 2.4 km", "Arrive at Destination")
    )
    private val _maneuverIndex = MutableStateFlow(0)
    val maneuverIndex: StateFlow<Int> = _maneuverIndex.asStateFlow()

    val mediaState: StateFlow<MediaState> = RideMediaListenerService.mediaState

    val contacts = listOf(
        RiderContact("Emergency", "SOS / 112", "112"),
        RiderContact("Home", "Quick Dial", "100"),
        RiderContact("Roadside", "Assist", "1033"),
        RiderContact("Riding Buddy", "Intercom", "108")
    )

    private val tracker = LocationTracker(application) { loc ->
        val kmh = (loc.speed * 3.6f).coerceAtLeast(0f)
        val prev = lastLocation
        val deltaKm = if (prev != null) prev.distanceTo(loc) / 1000f else 0f
        lastLocation = loc
        if (kmh > 2f) {
            speedSamples += 1
            speedSum += kmh
        }
        val durationMin = ((System.currentTimeMillis() - tripStartMs) / 60000L).toInt()
        _telemetry.update { cur ->
            cur.copy(
                speedKmh = kmh,
                maxSpeedKmh = max(cur.maxSpeedKmh, kmh),
                avgSpeedKmh = if (speedSamples > 0) speedSum / speedSamples else kmh,
                tripDistanceKm = cur.tripDistanceKm + deltaKm,
                tripDurationMin = durationMin,
                bearingDeg = loc.bearing,
                latitude = loc.latitude,
                longitude = loc.longitude,
                hasGpsFix = true
            )
        }
    }

    private val voiceManager = VoiceCommandManager(application) { spoken ->
        val lower = spoken.lowercase()
        when {
            "next" in lower || "skip" in lower -> nextTrack()
            "pause" in lower || "stop" in lower -> toggleMedia()
            "play" in lower -> toggleMedia()
            "map" in lower -> selectTab(CockpitTab.FULL_MAP)
            "call" in lower -> selectTab(CockpitTab.CALLS)
            "trip" in lower -> selectTab(CockpitTab.TRIP)
        }
    }

    fun startTracking() = tracker.start()
    fun selectTab(tab: CockpitTab) { _activeTab.value = tab }
    fun toggleTheme() {
        _themeMode.value = if (_themeMode.value == RideThemeMode.MIDNIGHT_CARBON) {
            RideThemeMode.SOLAR_MATTE
        } else {
            RideThemeMode.MIDNIGHT_CARBON
        }
    }

    fun cycleTelemetryPage(delta: Int = 1) {
        _telemetryPage.value = (_telemetryPage.value + delta + 3) % 3
    }

    fun cycleManeuver(delta: Int = 1) {
        _maneuverIndex.value = (_maneuverIndex.value + delta + maneuvers.size) % maneuvers.size
    }

    fun currentManeuver(): NavManeuver = maneuvers[_maneuverIndex.value]

    fun setRainLock(locked: Boolean) { _rainLock.value = locked }
    fun toggleHazard() { _hazardActive.value = !_hazardActive.value }
    fun toggleAutoLaunch() {
        val next = !_autoLaunch.value
        repo.autoLaunchEnabled = next
        _autoLaunch.value = next
    }

    fun toggleMedia() = RideMediaListenerService.togglePlayPause()
    fun nextTrack() = RideMediaListenerService.next()
    fun prevTrack() = RideMediaListenerService.previous()
    fun startVoice() {
        voiceManager.speak("Listening")
        voiceManager.startListening()
    }

    fun resetAndSaveTrip() {
        val t = _telemetry.value
        repo.saveTrip(t.tripDistanceKm, t.maxSpeedKmh, t.tripDurationMin)
        _trips.value = repo.getRecentTrips()
        speedSamples = 0
        speedSum = 0f
        _telemetry.update { it.copy(tripDistanceKm = 0f, maxSpeedKmh = 0f, avgSpeedKmh = 0f, tripDurationMin = 0) }
    }

    override fun onCleared() {
        tracker.stop()
        voiceManager.release()
        super.onCleared()
    }
}
