package com.medibase.app.utils;

import android.content.Context;
import android.location.Location;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.tasks.OnSuccessListener;

public class LocationHelper {
    private FusedLocationProviderClient fusedLocationClient;

    public LocationHelper(Context context) {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(context);
    }

    public void getCurrentLocation(OnSuccessListener<Location> callback) {
        try {
            fusedLocationClient.getLastLocation().addOnSuccessListener(callback);
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }

    public static double calculateDistance(LatLng from, LatLng to) {
        float[] results = new float[1];
        Location.distanceBetween(from.latitude, from.longitude, 
                to.latitude, to.longitude, results);
        return results[0] / 1000; // Convert to kilometers
    }

    public static String getDistanceString(double distanceKm) {
        if (distanceKm < 1) {
            return String.format("%.0f m", distanceKm * 1000);
        } else {
            return String.format("%.2f km", distanceKm);
        }
    }
}
