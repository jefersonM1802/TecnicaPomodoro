package com.example.tecnicapomodoro.controller;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

// Se ejecuta cuando llega la alarma programada antes de una sesion (RF11)
public class RecordatorioReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String tarea = intent.getStringExtra("tarea");
        int sesionId = intent.getIntExtra("sesionId", 0);

        NotificationManager manager = context.getSystemService(NotificationManager.class);
        NotificationChannel canal = new NotificationChannel("recordatorios", "Recordatorios",
                NotificationManager.IMPORTANCE_HIGH);
        manager.createNotificationChannel(canal);

        // en Android 13 o mas se necesita el permiso de notificaciones
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Notification notificacion = new Notification.Builder(context, "recordatorios")
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("Tu sesion de estudio empieza pronto")
                .setContentText("En 10 minutos: " + tarea)
                .setAutoCancel(true)
                .build();
        manager.notify(sesionId, notificacion);
    }
}
