package com.example.tpinterface.service;

import android.app.Service;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import android.content.pm.PackageManager;
import android.Manifest;

import com.example.tpinterface.DatabaseHelper;

public class GPSService extends Service {

    private static final String TAG = "GPSService";

    private LocationManager locationManager;
    private LocationListener locationListener;
    private DatabaseHelper dbHelper;

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "Service créé");

        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        dbHelper = new DatabaseHelper(this);

        locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(Location location) {
                double lat = location.getLatitude();
                double lng = location.getLongitude();

                Log.d(TAG, "Lat: " + lat + " Lng: " + lng);


                try {
                    SQLiteDatabase db = dbHelper.getWritableDatabase();

                    db.execSQL(
                            "INSERT INTO positions (latitude, longitude, date) VALUES (?, ?, datetime('now'))",
                            new Object[]{lat, lng}
                    );

                    db.close();

                } catch (Exception e) {
                    Log.e(TAG, "Erreur SQLite", e);
                }
            }

            @Override
            public void onStatusChanged(String provider, int status, Bundle extras) { }

            @Override
            public void onProviderEnabled(String provider) { }

            @Override
            public void onProviderDisabled(String provider) { }
        };
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "Tracking GPS démarré");

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {

            try {
                locationManager.requestLocationUpdates(
                        LocationManager.GPS_PROVIDER,
                        5000,   // 5 secondes
                        5,      // 5 mètres
                        locationListener
                );

            } catch (Exception e) {
                Log.e(TAG, "Erreur GPS", e);
            }

        } else {
            Log.e(TAG, "Permission GPS non accordée !");
        }

        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "Service détruit");

        if (locationManager != null && locationListener != null) {
            locationManager.removeUpdates(locationListener);
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}