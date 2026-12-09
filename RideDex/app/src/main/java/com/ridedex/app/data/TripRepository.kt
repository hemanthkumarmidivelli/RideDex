package com.ridedex.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.ridedex.app.model.TripRecord

class TripRepository(context: Context) : SQLiteOpenHelper(context, "ridedex.db", null, 1) {

    private val prefs = context.getSharedPreferences("ridedex_prefs", Context.MODE_PRIVATE)

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE trips (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                timestamp_ms INTEGER NOT NULL,
                distance_km REAL NOT NULL,
                max_speed_kmh REAL NOT NULL,
                duration_min INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS trips")
        onCreate(db)
    }

    fun saveTrip(distanceKm: Float, maxSpeedKmh: Float, durationMin: Int) {
        if (distanceKm < 0.05f && durationMin < 1) return
        val values = ContentValues().apply {
            put("timestamp_ms", System.currentTimeMillis())
            put("distance_km", distanceKm)
            put("max_speed_kmh", maxSpeedKmh)
            put("duration_min", durationMin)
        }
        writableDatabase.insert("trips", null, values)
    }

    fun getRecentTrips(limit: Int = 20): List<TripRecord> {
        val list = mutableListOf<TripRecord>()
        readableDatabase.rawQuery(
            "SELECT id, timestamp_ms, distance_km, max_speed_kmh, duration_min FROM trips ORDER BY timestamp_ms DESC LIMIT ?",
            arrayOf(limit.toString())
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    TripRecord(
                        id = c.getLong(0),
                        timestampMs = c.getLong(1),
                        distanceKm = c.getFloat(2),
                        maxSpeedKmh = c.getFloat(3),
                        durationMin = c.getInt(4)
                    )
                )
            }
        }
        return list
    }

    var autoLaunchEnabled: Boolean
        get() = prefs.getBoolean("auto_launch_bt", false)
        set(value) = prefs.edit().putBoolean("auto_launch_bt", value).apply()
}
