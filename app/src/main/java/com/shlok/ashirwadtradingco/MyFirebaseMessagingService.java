package com.shlok.ashirwadtradingco;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MyFirebaseMessagingService extends FirebaseMessagingService {

    private static final String TAG = "BuyerFCM";
    private static final String PREFS_NAME = "messages_prefs";
    private static final String MESSAGES_KEY = "messages";

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);


        String textMessage = remoteMessage.getData().get("message_text");
        if (textMessage == null && remoteMessage.getNotification() != null) {
            textMessage = remoteMessage.getNotification().getBody();
        }

        if (textMessage != null) {
            Log.d(TAG, "Message Received: " + textMessage);
            saveMessage(textMessage);
            showNotification("New Message Received", textMessage);
        } else {
            Log.w(TAG, "No message_text found in FCM payload");
        }
    }

    private void saveMessage(String textMessage) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String oldMessages = prefs.getString(MESSAGES_KEY, "");

        String time = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
                .format(new Date());
        String newMessage = textMessage + " (" + time + ")\n";

        prefs.edit().putString(MESSAGES_KEY, oldMessages + newMessage).apply();
    }

    private void showNotification(String title, String message) {
        String CHANNEL_ID = "buyer_messages_channel";
        String CHANNEL_NAME = "Messages";

        NotificationManager notificationManager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Channel for buyer messages");
            notificationManager.createNotificationChannel(channel);
        }

        // ✅ Add PendingIntent so tapping opens MessagesActivity
        Intent intent = new Intent(this, MessagesActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(title)
                .setContentText(message)
                .setSmallIcon(android.R.drawable.ic_dialog_email)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }

    @Override
    public void onNewToken(String token) {
        super.onNewToken(token);
        Log.d(TAG, "Refreshed token: " + token);
    }
}
