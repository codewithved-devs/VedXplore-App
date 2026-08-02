package com.example.vedcreationapp;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentActivity;
import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.example.vedcreationapp.databinding.ActivityMyLocationBinding;
import com.google.android.gms.maps.model.PolylineOptions;
import java.io.IOException;
import java.util.List;

public class MyLocationActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private ActivityMyLocationBinding binding;
    LocationManager locationManager;
    private static final int REQUEST_LOCATION_PERMISSION = 1;
    double latitude, longitude;
    String address;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMyLocationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);

        if (ActivityCompat.checkSelfPermission(MyLocationActivity.this,
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(MyLocationActivity.this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
        }

        if (ActivityCompat.checkSelfPermission(MyLocationActivity.this,
                Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(MyLocationActivity.this,
                    new String[]{Manifest.permission.ACCESS_COARSE_LOCATION}, 1);
        }

        if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {

            if (ActivityCompat.checkSelfPermission(MyLocationActivity.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(MyLocationActivity.this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                return;
            }

            locationManager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    5000,
                    10,
                    new LocationListener() {
                        @Override
                        public void onLocationChanged(@NonNull Location location) {
                            latitude = location.getLatitude();
                            longitude = location.getLongitude();
                            Geocoder geocoder = new Geocoder(MyLocationActivity.this);
                            try {
                                List<Address> addressList = geocoder.getFromLocation(latitude, longitude, 1);
                                address = addressList.get(0).getAddressLine(0) + "," +
                                        addressList.get(0).getLocality() + "," + addressList.get(0)
                                        .getCountryName();
                                LatLng myCurrentlocation = new LatLng(latitude, longitude);
                                mMap.addMarker(new MarkerOptions().position(myCurrentlocation).title(address));
                                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(myCurrentlocation, 16),
                                        5000, null);
                            } catch (IOException e) {
                                throw new RuntimeException(e);
                            }
                        }
                    });

        } else if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {

            if (ActivityCompat.checkSelfPermission(MyLocationActivity.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(MyLocationActivity.this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                return;
            }

            locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    5000,
                    10,
                    new LocationListener() {
                        @Override
                        public void onLocationChanged(@NonNull Location location) {
                            latitude = location.getLatitude();
                            longitude = location.getLongitude();
                            Geocoder geocoder1 = new Geocoder(MyLocationActivity.this);
                            try {
                                List<Address> addressList1 = geocoder1.getFromLocation(latitude, longitude, 1);
                                address = addressList1.get(0).getAddressLine(0) + "," +
                                        addressList1.get(0).getLocality() + "," +
                                        addressList1.get(0).getCountryName();
                                LatLng myCurrentLocation1 = new LatLng(latitude, longitude);
                                mMap.addMarker(new MarkerOptions().position(myCurrentLocation1).title(address));
                                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(myCurrentLocation1, 16),
                                        5000, null);
                            } catch (IOException e) {
                                throw new RuntimeException(e);
                            }
                        }
                    }
            );
        }
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_LOCATION_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                recreate(); // Restart the activity to trigger location logic
            }
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        findViewById(R.id.btnNormal).setOnClickListener(v ->
                mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL));
        findViewById(R.id.btnSatellite).setOnClickListener(v ->
                mMap.setMapType(GoogleMap.MAP_TYPE_SATELLITE));
        findViewById(R.id.btnHybrid).setOnClickListener(v ->
                mMap.setMapType(GoogleMap.MAP_TYPE_HYBRID));
        findViewById(R.id.btnTerrian).setOnClickListener(v ->
                mMap.setMapType(GoogleMap.MAP_TYPE_TERRAIN));
        findViewById(R.id.btnNull).setOnClickListener(v ->
                mMap.setMapType(GoogleMap.MAP_TYPE_NONE));
    }
}