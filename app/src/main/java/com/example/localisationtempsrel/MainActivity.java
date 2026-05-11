package com.example.localisationtempsrel;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final int REQ_LOC = 100;
    private TextView tvLat, tvLon;
    private RequestQueue requestQueue;
    private LocationManager locationManager;
    
    // IP 10.0.2.2 pour l'émulateur. Dossier: localisation_map
    private final String insertUrl = "http://10.0.2.2/localisation_map/createPosition.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvLat = findViewById(R.id.tvLat);
        tvLon = findViewById(R.id.tvLon);
        Button btnMap = findViewById(R.id.btnMap);

        requestQueue = Volley.newRequestQueue(this);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        btnMap.setOnClickListener(v -> startActivity(new Intent(this, MapsActivity.class)));

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQ_LOC);
        } else {
            startTracking();
        }
    }

    @SuppressLint("MissingPermission")
    private void startTracking() {
        LocationListener listener = new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location location) {
                updateAndSend(location);
            }
        };
        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 10000, 1, listener);
        locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 10000, 1, listener);
    }

    private void updateAndSend(Location loc) {
        tvLat.setText("Lat: " + loc.getLatitude());
        tvLon.setText("Lon: " + loc.getLongitude());
        
        StringRequest req = new StringRequest(Request.Method.POST, insertUrl, 
            res -> Log.d("MainActivity", "Envoi réussi"), 
            err -> {
                String errorMsg = "Erreur Envoi: ";
                if (err.networkResponse == null) errorMsg += "Serveur PHP introuvable (Vérifiez XAMPP)";
                else errorMsg += "Code " + err.networkResponse.statusCode;
                Toast.makeText(this, errorMsg, Toast.LENGTH_SHORT).show();
            }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("latitude", String.valueOf(loc.getLatitude()));
                p.put("longitude", String.valueOf(loc.getLongitude()));
                p.put("date", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));
                p.put("imei", Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID));
                return p;
            }
        };
        requestQueue.add(req);
    }
}
