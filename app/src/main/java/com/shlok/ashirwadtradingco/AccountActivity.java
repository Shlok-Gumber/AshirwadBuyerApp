package com.shlok.ashirwadtradingco;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class AccountActivity extends AppCompatActivity {

    private TextView nameValue, shopValue, addressValue, contactValue;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account);

        prefs = getSharedPreferences("UserProfile", MODE_PRIVATE);

        nameValue = findViewById(R.id.tvOwnerName);
        shopValue = findViewById(R.id.tvShopName);
        addressValue = findViewById(R.id.tvShopAddress);
        contactValue = findViewById(R.id.tvContactNumber);
        Button editButton = findViewById(R.id.editButton);

        loadProfile();

        editButton.setOnClickListener(v -> showEditDialog());
    }

    private void loadProfile() {
        nameValue.setText(prefs.getString("ownerName", "Not set"));
        shopValue.setText(prefs.getString("shopName", "Not set"));
        addressValue.setText(prefs.getString("shopAddress", "Not set"));
        contactValue.setText(prefs.getString("contactInfo", "Not set"));
    }

    private void showEditDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.DialogButtonStyle);

        // Inflate custom view for editing
        final android.view.View view = getLayoutInflater().inflate(R.layout.dialog_edit_profile, null);
        builder.setView(view);

        EditText editName = view.findViewById(R.id.editOwnerName);
        EditText editShop = view.findViewById(R.id.editShopName);
        EditText editAddress = view.findViewById(R.id.editShopAddress);
        EditText editContact = view.findViewById(R.id.editContactInfo);

        // Pre-fill current values
        editName.setText(prefs.getString("ownerName", ""));
        editShop.setText(prefs.getString("shopName", ""));
        editAddress.setText(prefs.getString("shopAddress", ""));
        editContact.setText(prefs.getString("contactInfo", ""));

        builder.setPositiveButton("Save", (dialog, which) -> {
            String name = editName.getText().toString().trim();
            String shop = editShop.getText().toString().trim();
            String address = editAddress.getText().toString().trim();
            String contact = editContact.getText().toString().trim();

            // Validations (same as ProfileSetupActivity)
            if (name.length() < 3) {
                toast("Enter valid name (min 3 letters)");
                return;
            }
            if (shop.length() < 3) {
                toast("Enter valid shop name");
                return;
            }
            if (address.length() < 10) {
                toast("Enter detailed address");
                return;
            }
            String cleanContact = contact.replaceAll("\\s+", "");
            if (cleanContact.startsWith("+91")) cleanContact = cleanContact.substring(3);
            if (!cleanContact.matches("^[0-9]{10}$")) {
                toast("Enter valid 10-digit contact");
                return;
            }

            // Save changes
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("ownerName", name);
            editor.putString("shopName", shop);
            editor.putString("shopAddress", address);
            editor.putString("contactInfo", cleanContact);
            editor.apply();

            toast("Details updated!");
            loadProfile();
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
