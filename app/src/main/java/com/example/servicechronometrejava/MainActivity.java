package com.example.servicechronometrejava;

import android.Manifest;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

/*
 * Activité principale :
 * - démarre le Foreground Service
 * - se connecte au Bound Service
 * - affiche le temps en direct dans l'interface
 */
public class MainActivity extends AppCompatActivity {

    private TextView tvTemps;
    private TextView tvEtat;
    private TextView tvDuree;
    private Button btnStart;
    private Button btnStop;

    private ChronometreService chronometreService;
    private boolean serviceConnecte = false;

    private final Handler handlerInterface = new Handler(Looper.getMainLooper());

    private final Runnable miseAJourInterface = new Runnable() {
        @Override
        public void run() {
            if (serviceConnecte && chronometreService != null) {
                tvTemps.setText(chronometreService.getTempsFormate());

                if (chronometreService.isChronoActif()) {
                    appliquerStyleActif();
                } else {
                    // On ne force pas le style arrêté ici pour laisser le bouton Stop afficher la durée
                }
            }

            handlerInterface.postDelayed(this, 1000);
        }
    };

    private final ServiceConnection connexionService = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            ChronometreService.ChronoBinder binder =
                    (ChronometreService.ChronoBinder) service;

            chronometreService = binder.getService();
            serviceConnecte = true;

            if (chronometreService.isChronoActif()) {
                appliquerStyleActif();
            } else {
                appliquerStyleArrete("00:00");
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            serviceConnecte = false;
            chronometreService = null;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvTemps = findViewById(R.id.tvTemps);
        tvEtat = findViewById(R.id.tvEtat);
        tvDuree = findViewById(R.id.tvDuree);
        btnStart = findViewById(R.id.btnStart);
        btnStop = findViewById(R.id.btnStop);

        demanderPermissionNotification();

        btnStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                demarrerServiceChrono();
            }
        });

        btnStop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                arreterServiceChrono();
            }
        });

        handlerInterface.post(miseAJourInterface);
    }

    private void demanderPermissionNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        50
                );
            }
        }
    }

    private void demarrerServiceChrono() {
        Intent intent = new Intent(this, ChronometreService.class);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }

        bindService(intent, connexionService, Context.BIND_AUTO_CREATE);

        appliquerStyleActif();
        tvDuree.setVisibility(View.GONE);
    }

    private void arreterServiceChrono() {
        String tempsFinal = tvTemps.getText().toString();

        Intent intent = new Intent(this, ChronometreService.class);
        intent.setAction(ChronometreService.ACTION_STOP);

        startService(intent);

        if (serviceConnecte) {
            unbindService(connexionService);
            serviceConnecte = false;
            chronometreService = null;
        }

        tvTemps.setText("00:00");
        appliquerStyleArrete(tempsFinal);
    }

    private void appliquerStyleActif() {
        tvEtat.setText("● En cours");
        tvEtat.setTextColor(ContextCompat.getColor(this, R.color.badge_running_text));
        tvEtat.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_badge_running));
    }

    private void appliquerStyleArrete(String formattedTime) {
        tvEtat.setText("● Arrêté");
        tvEtat.setTextColor(ContextCompat.getColor(this, R.color.badge_stopped_text));
        tvEtat.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_badge));
        tvDuree.setVisibility(View.VISIBLE);
        tvDuree.setText("Durée écoulée : " + formattedTime);
    }

    @Override
    protected void onDestroy() {
        handlerInterface.removeCallbacks(miseAJourInterface);

        if (serviceConnecte) {
            unbindService(connexionService);
            serviceConnecte = false;
        }

        super.onDestroy();
    }
}