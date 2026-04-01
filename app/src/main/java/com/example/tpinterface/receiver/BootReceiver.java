package com.example.tpinterface.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

// Import correct du service GPS
import com.example.tpinterface.service.GPSService;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        // Vérifie que le téléphone vient de démarrer
        if(Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())){

            // Démarre le service GPS
            Intent serviceIntent = new Intent(context, GPSService.class);

            // Pour Android 8+ utiliser startForegroundService
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent);
            } else {
                context.startService(serviceIntent);
            }

        }
    }
}