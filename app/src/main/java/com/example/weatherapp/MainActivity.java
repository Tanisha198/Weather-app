package com.example.weatherapp;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private EditText cityEditText;
    private TextView cityNameText, tempText, descriptionText, humidityText, windText;
    private android.view.View progressBar;
    private ForecastAdapter forecastAdapter;
    private List<ForecastModel> forecastList;

    private final String API_KEY = "e22a3911ae01c3006780439bec6e4de8";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        cityEditText = findViewById(R.id.cityEditText);
        cityNameText = findViewById(R.id.cityNameText);
        tempText = findViewById(R.id.tempText);
        descriptionText = findViewById(R.id.descriptionText);
        humidityText = findViewById(R.id.humidityText);
        windText = findViewById(R.id.windText);
        progressBar = findViewById(R.id.progressBar);
        Button searchButton = findViewById(R.id.searchButton);
        
        RecyclerView forecastRecyclerView = findViewById(R.id.forecastRecyclerView);
        forecastRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        forecastList = new ArrayList<>();
        forecastAdapter = new ForecastAdapter(forecastList);
        forecastRecyclerView.setAdapter(forecastAdapter);

        searchButton.setOnClickListener(v -> {
            String city = cityEditText.getText().toString().trim();
            Log.d(TAG, "Search button clicked for city: " + city);
            if (!city.isEmpty()) {
                progressBar.setVisibility(android.view.View.VISIBLE);
                fetchWeather(city);
                fetchForecast(city);
            } else {
                Toast.makeText(MainActivity.this, "Please enter a city name", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchWeather(String city) {
        String url = "https://api.openweathermap.org/data/2.5/weather?q=" + android.net.Uri.encode(city) + "&appid=" + API_KEY + "&units=metric";
        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    progressBar.setVisibility(android.view.View.GONE);
                    try {
                        cityNameText.setText(response.getString("name"));
                        JSONObject main = response.getJSONObject("main");
                        tempText.setText(String.format(Locale.getDefault(), "%.1f°C", main.getDouble("temp")));
                        humidityText.setText(String.format(Locale.getDefault(), "%d%%", main.getInt("humidity")));
                        
                        JSONObject wind = response.getJSONObject("wind");
                        windText.setText(String.format(Locale.getDefault(), "%.1f km/h", wind.getDouble("speed")));

                        descriptionText.setText(response.getJSONArray("weather").getJSONObject(0).getString("description").toUpperCase());
                    } catch (JSONException e) {
                        Log.e(TAG, "JSON Parsing error", e);
                    }
                }, error -> {
                    progressBar.setVisibility(android.view.View.GONE);
                    Log.e(TAG, "Volley error", error);
                    String message;
                    if (error.networkResponse != null) {
                        int statusCode = error.networkResponse.statusCode;
                        message = "Error: " + statusCode;
                        if (statusCode == 401) message = "Invalid API Key";
                        if (statusCode == 404) message = "City not found";
                    } else {
                        message = "Network Error - Check Internet";
                    }
                    Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show();
                });
        queue.add(request);
    }

    private void fetchForecast(String city) {
        String url = "https://api.openweathermap.org/data/2.5/forecast?q=" + android.net.Uri.encode(city) + "&appid=" + API_KEY + "&units=metric";
        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        forecastList.clear();
                        JSONArray list = response.getJSONArray("list");
                        for (int i = 0; i < list.length(); i += 8) {
                            JSONObject item = list.getJSONObject(i);
                            String date = item.getString("dt_txt").split(" ")[0];
                            String tempStr = String.format(Locale.getDefault(), "%.1f°C", item.getJSONObject("main").getDouble("temp"));
                            String desc = item.getJSONArray("weather").getJSONObject(0).getString("description");
                            forecastList.add(new ForecastModel(date, tempStr, desc));
                        }
                        forecastAdapter.notifyDataSetChanged();
                    } catch (JSONException e) {
                        Log.e(TAG, "JSON Parsing error", e);
                    }
                }, error -> Log.e(TAG, "Volley error", error));
        queue.add(request);
    }
}