package com.example.tpinterface.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Log;

import com.example.tpinterface.service.GPSService;

public class NetworkReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        ConnectivityManager cm =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

        NetworkInfo net = cm.getActiveNetworkInfo();

        if(net != null && net.isConnected()){

            Log.d("NETWORK", "Internet connecté");
            Intent intentService = new Intent(context, GPSService.class);
            context.startService(intentService);
        }
    }
}