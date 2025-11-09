package com.medibase.app.ui.fragments;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.medibase.app.R;

public class MapFragment extends Fragment implements OnMapReadyCallback {
    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;
    private static final int PERMISSION_REQUEST_CODE = 100;
    private LatLng userLocation;
    private Marker currentLocationMarker;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_map, container, false);
        
        // Initialize location client
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());
        
        // Create SupportMapFragment programmatically
        SupportMapFragment mapFragment = SupportMapFragment.newInstance();
        getChildFragmentManager().beginTransaction()
                .replace(R.id.map_container, mapFragment)
                .commit();
        mapFragment.getMapAsync(this);
        
        return view;
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        
        // Request location permissions if needed
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(requireActivity(),
                        new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                        PERMISSION_REQUEST_CODE);
            } else {
                getCurrentLocationAndShowNearestHospital();
            }
        } else {
            getCurrentLocationAndShowNearestHospital();
        }
    }

    private void getCurrentLocationAndShowNearestHospital() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(requireActivity(), location -> {
                    if (location != null) {
                        userLocation = new LatLng(location.getLatitude(), location.getLongitude());
                        Log.d("MapFragment", "Current location: " + userLocation);
                        
                        // Add marker for current location
                        currentLocationMarker = mMap.addMarker(new MarkerOptions()
                                .position(userLocation)
                                .title("My Location")
                                .snippet("Your current location"));
                        
                        // Show some common hospitals near major cities
                        showNearestHospital();
                        
                        // Move camera to current location
                        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(userLocation, 15));
                    } else {
                        Toast.makeText(requireContext(), "Unable to get current location", Toast.LENGTH_SHORT).show();
                        // Show default location
                        LatLng defaultLocation = new LatLng(20.5937, 78.9629);
                        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 5));
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("MapFragment", "Error getting location", e);
                    Toast.makeText(requireContext(), "Error getting location", Toast.LENGTH_SHORT).show();
                });
    }

    private void showNearestHospital() {
        if (userLocation == null) {
            Toast.makeText(requireContext(), "Location not available", Toast.LENGTH_SHORT).show();
            return;
        }

        // Hospital database with coordinates
        Hospital[] hospitals = {
            new Hospital("Delhi Hospital", 28.6139, 77.2090),
            new Hospital("Apollo Hospital Delhi", 28.5521, 77.1537),
            new Hospital("Fortis Hospital Delhi", 28.4595, 77.0583),
            new Hospital("Max Hospital Delhi", 28.5355, 77.2107),
            new Hospital("Mumbai Hospital", 19.0760, 72.8777),
            new Hospital("Lilavati Hospital", 19.1136, 72.8261),
            new Hospital("Kokilaben Hospital", 19.0596, 72.8295),
            new Hospital("Breach Candy Hospital", 19.0347, 72.8271),
            new Hospital("Chennai Hospital", 13.0827, 80.2707),
            new Hospital("Apollo Hospital Chennai", 13.1939, 80.2109),
            new Hospital("Fortis Malar Hospital", 13.1644, 80.2441),
            new Hospital("Dr. Rela Institute", 12.8728, 80.1347)
        };

        // Calculate distances for all hospitals
        Hospital[] hospitalsWithDistance = new Hospital[hospitals.length];
        for (int i = 0; i < hospitals.length; i++) {
            hospitals[i].distance = calculateDistance(userLocation, new LatLng(hospitals[i].lat, hospitals[i].lng));
            hospitalsWithDistance[i] = hospitals[i];
        }

        // Sort by distance (bubble sort for simplicity)
        for (int i = 0; i < hospitalsWithDistance.length - 1; i++) {
            for (int j = 0; j < hospitalsWithDistance.length - 1 - i; j++) {
                if (hospitalsWithDistance[j].distance > hospitalsWithDistance[j + 1].distance) {
                    Hospital temp = hospitalsWithDistance[j];
                    hospitalsWithDistance[j] = hospitalsWithDistance[j + 1];
                    hospitalsWithDistance[j + 1] = temp;
                }
            }
        }

        // Display top 3 closest hospitals with different colors
        int[] colors = {0xFF00FF00, 0xFFFFFF00, 0xFFFF8800}; // Green, Yellow, Orange
        for (int i = 0; i < Math.min(3, hospitalsWithDistance.length); i++) {
            Hospital hospital = hospitalsWithDistance[i];
            String distanceKm = String.format("%.2f km", hospital.distance / 1000);
            String title = (i + 1) + ". " + hospital.name + " (" + distanceKm + ")";
            
            mMap.addMarker(new MarkerOptions()
                    .position(new LatLng(hospital.lat, hospital.lng))
                    .title(title)
                    .snippet(distanceKm));

            Log.d("MapFragment", "Hospital " + (i + 1) + ": " + hospital.name + " - " + distanceKm);
        }

        // Log all hospitals for debugging
        Toast.makeText(requireContext(), 
            "Top 3 closest hospitals:\n" +
            "1. " + hospitalsWithDistance[0].name + "\n" +
            "2. " + hospitalsWithDistance[1].name + "\n" +
            "3. " + hospitalsWithDistance[2].name,
            Toast.LENGTH_LONG).show();
    }

    private float calculateDistance(LatLng location1, LatLng location2) {
        float[] results = new float[1];
        Location.distanceBetween(
                location1.latitude,
                location1.longitude,
                location2.latitude,
                location2.longitude,
                results
        );
        return results[0]; // Distance in meters
    }

    // Inner class to hold hospital data
    private static class Hospital {
        String name;
        double lat;
        double lng;
        float distance;

        Hospital(String name, double lat, double lng) {
            this.name = name;
            this.lat = lat;
            this.lng = lng;
            this.distance = 0;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocationAndShowNearestHospital();
            } else {
                Toast.makeText(requireContext(), "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
