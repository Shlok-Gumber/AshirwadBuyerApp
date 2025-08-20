package com.shlok.ashirwadtradingco;

import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import java.util.List;

public class OrderSummaryActivity extends AppCompatActivity {

    private TableLayout tableLayout;
    private TextView totalText;
    private Button placeOrderBtn;

    @SuppressWarnings("unchecked")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_summary);

        tableLayout = findViewById(R.id.tableLayout);
        totalText = findViewById(R.id.totalText);
        placeOrderBtn = findViewById(R.id.placeOrderBtn);

        List<Product> selectedProducts = (List<Product>) getIntent().getSerializableExtra("products");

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
            // TODO: send order via FCM / API / store locally
        });
    }
}
