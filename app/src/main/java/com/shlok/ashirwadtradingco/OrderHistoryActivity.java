package com.shlok.ashirwadtradingco;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class OrderHistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private OrderHistoryAdapter adapter;
    private List<OrderHistoryItem> orderList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        recyclerView = findViewById(R.id.orderHistoryRecycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadOrders();
    }

    private void loadOrders() {
        SharedPreferences prefs = getSharedPreferences("order_history", MODE_PRIVATE);
        Map<String, ?> allOrders = prefs.getAll();

        Gson gson = new Gson();
        for (Map.Entry<String, ?> entry : allOrders.entrySet()) {
            String key = entry.getKey();

            // ✅ Skip any key that isn't a valid timestamp (e.g., "OrderHistoryData")
            try {
                long timestamp = Long.parseLong(key);
                String orderJson = (String) entry.getValue();

                Type listType = new TypeToken<List<Product>>() {}.getType();
                List<Product> products = gson.fromJson(orderJson, listType);

                orderList.add(new OrderHistoryItem(timestamp, products));
            } catch (NumberFormatException e) {
                Log.w("OrderHistory", "Skipping non-timestamp key: " + key);
            }
        }

        adapter = new OrderHistoryAdapter(orderList, this);
        recyclerView.setAdapter(adapter);
    }
}

