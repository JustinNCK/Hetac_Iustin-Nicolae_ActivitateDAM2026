package com.seminar9;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class WeatherActivity extends AppCompatActivity {

    private EditText etCity;
    private Spinner spinnerDays;
    private Button btnSearchWeather;
    private TextView tvResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_weather);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.weather_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            int padding = (int) (16 * getResources().getDisplayMetrics().density);
            v.setPadding(
                    systemBars.left + padding,
                    systemBars.top + padding,
                    systemBars.right + padding,
                    systemBars.bottom + padding
            );
            return insets;
        });

        etCity = findViewById(R.id.etCity);
        spinnerDays = findViewById(R.id.spinnerDays);
        btnSearchWeather = findViewById(R.id.btnSearchWeather);
        tvResult = findViewById(R.id.tvResult);

        final List<String> variante = new ArrayList<>();
        variante.add("1 zi");
        variante.add("5 zile");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, variante);
        spinnerDays.setAdapter(adapter);

        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.myLooper());

        btnSearchWeather.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String oras = etCity.getText().toString().trim();
                if (oras.isEmpty()) {
                    Toast.makeText(WeatherActivity.this, "Introduceti numele unui oras", Toast.LENGTH_SHORT).show();
                    return;
                }

                String metoda = spinnerDays.getSelectedItemPosition() == 0 ? "1day" : "5day";

                executor.execute(new Runnable() {
                    @Override
                    public void run() {
                        HttpURLConnection conn = null;
                        HttpURLConnection connForecast = null;
                        try {
                            String link = "https://dataservice.accuweather.com/locations/v1/cities/search?q="
                                    + URLEncoder.encode(oras, "UTF-8");
                            URL url = new URL(link);
                            conn = (HttpURLConnection) url.openConnection();
                            conn.setRequestProperty("Authorization", "Bearer " + BuildConfig.ACCUWEATHER_API_KEY);

                            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                                InputStream inputStream = conn.getInputStream();
                                BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
                                StringBuilder builder = new StringBuilder("");
                                String linie = null;
                                while ((linie = reader.readLine()) != null) {
                                    builder.append(linie);
                                }
                                reader.close();

                                JSONArray vector = new JSONArray(builder.toString());
                                if (vector.length() == 0) {
                                    handler.post(new Runnable() {
                                        @Override
                                        public void run() {
                                            tvResult.setText("Orasul nu a fost gasit.");
                                        }
                                    });
                                    return;
                                }

                                JSONObject obiect = vector.getJSONObject(0);
                                String cheieOras = obiect.getString("Key");
                                Log.d("WeatherActivity", "Cheie oras: " + cheieOras);

                                handler.post(new Runnable() {
                                    @Override
                                    public void run() {
                                        Toast.makeText(WeatherActivity.this, "Cheie oras: " + cheieOras, Toast.LENGTH_SHORT).show();
                                    }
                                });

                                String linkForecast = "https://dataservice.accuweather.com/forecasts/v1/daily/"
                                        + metoda + "/" + cheieOras + "?metric=true";
                                URL urlForecast = new URL(linkForecast);
                                connForecast = (HttpURLConnection) urlForecast.openConnection();
                                connForecast.setRequestProperty("Authorization", "Bearer " + BuildConfig.ACCUWEATHER_API_KEY);

                                if (connForecast.getResponseCode() == HttpURLConnection.HTTP_OK) {
                                    InputStream isForecast = connForecast.getInputStream();
                                    BufferedReader readerForecast = new BufferedReader(new InputStreamReader(isForecast));
                                    StringBuilder builderForecast = new StringBuilder("");
                                    String linieForecast = null;
                                    while ((linieForecast = readerForecast.readLine()) != null) {
                                        builderForecast.append(linieForecast);
                                    }
                                    readerForecast.close();

                                    JSONObject object = new JSONObject(builderForecast.toString());
                                    JSONArray vectorZile = object.getJSONArray("DailyForecasts");

                                    StringBuilder rezultat = new StringBuilder();
                                    rezultat.append("Oras: ").append(oras)
                                            .append(" (cheie: ").append(cheieOras).append(")\n\n");

                                    for (int i = 0; i < vectorZile.length(); i++) {
                                        JSONObject ziObiect = vectorZile.getJSONObject(i);
                                        String data = ziObiect.getString("Date").substring(0, 10);
                                        JSONObject temperatura = ziObiect.getJSONObject("Temperature");
                                        JSONObject minim = temperatura.getJSONObject("Minimum");
                                        JSONObject maxim = temperatura.getJSONObject("Maximum");

                                        double min = minim.getDouble("Value");
                                        double max = maxim.getDouble("Value");

                                        rezultat.append("Ziua ").append(i + 1).append(" (").append(data).append("):\n")
                                                .append("Temperatura minima: ").append(min).append(" °C\n")
                                                .append("Temperatura maxima: ").append(max).append(" °C\n\n");
                                    }

                                    final String afisare = rezultat.toString();
                                    handler.post(new Runnable() {
                                        @Override
                                        public void run() {
                                            tvResult.setText(afisare);
                                        }
                                    });
                                }
                            }
                        } catch (MalformedURLException e) {
                            e.printStackTrace();
                        } catch (IOException e) {
                            e.printStackTrace();
                        } catch (JSONException e) {
                            e.printStackTrace();
                        } finally {
                            if (conn != null) {
                                conn.disconnect();
                            }
                            if (connForecast != null) {
                                connForecast.disconnect();
                            }
                        }
                    }
                });
            }
        });
    }
}
