package com.shlok.ashirwadtradingco;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private RecyclerView recyclerView;
    private ProductAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate started");
        setContentView(R.layout.activity_main);

        FirebaseApp.initializeApp(this);
        Log.d(TAG, "Firebase initialized: " + (FirebaseApp.getApps(this).size() > 0));

        FirebaseMessaging.getInstance().deleteToken()
                .addOnCompleteListener(deleteTask -> {
                    if (deleteTask.isSuccessful()) {
                        Log.d(TAG, "Old FCM token deleted");

                        // Now fetch a new token
                        FirebaseMessaging.getInstance().getToken()
                                .addOnCompleteListener(tokenTask -> {
                                    Log.d(TAG, "Fetching new token...");
                                    if (!tokenTask.isSuccessful()) {
                                        Log.w(TAG, "Fetching FCM registration token failed", tokenTask.getException());
                                        return;
                                    }
                                    String token = tokenTask.getResult();
                                    Log.d(TAG, "✅ Device FCM Token: " + token);
                                });

                    } else {
                        Log.w(TAG, "Failed to delete old token", deleteTask.getException());
                    }
                });


        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        Log.d(TAG, "RecyclerView and LayoutManager set");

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
                runOnUiThread(() ->
                        Toast.makeText(MainActivity.this, "Failed to load catalog", Toast.LENGTH_SHORT).show()
                );
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                Log.d(TAG, "Catalog response received");

                if (response.isSuccessful()) {
                    String json = response.body().string();
                    Log.d(TAG, "Catalog JSON: " + json.substring(0, Math.min(json.length(), 200))); // Log first 200 chars

                    Gson gson = new Gson();
                    Type listType = new TypeToken<List<Product>>() {}.getType();
                    List<Product> productList = gson.fromJson(json, listType);
                    Log.d(TAG, "Catalog parsed. Products count: " + productList.size());

                    runOnUiThread(() -> {
                        Log.d(TAG, "Updating UI with catalog data");
                        adapter = new ProductAdapter(MainActivity.this, productList);
                        recyclerView.setAdapter(adapter);
                        Log.d(TAG, "Adapter set");

                        findViewById(R.id.submitButton).setOnClickListener(v -> {
                            List<Product> selectedItems = adapter.getSelectedProducts(); // implement in adapter
                            if (selectedItems.isEmpty()) {
                                Toast.makeText(MainActivity.this, "No items selected!", Toast.LENGTH_SHORT).show();
                            } else {
                                Intent intent = new Intent(MainActivity.this, OrderSummaryActivity.class);
                                intent.putExtra("products", new ArrayList<>(selectedItems)); // ✅ send list
                                startActivity(intent);
                            }
                        });
                    });
                } else {
                    Log.e(TAG, "Catalog download failed. Response code: " + response.code());
                    runOnUiThread(() ->
                            Toast.makeText(MainActivity.this, "Error: " + response.code(), Toast.LENGTH_SHORT).show()
                    );
                }
            }
        });
    }
}
