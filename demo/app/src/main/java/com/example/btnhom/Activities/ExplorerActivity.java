package com.example.btnhom.Activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.btnhom.R;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ExplorerActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;
    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;
    private BottomNavigationView bottomNavigationBar;
    private LatLng currentLocationLatLng;
    private LatLng destinationLatLng;
    private TextView distanceTextView; // TextView để hiển thị khoảng cách

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_explorer);

        // Nhận tọa độ điểm đến từ Intent
        double destLat = getIntent().getDoubleExtra("latitude", 0);
        double destLng = getIntent().getDoubleExtra("longitude", 0);
        if (destLat != 0 && destLng != 0) {
            destinationLatLng = new LatLng(destLat, destLng);
        }

        // Ánh xạ BottomNavigationView và TextView
        bottomNavigationBar = findViewById(R.id.nav_view);
        distanceTextView = findViewById(R.id.distanceTextView);

        // Khởi tạo FusedLocationProviderClient
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Khởi tạo bản đồ
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map_fragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        setupBottomNavigation();
    }

    private void setupBottomNavigation() {
        bottomNavigationBar.setSelectedItemId(R.id.explorer);

        bottomNavigationBar.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.explorer) {
                return true; // Đã ở Explorer
            } else if (itemId == R.id.home) {
                startActivity(new Intent(this, MainActivity.class));
            } else if (itemId == R.id.bookmark) {
                startActivity(new Intent(this, BmarkActivity.class));
            } else if (itemId == R.id.profile) {
                startActivity(new Intent(this, ProfileActivity.class));
            }

            overridePendingTransition(0, 0);
            return true;
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            enableUserLocation();
        }
    }

    private void enableUserLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
            fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
                if (location != null) {
                    currentLocationLatLng = new LatLng(location.getLatitude(), location.getLongitude());

                    // Thêm marker vị trí hiện tại
                    mMap.addMarker(new MarkerOptions()
                            .position(currentLocationLatLng)
                            .title("Vị trí của bạn"));

                    // Nếu có điểm đến
                    if (destinationLatLng != null) {
                        mMap.addMarker(new MarkerOptions()
                                .position(destinationLatLng)
                                .title("Điểm đến"));

                        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(destinationLatLng, 15));

                        // Tính khoảng cách và hiển thị
                        float[] results = new float[1];
                        Location.distanceBetween(
                                currentLocationLatLng.latitude,
                                currentLocationLatLng.longitude,
                                destinationLatLng.latitude,
                                destinationLatLng.longitude,
                                results
                        );

                        float distanceInMeters = results[0];
                        float distanceInKm = distanceInMeters / 1000;
                        String formattedDistance = String.format("Khoảng cách: %.2f km", distanceInKm);
                        distanceTextView.setText(formattedDistance);
                    } else {
                        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocationLatLng, 14));
                        distanceTextView.setText(""); // Không có điểm đến
                    }
                }
            });
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableUserLocation();
            }
        }
    }
}
