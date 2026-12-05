package com.example.media

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class KabinMediaListenerService : NotificationListenerService() {

    private var mediaSessionManager: MediaSessionManager? = null
    private var currentController: MediaController? = null

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            MediaPlaybackBridge.updateFromController(applicationContext, currentController)
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            MediaPlaybackBridge.updateFromController(applicationContext, currentController)
        }

        override fun onSessionDestroyed() {
            refreshActiveSessions()
        }
    }

    private val activeSessionsListener =
        MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            bindBestController(controllers.orEmpty())
        }

    override fun onListenerConnected() {
        super.onListenerConnected()
        mediaSessionManager = getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
        val component = ComponentName(this, KabinMediaListenerService::class.java)
        runCatching {
            mediaSessionManager?.addOnActiveSessionsChangedListener(activeSessionsListener, component)
        }
        refreshActiveSessions()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        cleanup()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        // Only refresh media session metadata — personal notification text is never read or stored
        if (currentController == null) {
            refreshActiveSessions()
        }
    }

    override fun onDestroy() {
        cleanup()
        super.onDestroy()
    }

    private fun refreshActiveSessions() {
        val manager = mediaSessionManager ?: return
        val component = ComponentName(this, KabinMediaListenerService::class.java)
        val controllers = runCatching { manager.getActiveSessions(component) }.getOrNull().orEmpty()
        bindBestController(controllers)
    }

    private fun bindBestController(controllers: List<MediaController>) {
        val chosen = controllers.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: controllers.firstOrNull {
            it.metadata != null
        } ?: controllers.firstOrNull()

        if (currentController?.sessionToken != chosen?.sessionToken) {
            runCatching { currentController?.unregisterCallback(controllerCallback) }
            currentController = chosen
            runCatching { currentController?.registerCallback(controllerCallback) }
        }
        MediaPlaybackBridge.updateFromController(applicationContext, currentController)
    }

    private fun cleanup() {
        runCatching { currentController?.unregisterCallback(controllerCallback) }
        currentController = null
        runCatching { mediaSessionManager?.removeOnActiveSessionsChangedListener(activeSessionsListener) }
        MediaPlaybackBridge.updateFromController(applicationContext, null)
    }
}
