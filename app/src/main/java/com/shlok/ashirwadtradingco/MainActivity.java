package com.shlok.ashirwadtradingco;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.provider.Settings;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import androidx.core.splashscreen.SplashScreen;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private boolean isFabOpen = false;
    private Button orderHistoryButton, messageButton, accountButton;
    private FloatingActionButton fabMain;
    private volatile boolean isCatalogLoaded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate started");

        setContentView(R.layout.activity_main);

        SharedPreferences prefs = getSharedPreferences("UserProfile", MODE_PRIVATE);
        boolean isProfileComplete = prefs.getBoolean("isProfileComplete", false);

        if (!isProfileComplete) {
            Intent intent = new Intent(this, ProfileSetupActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        fabMain = findViewById(R.id.fabMain);
        messageButton = findViewById(R.id.messageButton);
        orderHistoryButton = findViewById(R.id.orderHistoryButton);
        accountButton = findViewById(R.id.accountButton);

        orderHistoryButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, OrderHistoryActivity.class);
            startActivity(intent);
        });

        messageButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MessagesActivity.class);
            startActivity(intent);
        });

        accountButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AccountActivity.class);
            startActivity(intent);
        });

        fabMain.setOnClickListener(v -> toggleFabMenu());

        if (!isConnected()) {
            showNoInternetDialog();
            return;
        }

        // Show your custom splash screen with FLAG_ACTIVITY_NO_ANIMATION to prevent flicker
        Intent splashIntent = new Intent(MainActivity.this, SplashActivity.class);
        splashIntent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
        startActivity(splashIntent);

        recyclerView.setVisibility(View.GONE);

        String catalogUrl = "https://raw.githubusercontent.com/Shlok-Gumber/Ashirwad_Catalog/master/catalog.json";

        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder()
                .url(catalogUrl)
                .build();

        Log.d(TAG, "Starting catalog download from: " + catalogUrl);

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Failed to download catalog.json", e);
                runOnUiThread(() -> {
                    Toast.makeText(MainActivity.this, "Failed to load catalog", Toast.LENGTH_SHORT).show();
                    isCatalogLoaded = true;
                    // Send broadcast that catalog loading is done (even if failed)
                    Intent catalogIntent = new Intent("CATALOG_LOADED");
                    sendBroadcast(catalogIntent);
                    Log.d(TAG, "Broadcast sent: CATALOG_LOADED (failure)");
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                Log.d(TAG, "Catalog response received");

                if (response.isSuccessful()) {
                    String json = response.body().string();

                    Gson gson = new Gson();
                    Type listType = new TypeToken<List<Product>>() {}.getType();
                    List<Product> productList = gson.fromJson(json, listType);
                    Log.d(TAG, "Catalog parsed. Products count: " + productList.size());

                    SharedPreferences prefs = getSharedPreferences("UserProfile", MODE_PRIVATE);
                    boolean isLocal = prefs.getBoolean("isLocalAhmedabad", true);

                    for (Product p : productList) {
                        if (isLocal) {
                            p.setPrice(p.getPriceLocal());
                        } else {
                            p.setPrice(p.getPriceNonLocal());
                        }
                    }

                    runOnUiThread(() -> {
                        recyclerView.setVisibility(View.VISIBLE);

                        adapter = new ProductAdapter(MainActivity.this, productList);
                        recyclerView.setAdapter(adapter);

                        androidx.appcompat.widget.SearchView searchView = findViewById(R.id.searchView);

                        searchView.setIconifiedByDefault(false);

                        int id = searchView.getContext().getResources()
                                .getIdentifier("android:id/search_src_text", null, null);
                        TextView textView = searchView.findViewById(id);
                        if (textView != null) {
                            textView.setTextColor(Color.WHITE);
                            textView.setHintTextColor(Color.GRAY);
                        }

                        int magId = searchView.getContext().getResources()
                                .getIdentifier("android:id/search_mag_icon", null, null);
                        ImageView magImage = searchView.findViewById(magId);
                        if (magImage != null) {
                            magImage.setColorFilter(Color.WHITE);
                        }

                        searchView.setOnQueryTextListener(new androidx.appcompat.widget.SearchView.OnQueryTextListener() {
                            @Override
                            public boolean onQueryTextSubmit(String query) {
                                adapter.filter(query);
                                return true;
                            }

                            @Override
                            public boolean onQueryTextChange(String newText) {
                                adapter.filter(newText);
                                return true;
                            }
                        });

                        findViewById(R.id.submitButton).setOnClickListener(v -> {
                            List<Product> selectedItems = adapter.getSelectedProducts();
                            if (selectedItems.isEmpty()) {
                                Toast.makeText(MainActivity.this, "No items selected!", Toast.LENGTH_SHORT).show();
                            } else {
                                Intent intent = new Intent(MainActivity.this, OrderSummaryActivity.class);
                                intent.putExtra("products", new ArrayList<>(selectedItems));
                                startActivity(intent);
                            }
                        });

                        isCatalogLoaded = true;

                        // Send broadcast that catalog is loaded
                        Intent catalogIntent = new Intent("CATALOG_LOADED");
                        sendBroadcast(catalogIntent);
                        Log.d(TAG, "Broadcast sent: CATALOG_LOADED (success)");
                    });
                } else {
                    Log.e(TAG, "Catalog download failed. Response code: " + response.code());
                    runOnUiThread(() -> {
                        Toast.makeText(MainActivity.this, "Error: " + response.code(), Toast.LENGTH_SHORT).show();
                        isCatalogLoaded = true;

                        Intent catalogIntent = new Intent("CATALOG_LOADED");
                        sendBroadcast(catalogIntent);
                        Log.d(TAG, "Broadcast sent: CATALOG_LOADED (error)");
                    });
                }
            }
        });

        OkHttpClient newClient = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build();

        String url = "https://ashirwad-trading-co-api.onrender.com/";

        Request wakeupRequest = new Request.Builder()
                .url(url)
                .build();

        newClient.newCall(wakeupRequest).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Wake-up ping failed", e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    Log.d(TAG, "Wake-up ping successful: " + response.body().string());
                } else {
                    Log.e(TAG, "Wake-up ping error: " + response.code());
                }
                response.close();
            }
        });
    }

    private boolean isConnected() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        return activeNetwork != null && activeNetwork.isConnected();
    }

    private void showNoInternetDialog() {
        new AlertDialog.Builder(this)
                .setTitle("No Internet Connection")
                .setMessage("Please connect to the internet to continue.")
                .setPositiveButton("Open Settings", (dialog, which) -> {
                    startActivity(new Intent(Settings.ACTION_WIRELESS_SETTINGS));
                })
                .setCancelable(false)
                .show();
    }

    private void toggleFabMenu() {
        if (isFabOpen) {
            hideButton(orderHistoryButton);
            hideButton(messageButton);
            hideButton(accountButton);
            isFabOpen = false;
        } else {
            showButton(messageButton);
            showButton(orderHistoryButton);
            showButton(accountButton);
            isFabOpen = true;
        }
    }

    private void showButton(View button) {
        button.setVisibility(View.VISIBLE);
        button.setAlpha(0f);
        button.setTranslationY(100f);
        button.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(200)
                .start();
    }

    private void hideButton(View button) {
        button.animate()
                .alpha(0f)
                .translationY(100f)
                .setDuration(200)
                .withEndAction(() -> button.setVisibility(View.GONE))
                .start();
    }

    @Override
    public void onPause () {
        super.onPause();

        hideButton(orderHistoryButton);
        hideButton(messageButton);
        hideButton(accountButton);
        isFabOpen = false;

    }
}
