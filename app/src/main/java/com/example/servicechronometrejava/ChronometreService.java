package com.example.servicechronometrejava;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/*
 * Service responsable du chronomètre.
 * Il fonctionne en arrière-plan grâce au Foreground Service
 * et communique avec MainActivity grâce au Bound Service.
 */
public class ChronometreService extends Service {

    public static final String ACTION_STOP = "ACTION_STOP_CHRONO";

    private static final String CHANNEL_ID = "canal_chrono_service";
    private static final int NOTIFICATION_ID = 2001;

    private final IBinder binder = new ChronoBinder();

    private volatile int secondesEcoulees = 0;
    private volatile boolean chronoActif = false;

    private ScheduledExecutorService timerExecutor;
    private NotificationManager notificationManager;

    /*
     * Binder local : il permet à l'Activity de récupérer l'objet Service
     * pour lire le temps actuel du chronomètre.
     */
    public class ChronoBinder extends Binder {
        public ChronometreService getService() {
            return ChronometreService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();

        notificationManager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        creerCanalNotification();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            arreterChronometre();
            stopSelf();
            return START_NOT_STICKY;
        }

        if (!chronoActif) {
            chronoActif = true;

            startForeground(NOTIFICATION_ID, construireNotification());
            lancerCompteur();
        }

        return START_STICKY;
    }

    private void lancerCompteur() {
        timerExecutor = Executors.newSingleThreadScheduledExecutor();

        timerExecutor.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                secondesEcoulees++;
                rafraichirNotification();
            }
        }, 1, 1, TimeUnit.SECONDS);
    }

    private void arreterChronometre() {
        chronoActif = false;

        if (timerExecutor != null) {
            timerExecutor.shutdownNow();
            timerExecutor = null;
        }

        secondesEcoulees = 0;
    }

    private void creerCanalNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel canal = new NotificationChannel(
                    CHANNEL_ID,
                    "Suivi du chronomètre",
                    NotificationManager.IMPORTANCE_LOW
            );

            canal.setDescription("Notification utilisée par le service du chronomètre");

            if (notificationManager != null) {
                notificationManager.createNotificationChannel(canal);
            }
        }
    }

    private Notification construireNotification() {
        Intent ouvrirAppIntent = new Intent(this, MainActivity.class);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                ouvrirAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Chronomètre actif")
                .setContentText("Temps écoulé : " + getTempsFormate())
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();
    }

    private void rafraichirNotification() {
        if (notificationManager != null) {
            notificationManager.notify(NOTIFICATION_ID, construireNotification());
        }
    }

    public String getTempsFormate() {
        int minutes = secondesEcoulees / 60;
        int secondes = secondesEcoulees % 60;

        return String.format(Locale.getDefault(), "%02d:%02d", minutes, secondes);
    }

    public boolean isChronoActif() {
        return chronoActif;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    @Override
    public void onDestroy() {
        arreterChronometre();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE);
        } else {
            stopForeground(true);
        }

        super.onDestroy();
    }
}