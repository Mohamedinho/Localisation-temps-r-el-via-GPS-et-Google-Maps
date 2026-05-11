package com.example.localisationtempsrel;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import androidx.fragment.app.FragmentActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import org.json.JSONArray;
import org.json.JSONObject;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {
    private GoogleMap mMap;
    private RequestQueue requestQueue;
    // Mise à jour de l'URL avec le bon nom de dossier : localisation_map
    private final String showUrl = "http://10.0.2.2/localisation_map/showPositions.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);
        requestQueue = Volley.newRequestQueue(this);
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        load();
    }

    private void load() {
        StringRequest request = new StringRequest(Request.Method.GET, showUrl,
            response -> {
                try {
                    JSONObject json = new JSONObject(response);
                    JSONArray arr = json.getJSONArray("positions");
                    mMap.clear();
                    if (arr.length() == 0) {
                        Toast.makeText(this, "Base de données vide (Aucun point)", Toast.LENGTH_SHORT).show();
                    }
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject p = arr.getJSONObject(i);
                        LatLng pos = new LatLng(p.getDouble("latitude"), p.getDouble("longitude"));
                        mMap.addMarker(new MarkerOptions().position(pos).title("Position " + (i+1)));
                        if (i == arr.length() - 1) mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(pos, 10));
                    }
                } catch (Exception e) {
                    Toast.makeText(this, "Erreur JSON : Le serveur ne renvoie pas de JSON. Vérifiez vos fichiers PHP.", Toast.LENGTH_LONG).show();
                    Log.e("AnasDebug", "Réponse brute du serveur : " + response);
                }
            },
            error -> {
                String errorType = (error.networkResponse != null) ? "Code " + error.networkResponse.statusCode : "Serveur injoignable";
                Toast.makeText(this, "Erreur : " + errorType + "\nURL: " + showUrl, Toast.LENGTH_LONG).show();
            }
        );
        requestQueue.add(request);
    }
}
