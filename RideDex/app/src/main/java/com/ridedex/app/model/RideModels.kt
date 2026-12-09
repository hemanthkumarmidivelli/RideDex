package com.ridedex.app.model

enum class CockpitTab {
    COCKPIT, APPS, FULL_MAP, CALLS, TRIP
}

enum class RideThemeMode {
    MIDNIGHT_CARBON, SOLAR_MATTE
}

data class RideTelemetry(
    val speedKmh: Float = 0f,
    val maxSpeedKmh: Float = 0f,
    val avgSpeedKmh: Float = 0f,
    val tripDistanceKm: Float = 0f,
    val tripDurationMin: Int = 0,
    val bearingDeg: Float = 0f,
    val latitude: Double = 17.3850,
    val longitude: Double = 78.4867,
    val hasGpsFix: Boolean = false,
    val speedLimitKmh: Int = 80
)

data class MediaState(
    val title: String = "No Active Media",
    val artist: String = "Open Spotify or YT Music",
    val appName: String = "Media",
    val isPlaying: Boolean = false,
    val progress: Float = 0f
)

data class NavManeuver(
    val distanceLabel: String,
    val etaLabel: String,
    val streetName: String
)

data class RiderContact(
    val name: String,
    val role: String,
    val phoneNumber: String
)

data class TripRecord(
    val id: Long,
    val timestampMs: Long,
    val distanceKm: Float,
    val maxSpeedKmh: Float,
    val durationMin: Int
)
