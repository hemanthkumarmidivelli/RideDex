package com.ridedex.app.service

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import com.ridedex.app.model.MediaState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class RideMediaListenerService : NotificationListenerService() {

    private var activeController: MediaController? = null

    private val controllerCallback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) {
            publishState()
        }

        override fun onPlaybackStateChanged(state: PlaybackState?) {
            publishState()
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        instance = this
        refreshActiveSession()
    }

    override fun onListenerDisconnected() {
        activeController?.unregisterCallback(controllerCallback)
        activeController = null
        instance = null
        super.onListenerDisconnected()
    }

    fun refreshActiveSession() {
        val manager = getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager ?: return
        val component = ComponentName(this, RideMediaListenerService::class.java)
        val controllers = runCatching { manager.getActiveSessions(component) }.getOrNull().orEmpty()
        val chosen = controllers.firstOrNull()
        if (chosen?.sessionToken != activeController?.sessionToken) {
            activeController?.unregisterCallback(controllerCallback)
            activeController = chosen
            activeController?.registerCallback(controllerCallback)
        }
        publishState()
    }

    private fun publishState() {
        val ctrl = activeController
        if (ctrl == null) {
            _mediaState.value = MediaState()
            return
        }
        val meta = ctrl.metadata
        val playback = ctrl.playbackState
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE) ?: "Active Audio"
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST) ?: ctrl.packageName
        val playing = playback?.state == PlaybackState.STATE_PLAYING
        val duration = meta?.getLong(MediaMetadata.METADATA_KEY_DURATION)?.takeIf { it > 0 } ?: 1L
        val pos = playback?.position ?: 0L
        _mediaState.value = MediaState(
            title = title,
            artist = artist,
            appName = ctrl.packageName.substringAfterLast('.'),
            isPlaying = playing,
            progress = (pos.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
        )
    }

    fun togglePlayPause() {
        val ctrl = activeController ?: return
        if (ctrl.playbackState?.state == PlaybackState.STATE_PLAYING) {
            ctrl.transportControls.pause()
        } else {
            ctrl.transportControls.play()
        }
    }

    fun skipNext() {
        activeController?.transportControls?.skipToNext()
    }

    fun skipPrevious() {
        activeController?.transportControls?.skipToPrevious()
    }

    companion object {
        private var instance: RideMediaListenerService? = null
        private val _mediaState = MutableStateFlow(MediaState())
        val mediaState: StateFlow<MediaState> = _mediaState.asStateFlow()

        fun togglePlayPause() = instance?.togglePlayPause()
        fun next() = instance?.skipNext()
        fun previous() = instance?.skipPrevious()
    }
}
