package com.example.weather;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.android.gms.location.*;
import com.squareup.picasso.Picasso;
import retrofit2.*;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    EditText editCity;
    ImageView btnSearch, imgWeather;
    TextView txtTemp, txtHumidity, txtWind, txtCondition, txtCity;
    ProgressBar progressBar;

    FusedLocationProviderClient fusedLocationClient;

    String apiKey = "11c11fa0b379056091fd9cd0af76dfb8";

    private static final int LOCATION_PERMISSION_CODE = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editCity = findViewById(R.id.editCity);
        btnSearch = findViewById(R.id.btnSearch);
        imgWeather = findViewById(R.id.imgWeather);
        txtTemp = findViewById(R.id.txtTemp);
        txtHumidity = findViewById(R.id.txtHumidity);
        txtWind = findViewById(R.id.txtWind);
        txtCondition = findViewById(R.id.txtCondition);
        txtCity = findViewById(R.id.txtCity);
        progressBar = findViewById(R.id.progressBar);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        checkLocationPermission();

        btnSearch.setOnClickListener(v -> {
            String city = editCity.getText().toString().trim();
            if (city.isEmpty()) {
                Toast.makeText(this, "Enter City", Toast.LENGTH_SHORT).show();
            } else {
                fetchWeatherByCity(city);
            }
        });
    }

    private void checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_CODE);
        } else {
            getCurrentLocationWeather();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_CODE &&
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            getCurrentLocationWeather();
        }
    }

    private void getCurrentLocationWeather() {

        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        fetchWeatherByLocation(
                                location.getLatitude(),
                                location.getLongitude()
                        );
                    }
                });
    }

    private ApiService getApiService() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.openweathermap.org/data/2.5/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        return retrofit.create(ApiService.class);
    }

    private void fetchWeatherByCity(String city) {

        progressBar.setVisibility(View.VISIBLE);

        getApiService().getWeatherByCity(city, apiKey, "metric")
                .enqueue(new Callback<WeatherResponse>() {
                    @Override
                    public void onResponse(Call<WeatherResponse> call,
                                           Response<WeatherResponse> response) {

                        progressBar.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null) {
                            updateUI(response.body());
                        } else {
                            Toast.makeText(MainActivity.this,
                                    "Error: " + response.code(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<WeatherResponse> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(MainActivity.this,
                                "Network Error",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void fetchWeatherByLocation(double lat, double lon) {

        progressBar.setVisibility(View.VISIBLE);

        getApiService().getWeatherByLocation(lat, lon, apiKey, "metric")
                .enqueue(new Callback<WeatherResponse>() {
                    @Override
                    public void onResponse(Call<WeatherResponse> call,
                                           Response<WeatherResponse> response) {

                        progressBar.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null) {
                            updateUI(response.body());
                        }
                    }

                    @Override
                    public void onFailure(Call<WeatherResponse> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                    }
                });
    }

    private void updateUI(WeatherResponse data) {


        txtTemp.setAlpha(0f);
        txtTemp.animate().alpha(1f).setDuration(800);

        if (data == null) return;

        if (data.name != null)
            txtCity.setText(data.name);

        if (data.main != null) {
            txtTemp.setText(data.main.temp + " °C");
            txtHumidity.setText("Humidity: " + data.main.humidity + "%");
        }

        if (data.wind != null) {
            txtWind.setText("Wind: " + data.wind.speed + " m/s");
        }

        if(data.weather != null && !data.weather.isEmpty()) {

            String icon = data.weather.get(0).icon;

            if(icon != null && !icon.isEmpty()) {

                String iconUrl = "https://openweathermap.org/img/w/"
                        + icon + ".png";
                Picasso.get()
                        .load(iconUrl)
                        .error(R.drawable.ic_launcher_foreground)
                        .into(imgWeather);
            }
        }


    }
}