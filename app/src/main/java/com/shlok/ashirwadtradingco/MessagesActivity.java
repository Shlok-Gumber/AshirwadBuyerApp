package com.shlok.ashirwadtradingco;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ScrollView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.messaging.FirebaseMessaging;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MessagesActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "messages_prefs";
    private static final String MESSAGES_KEY = "messages";

    private EditText messageEditText;
    private ImageButton sendMessageButton;
    private LinearLayout container;
    private ScrollView scrollview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages);

        container = findViewById(R.id.messagesContainer);
        messageEditText = findViewById(R.id.messageEditText);
        sendMessageButton = findViewById(R.id.sendMessageButton);
        scrollview = findViewById(R.id.messagesScrollView);

        ImageButton callButton = findViewById(R.id.callButton);

        callButton.setOnClickListener(v -> {
            String phoneNumber = "9725041185";
            makePhoneCall(phoneNumber);
        });

        // Load old messages
        loadMessages();

        sendMessageButton.setOnClickListener(v -> {
            String msg = messageEditText.getText().toString().trim();
            if (!msg.isEmpty()) {
                sendMessageToSeller(msg);

                saveMessageLocally(msg);

                container.removeAllViews();
                loadMessages();

                messageEditText.setText("");
            }
        });
    }

    private void loadMessages() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String allMessages = prefs.getString(MESSAGES_KEY, "");
        if (allMessages.isEmpty()) return;

        String[] messages = allMessages.split("\n");

        for (int i = 0; i < messages.length; i++) {
            String msg = messages[i];
            if (msg.trim().isEmpty()) continue;

            int idx = msg.lastIndexOf("(");
            String messageText = (idx > 0) ? msg.substring(0, idx).trim() : msg;
            String timeText = (idx > 0) ? msg.substring(idx) : "";

            addMessageToUI(messageText + "\n" + timeText, messageText.startsWith("You:"));
        }

        scrollview.post(() -> scrollview.fullScroll(LinearLayout.FOCUS_DOWN));
    }

    // 🔹 Save with full format (already fine, no change)
    private void saveMessageLocally(String msg) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String oldMessages = prefs.getString(MESSAGES_KEY, "");

        long timestamp = System.currentTimeMillis();
        SimpleDateFormat time = new SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault());
        String finalTime = time.format(new Date(timestamp));

        String newEntry = "You: " + msg + " (" + finalTime + ")" + "\n";
        String updatedMessages = oldMessages.isEmpty() ? newEntry : oldMessages + "\n" + newEntry;

        prefs.edit().putString(MESSAGES_KEY, updatedMessages).apply();
        saveMessageToFirestore(newEntry);
    }

    // 🔹 When adding new message immediately
    private void addMessageToUI(String text, boolean isUser) {
        TextView messageView = new TextView(this);
        messageView.setPadding(16, 16, 16, 16);
        messageView.setLineSpacing(6f, 1.0f);
        messageView.setTextColor(Color.WHITE);
        messageView.setMaxWidth(getResources().getDisplayMetrics().widthPixels / 2);

        if (isUser) {
            messageView.setText(text);
        } else {
            text = "Seller: " + text;
            messageView.setText(text);
        }

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(16, 8, 16, 8);

        if (isUser) {
            params.gravity = android.view.Gravity.END;
            messageView.setBackgroundResource(R.drawable.message_sent);
        } else {
            params.gravity = android.view.Gravity.START;
            messageView.setBackgroundResource(R.drawable.message_received);
        }

        messageView.setLayoutParams(params);

        container.addView(messageView);

        scrollview.post(() -> scrollview.fullScroll(LinearLayout.FOCUS_DOWN));
    }

    private void sendMessageToSeller(String msgText) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("fcmTokens").document("seller-15593b9aaae8cf09")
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
                                            json.put("contact_info", prefs.getString("contactInfo", ""));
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

    private void makePhoneCall(String phoneNumber) {
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.CALL_PHONE)
                == PackageManager.PERMISSION_GRANTED) {

            Intent intent = new Intent(Intent.ACTION_CALL);
            intent.setData(Uri.parse("tel:" + phoneNumber));
            startActivity(intent);

        } else {

            ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.CALL_PHONE}, 1);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 1) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permission granted. Please tap again to call.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Permission denied. Cannot make calls.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void saveMessageToFirestore(String msg) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        SharedPreferences prefs = getSharedPreferences("UserProfile", MODE_PRIVATE);
        String contactInfo = prefs.getString("contactInfo", null);

        if (contactInfo == null || contactInfo.isEmpty()) {
            Log.e("MessagesOrder", "No contact info found, cannot save order!");
            return;
        }

        String docId = contactInfo;

        db.collection("Users").document(docId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    String messageList = "";

                    if (documentSnapshot.exists()) {
                        String existingMessages = documentSnapshot.getString("MessagesData");
                        if (existingMessages != null) {
                            messageList = existingMessages;
                        }
                    }

                    messageList += msg;

                    Map<String, Object> payload = new HashMap<>();
                    payload.put("MessagesData", messageList);

                    db.collection("Users").document(docId)
                            .set(payload, SetOptions.merge())
                            .addOnSuccessListener(aVoid ->
                                    Log.d("FirestoreOrder", "Order added successfully for user: " + docId))
                            .addOnFailureListener(e ->
                                    Log.e("FirestoreOrder", "Failed to add order", e));
                })
                .addOnFailureListener(e -> Log.e("FirestoreOrder", "Failed to fetch user document", e));
    }

}
