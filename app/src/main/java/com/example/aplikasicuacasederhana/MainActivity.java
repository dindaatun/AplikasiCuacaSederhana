// File: app/src/main/java/com/example/aplikasicuacasederhana/MainActivity.java

package com.example.aplikasicuacasederhana;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
// Response dan VolleyError tidak perlu di-import lagi jika hanya dipakai di lambda
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    ListView listViewCuaca;
    ProgressBar progressBar;
    ArrayList<String> dataCuacaList;
    ArrayAdapter<String> adapter;
    String urlApi = "https://api.open-meteo.com/v1/forecast?latitude=-6.2&longitude=106.8&hourly=temperature_2m";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listViewCuaca = findViewById(R.id.listViewCuaca);
        progressBar = findViewById(R.id.progressBar);
        dataCuacaList = new ArrayList<>();

        ambilDataCuaca();
    }

    private void ambilDataCuaca() {
        progressBar.setVisibility(View.VISIBLE);
        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.GET,
                urlApi,
                null,
                // ==========================================================
                // PERBAIKAN 1: Menggunakan Lambda untuk Response.Listener
                // Kode 'new Response.Listener<JSONObject>() { ... }' diganti ini:
                response -> {
                    // Ini terjadi kalau request SUKSES
                    progressBar.setVisibility(View.GONE);
                    Log.d("ResponAPI", response.toString());

                    try {
                        JSONObject hourly = response.getJSONObject("hourly");
                        JSONArray timeArray = hourly.getJSONArray("time");
                        JSONArray tempArray = hourly.getJSONArray("temperature_2m");

                        for (int i = 0; i < timeArray.length(); i++) {
                            String timeRaw = timeArray.getString(i);
                            double suhu = tempArray.getDouble(i);
                            String waktuJam = timeRaw.split("T")[1];
                            String dataTampil = "Waktu: " + waktuJam + "  |  Suhu: " + suhu + " °C";
                            dataCuacaList.add(dataTampil);
                        }

                        // PERBAIKAN (implisit): 'new ArrayAdapter<>()' sudah benar pakai diamond operator <>
                        adapter = new ArrayAdapter<>(
                                MainActivity.this,
                                android.R.layout.simple_list_item_1,
                                dataCuacaList
                        );
                        listViewCuaca.setAdapter(adapter);

                    } catch (JSONException e) {
                        // ==========================================================
                        // PERBAIKAN 2: Menggunakan Log.e (Robust Logging)
                        // 'e.printStackTrace();' diganti dengan baris di bawah:
                        Log.e("ParsingError", "Gagal parsing JSON: " + e.getMessage());
                        // ==========================================================

                        Toast.makeText(MainActivity.this, "Error parsing data!", Toast.LENGTH_SHORT).show();
                    }
                },
                // ==========================================================
                // PERBAIKAN 3: Menggunakan Lambda untuk Response.ErrorListener
                // Kode 'new Response.ErrorListener() { ... }' diganti ini:
                error -> {
                    // Ini terjadi kalau request GAGAL
                    progressBar.setVisibility(View.GONE);
                    Log.e("ErrorAPI", error.toString());
                    Toast.makeText(MainActivity.this, "Gagal mengambil data! Cek koneksi internet.", Toast.LENGTH_LONG).show();
                }
                // ==========================================================
        );

        queue.add(jsonObjectRequest);
    }
}