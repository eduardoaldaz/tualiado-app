package com.tualiado.app.data.firebase

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.tualiado.app.data.preferences.UserPreferences
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class TualiadoMessagingService : FirebaseMessagingService() {

    @Inject lateinit var prefs: UserPreferences

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        scope.launch { prefs.saveFcmToken(token) }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        // Notificaciones en foreground — se manejarán con NotificationManager
        // cuando implementemos el Home screen
    }
}
