package com.example.mybank.services

import android.util.Log
import com.example.mybank.utils.NotificationHelper
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        // LOGGING: Check Logcat for "MyBankFCM" to see if messages arrive!
        Log.d("MyBankFCM", "From: ${remoteMessage.from}")

        // Check if message contains a notification payload.
        remoteMessage.notification?.let {
            Log.d("MyBankFCM", "Message Notification Body: ${it.body}")

            // TRIGGER THE NOTIFICATION
            NotificationHelper.showNotification(
                applicationContext,
                it.title ?: "MyBank",
                it.body ?: "Nouvelle notification"
            )
        }
    }

    override fun onNewToken(token: String) {
        Log.d("MyBankFCM", "Refreshed token: $token")
        // Ideally send this to server, but our Login flow handles it too
    }
}