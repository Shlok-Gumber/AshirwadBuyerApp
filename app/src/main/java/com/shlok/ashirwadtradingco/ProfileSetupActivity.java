package com.shlok.ashirwadtradingco;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;
import android.widget.CheckBox;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ProfileSetupActivity extends AppCompatActivity {

    private TextInputEditText ownerName, shopName, shopAddress, contactInfo;
    private CheckBox localYes, localNo;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_setup);

        ownerName = findViewById(R.id.ownerName);
        shopName = findViewById(R.id.shopName);
        shopAddress = findViewById(R.id.shopAddress);
        contactInfo = findViewById(R.id.contactInfo);
        localYes = findViewById(R.id.localYesCheckBox);
        localNo = findViewById(R.id.localNoCheckBox);

        db = FirebaseFirestore.getInstance();

        localYes.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) localNo.setChecked(false);
        });
        localNo.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) localYes.setChecked(false);
        });

        MaterialButton saveButton = findViewById(R.id.saveProfileButton);
        saveButton.setOnClickListener(v -> validateAndSave());
    }

    private void validateAndSave() {
        String name = ownerName.getText().toString().trim();
        String shop = shopName.getText().toString().trim();
        String address = shopAddress.getText().toString().trim();
        String contact = contactInfo.getText().toString().trim();

        if (name.length() < 3) {
            showToast("Enter a valid name (min 3 letters)");
            return;
        }
        if (shop.length() < 3) {
            showToast("Enter a valid shop name");
            return;
        }
        if (address.length() < 10) {
            showToast("Enter a detailed shop address");
            return;
        }
        if (!localYes.isChecked() && !localNo.isChecked()) {
            showToast("Please select if your shop is in Ahmedabad");
            return;
        }

        String cleanContact = contact.replaceAll("\\s+", "");
        if (cleanContact.startsWith("+91")) {
            cleanContact = cleanContact.substring(3);
        }

        if (!cleanContact.matches("^[0-9]{10}$")) {
            showToast("Enter a valid 10-digit contact number");
            return;
        }

        boolean isLocalAhmedabad = localYes.isChecked();

        // ✅ Save locally (profile only)
        SharedPreferences prefs = getSharedPreferences("UserProfile", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("ownerName", name);
        editor.putString("shopName", shop);
        editor.putString("shopAddress", address);
        editor.putString("contactInfo", cleanContact);
        editor.putBoolean("isProfileComplete", true);
        editor.putBoolean("isLocalAhmedabad", isLocalAhmedabad);
        editor.apply();

        String finalCleanContact = cleanContact;

        // ✅ Check if user document exists first
        db.collection("Users").document(finalCleanContact)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // ✅ Existing user → fetch messages and order history
                        String messagesData = documentSnapshot.getString("MessagesData");
                        Object orderObj = documentSnapshot.get("OrderHistoryData");

                        if (messagesData != null && !messagesData.trim().isEmpty()) {
                            SharedPreferences msgPrefs = getSharedPreferences("messages_prefs", MODE_PRIVATE);
                            msgPrefs.edit().putString("messages", messagesData).apply();
                        }

                        if (orderObj instanceof Map) {
                            @SuppressWarnings("unchecked")
                            Map<String, Object> orderMap = (Map<String, Object>) orderObj;

                            SharedPreferences orderPrefs = getSharedPreferences("order_history", MODE_PRIVATE);
                            SharedPreferences.Editor orderEditor = orderPrefs.edit();
                            orderEditor.clear(); // clear old data

                            for (Map.Entry<String, Object> entry : orderMap.entrySet()) {
                                if (entry.getValue() instanceof String) {
                                    orderEditor.putString(entry.getKey(), (String) entry.getValue());
                                }
                            }

                            orderEditor.apply();
                        }

                        showToast("Existing profile found. Data restored locally.");
                        goToMainActivity();

                    } else {
                        // ✅ New user → create document with empty data
                        Map<String, Object> userData = new HashMap<>();
                        userData.put("OrderHistoryData", new HashMap<>());
                        userData.put("MessagesData", "");

                        db.collection("Users").document(finalCleanContact)
                                .set(userData)
                                .addOnSuccessListener(aVoid -> {
                                    showToast("Profile saved to Firestore!");
                                    goToMainActivity();
                                })
                                .addOnFailureListener(e -> {
                                    showToast("Failed to save profile: " + e.getMessage());
                                });
                    }
                })
                .addOnFailureListener(e -> showToast("Failed to fetch user: " + e.getMessage()));
    }

    private void goToMainActivity() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private void showToast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
