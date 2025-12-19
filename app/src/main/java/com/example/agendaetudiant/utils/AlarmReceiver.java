package com.example.agendaetudiant.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.example.agendaetudiant.R;

public class AlarmReceiver extends BroadcastReceiver {
    private static final String CHANNEL_ID = "course_reminder_channel";

    @Override
    public void onReceive(Context context, Intent intent) {
        String courseName = intent.getStringExtra("COURSE_NAME");
        String courseTime = intent.getStringExtra("COURSE_TIME");
        String notificationText = "Le cours de " + courseName + " commence à " + courseTime + " !";

        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // Créer un canal de notification (obligatoire depuis Android 8.0/Oreo)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Rappel de Cours",
                    NotificationManager.IMPORTANCE_HIGH
            );
            notificationManager.createNotificationChannel(channel);
        }

        // Construire la notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Rappel de Cours : Préparez-vous !")
                .setContentText(notificationText)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        // Afficher la notification (utiliser l'ID du cours pour l'unicité)
        int notificationId = intent.getIntExtra("COURSE_ID", 0);
        notificationManager.notify(notificationId, builder.build());
    }
}