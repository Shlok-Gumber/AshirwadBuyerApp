package com.shlok.ashirwadtradingco;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

public class OrderSummaryActivity extends AppCompatActivity {

    private TableLayout tableLayout;
    private TextView totalText;
    private Button placeOrderBtn;
    private List<Product> selectedProducts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_summary);

        tableLayout = findViewById(R.id.tableLayout);
        totalText = findViewById(R.id.totalText);
        placeOrderBtn = findViewById(R.id.placeOrderBtn);

        selectedProducts = (List<Product>) getIntent().getSerializableExtra("products");
        double grandTotal = 0;

        if (selectedProducts != null) {
            for (Product p : selectedProducts) {
                TableRow row = new TableRow(this);
                row.setPadding(10, 10, 10, 10);

                // Product Image
                ImageView img = new ImageView(this);
                Glide.with(this).load(p.getImages().get(0)).into(img);
                img.setLayoutParams(new TableRow.LayoutParams(150, 150));
                row.addView(img);

                // Product Name
                TextView name = new TextView(this);
                name.setText(p.getName());
                name.setPadding(20, 0, 20, 0);
                row.addView(name);

                // Quantity
                TextView qty = new TextView(this);
                qty.setText("Qty: " + p.getQuantity());
                qty.setPadding(20, 0, 20, 0);
                row.addView(qty);

                // Price × Quantity
                double total = p.getPrice() * p.getQuantity();
                TextView price = new TextView(this);
                price.setText("₹" + p.getPrice() + " × " + p.getQuantity() + " = ₹" + total);
                row.addView(price);

                grandTotal += total;
                tableLayout.addView(row);
            }
        }

        totalText.setText("Grand Total: ₹" + grandTotal);

        placeOrderBtn.setOnClickListener(v -> {
            saveOrderToLocalHistory(selectedProducts);
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("fcmTokens").document("seller-e3b81811f9ade36b")
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String sellerFcmToken = documentSnapshot.getString("token");
                            if (sellerFcmToken != null && !sellerFcmToken.isEmpty()) {
                                Log.d("FCM", "Seller Token: " + sellerFcmToken);
                                sendOrderToServer(sellerFcmToken);
                            } else {
                                Log.e("FCM", "Seller token is missing!");
                            }
                        } else {
                            Log.e("FCM", "Seller document not found!");
                        }
                    })
                    .addOnFailureListener(e -> Log.e("FCM", "Error fetching token", e));
        });
    }

    private void sendOrderToServer(String sellerFcmToken) {
        Toast.makeText(this, "Placing your order... Please wait.", Toast.LENGTH_LONG).show();

        JSONArray orderItemsArray = new JSONArray();
        if (selectedProducts != null) {
            for (Product p : selectedProducts) {
                JSONObject itemObj = new JSONObject();
                try {
                    itemObj.put("name", p.getName());
                    itemObj.put("quantity", p.getQuantity());
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                orderItemsArray.put(itemObj);
            }
        }

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("fcm_token", sellerFcmToken);
            jsonBody.put("order_details", orderItemsArray);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        String url = "https://ashirwad-trading-co-api.onrender.com/send-order";

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, jsonBody,
                response -> {
                    Log.d("API", "Order sent: " + response.toString());
                    Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_LONG).show();
                },
                error -> {
                    Log.e("API", "Error: " + error.toString());
                    Toast.makeText(this, "Failed to place order. Please try again.", Toast.LENGTH_LONG).show();
                }) {
            @Override
            public String getBodyContentType() {
                return "application/json";
            }
        };

        jsonObjectRequest.setRetryPolicy(new com.android.volley.DefaultRetryPolicy(
                60000,
                1,
                1.0f
        ));

        queue.add(jsonObjectRequest);
    }

    private void saveOrderToLocalHistory(List<Product> products) {
        long timestamp = System.currentTimeMillis();

        // Convert to JSON for easy storage
        Gson gson = new Gson();
        String orderJson = gson.toJson(products);

        SharedPreferences prefs = getSharedPreferences("order_history", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(String.valueOf(timestamp), orderJson);
        editor.apply();

        Log.d("OrderHistory", "Order saved locally with timestamp: " + timestamp);
    }

}
