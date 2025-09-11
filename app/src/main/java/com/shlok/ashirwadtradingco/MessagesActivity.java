package com.shlok.ashirwadtradingco;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MessagesActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "messages_prefs";
    private static final String MESSAGES_KEY = "messages";

    private EditText messageEditText;
    private ImageButton sendMessageButton;
    private LinearLayout container;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages);

        container = findViewById(R.id.messagesContainer);
        messageEditText = findViewById(R.id.messageEditText);
        sendMessageButton = findViewById(R.id.sendMessageButton);

        // Load old messages
        loadMessages();

        // Send message on click
        sendMessageButton.setOnClickListener(v -> {
            String msg = messageEditText.getText().toString().trim();
            if (!msg.isEmpty()) {
                sendMessageToSeller(msg);
                messageEditText.setText(""); // clear after sending
            }
        });
    }

    private void loadMessages() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String allMessages = prefs.getString(MESSAGES_KEY, "No messages yet.");
        String[] messages = allMessages.split("\n");

        for (int i = messages.length - 1; i >= 0; i--) {
            String msg = messages[i];
            if (msg.trim().isEmpty()) continue;

            int idx = msg.lastIndexOf("(");
            String messageText = (idx > 0) ? msg.substring(0, idx).trim() : msg;
            String timeText = (idx > 0) ? msg.substring(idx) : "";

            TextView messageView = new TextView(this);
            messageView.setText("Message: " + messageText + "\n" + timeText);
            messageView.setTextColor(Color.WHITE);
            messageView.setTextSize(16f);
            messageView.setTypeface(null, Typeface.BOLD);
            messageView.setPadding(16, 16, 16, 16);
            messageView.setLineSpacing(6f, 1.0f);

            container.addView(messageView);
        }
    }

    private void sendMessageToSeller(String msgText) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("fcmTokens").document("seller-e3b81811f9ade36b")
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String sellerFcmToken = documentSnapshot.getString("token");
                        if (sellerFcmToken != null && !sellerFcmToken.isEmpty()) {

                            FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
                                if (task.isSuccessful()) {
                                    String buyerFcmToken = task.getResult();

                                    new Thread(() -> {
                                        try {
                                            URL url = new URL("https://ashirwad-trading-co-api.onrender.com/send-message-to-seller");
                                            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                                            conn.setRequestMethod("POST");
                                            conn.setRequestProperty("Content-Type", "application/json");
                                            conn.setDoOutput(true);

                                            JSONObject json = new JSONObject();
                                            SharedPreferences prefs = getSharedPreferences("UserProfile", MODE_PRIVATE);
                                            json.put("shop_name", prefs.getString("shopName", ""));
                                            json.put("buyer_fcm_token", buyerFcmToken);
                                            json.put("seller_fcm_token", sellerFcmToken);
                                            json.put("message_text", msgText);

                                            try (OutputStream os = conn.getOutputStream()) {
                                                os.write(json.toString().getBytes());
                                                os.flush();
                                            }

                                            int responseCode = conn.getResponseCode();
                                            runOnUiThread(() -> {
                                                if (responseCode == 200) {
                                                    Toast.makeText(this, "Message sent!", Toast.LENGTH_SHORT).show();
                                                } else {
                                                    Toast.makeText(this, "Failed to send", Toast.LENGTH_SHORT).show();
                                                }
                                            });
                                        } catch (Exception e) {
                                            e.printStackTrace();
                                        }
                                    }).start();
                                } else {
                                    Toast.makeText(this, "Failed to get buyer token", Toast.LENGTH_SHORT).show();
                                }
                            });
                        }
                    }
                });
    }

}
