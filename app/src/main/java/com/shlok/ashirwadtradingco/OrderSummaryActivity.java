package com.shlok.ashirwadtradingco;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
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
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
                row.setPadding(16, 16, 16, 16); // padding around row
                row.setGravity(Gravity.CENTER_VERTICAL);

                // Product Image
                ImageView img = new ImageView(this);
                Glide.with(this).load(p.getImages().get(0)).into(img);
                TableRow.LayoutParams imgParams = new TableRow.LayoutParams(180, 180);
                imgParams.setMargins(16, 0, 24, 0);
                img.setLayoutParams(imgParams);
                row.addView(img);

                // Container for texts
                LinearLayout textContainer = new LinearLayout(this);
                textContainer.setOrientation(LinearLayout.VERTICAL);
                textContainer.setGravity(Gravity.CENTER_VERTICAL);

                // Product Name
                TextView name = new TextView(this);
                name.setText(p.getName());
                name.setTextColor(Color.WHITE);
                name.setTextSize(18f); // bigger font
                name.setTypeface(null, Typeface.BOLD);
                name.setEllipsize(TextUtils.TruncateAt.END);
                name.setSingleLine(false);
                name.setMaxLines(2);
                name.setLineSpacing(6f, 1.0f);
                textContainer.addView(name);

                // Quantity
                TextView qty = new TextView(this);
                qty.setText("Quantity : " + p.getQuantity() + " " + p.getUnit());
                qty.setTextColor(Color.LTGRAY);
                qty.setTextSize(16f);
                qty.setPadding(0, 8, 0, 0); // 👈 little space on top
                textContainer.addView(qty);

                int total = 0;
                String unit = p.getUnit();

                switch (unit) {

                    case "Pcs":
                        total = p.getPriceforPcs() * p.getQuantity();
                        break;
                    case "Dz":
                        total = p.getPriceforDz() * p.getQuantity();
                        break;
                    case "Bags":
                        total = p.getPriceforBags() * p.getQuantity();
                        break;
                    case "Cr":
                        total = p.getPriceforCr() * p.getQuantity();
                        break;
                }

                TextView price = new TextView(this);
                price.setText("Price : ₹" + total);
                price.setTextColor(Color.LTGRAY);
                price.setTextSize(16f);
                price.setPadding(0, 8, 0, 0); // 👈 little space on top
                textContainer.addView(price);

                // Add text container to row
                row.addView(textContainer);

                grandTotal += total;
                tableLayout.addView(row);
            }
        }


        totalText.setText("Grand Total: ₹" + grandTotal);

        placeOrderBtn.setOnClickListener(v -> {
            saveOrderToLocalHistory(selectedProducts);
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("fcmTokens").document("seller-15593b9aaae8cf09")
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String sellerFcmToken = documentSnapshot.getString("token");
                            if (sellerFcmToken != null && !sellerFcmToken.isEmpty()) {
                                Log.d("FCM", "Seller Token: " + sellerFcmToken);

                                FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
                                    if (!task.isSuccessful()) {
                                        Log.w("FCM", "Fetching FCM registration token failed", task.getException());
                                        return;
                                    }
                                    String buyerFcmToken = task.getResult();
                                    Log.d("FCM", "Buyer Token: " + buyerFcmToken);
                                    sendOrderToServer(sellerFcmToken, buyerFcmToken);
                                });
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

    private void sendOrderToServer(String sellerFcmToken, String buyerFcmToken) {
        Toast.makeText(this, "Placing your order... Please wait.", Toast.LENGTH_LONG).show();

        JSONArray orderItemsArray = new JSONArray();
        if (selectedProducts != null) {
            for (Product p : selectedProducts) {
                JSONObject itemObj = new JSONObject();
                try {
                    itemObj.put("name", p.getName());
                    itemObj.put("quantity", p.getQuantity());
                    itemObj.put("unit", p.getUnit());
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                orderItemsArray.put(itemObj);
            }
        }

        JSONObject jsonBody = new JSONObject();
        SharedPreferences prefs = getSharedPreferences("UserProfile", MODE_PRIVATE);
        String shopName = prefs.getString("shopName", "N/A");
        String ownerName = prefs.getString("ownerName", "N/A");
        String contactInfo = prefs.getString("contactInfo", "N/A");
        String shopAddress = prefs.getString("shopAddress", "N/A");

        try {
            jsonBody.put("fcm_token", sellerFcmToken);
            jsonBody.put("buyer_fcm_token", buyerFcmToken);
            jsonBody.put("order_details", orderItemsArray);
            jsonBody.put("shop_name", shopName);
            jsonBody.put("owner_name", ownerName);
            jsonBody.put("contact_info", contactInfo);
            jsonBody.put("shop_address", shopAddress);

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

        Gson gson = new Gson();
        String orderJson = gson.toJson(products);

        // Save locally (unchanged)
        SharedPreferences prefs = getSharedPreferences("order_history", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(String.valueOf(timestamp), orderJson);
        editor.apply();

        Log.d("OrderHistory", "Order saved locally with timestamp: " + timestamp);

        // Save same data into Firestore under Users/{phone}.OrderHasToData
        saveOrderToFirestore(products);
    }

    private void saveOrderToFirestore(List<Product> products) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        SharedPreferences prefs = getSharedPreferences("UserProfile", MODE_PRIVATE);
        String contactInfo = prefs.getString("contactInfo", null);

        if (contactInfo == null || contactInfo.isEmpty()) {
            Log.e("FirestoreOrder", "No contact info found, cannot save order!");
            return;
        }

        long timestamp = System.currentTimeMillis();
        Gson gson = new Gson();
        String orderJson = gson.toJson(products);

        db.collection("Users").document(contactInfo)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    Map<String, Object> allOrders = new HashMap<>();

                    if (documentSnapshot.exists()) {
                        // Try to get existing map
                        Map<String, Object> existing = (Map<String, Object>) documentSnapshot.get("OrderHistoryData");
                        if (existing != null) {
                            allOrders.putAll(existing);
                        }
                    }

                    allOrders.put(String.valueOf(timestamp), orderJson);

                    Map<String, Object> payload = new HashMap<>();
                    payload.put("OrderHistoryData", allOrders);

                    db.collection("Users").document(contactInfo)
                            .set(payload, SetOptions.merge())
                            .addOnSuccessListener(aVoid -> {
                                Log.d("FirestoreOrder", "✅ Order added successfully for user: " + contactInfo);
                            })
                            .addOnFailureListener(e -> {
                                Log.e("FirestoreOrder", "❌ Failed to add order", e);
                            });
                })
                .addOnFailureListener(e -> Log.e("FirestoreOrder", "❌ Failed to fetch user document", e));
    }

}
