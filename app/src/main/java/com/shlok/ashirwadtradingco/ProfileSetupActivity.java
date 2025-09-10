package com.shlok.ashirwadtradingco;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;
import android.widget.CheckBox;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class ProfileSetupActivity extends AppCompatActivity {

    private TextInputEditText ownerName, shopName, shopAddress, contactInfo;
    private CheckBox localYes, localNo;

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

        // ✅ Validations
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

        SharedPreferences prefs = getSharedPreferences("UserProfile", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("ownerName", name);
        editor.putString("shopName", shop);
        editor.putString("shopAddress", address);
        editor.putString("contactInfo", cleanContact);
        editor.putBoolean("isProfileComplete", true);
        editor.putBoolean("isLocalAhmedabad", isLocalAhmedabad);
        editor.apply();

        showToast("Profile Saved!");

        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private void showToast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
