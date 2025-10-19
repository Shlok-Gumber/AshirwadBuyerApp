package com.shlok.ashirwadtradingco;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.text.Html;
import android.text.InputType;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    private final List<Product> productList;
    private final List<Product> fullList;
    private final Set<Integer> selectedPositions = new HashSet<>();
    private final Context context;

    public ProductAdapter(Context context, List<Product> productList) {
        this.productList = productList;
        this.context = context;
        this.fullList = new ArrayList<>(productList);
    }

    public List<Product> getSelectedProducts() {
        List<Product> selectedItems = new ArrayList<>();
        for (int position : selectedPositions) {
            selectedItems.add(productList.get(position));
        }
        return selectedItems;
    }

    @NonNull
    @Override
    public ProductAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductAdapter.ViewHolder holder, int position) {
        Product product = productList.get(position);

        // --- Image ---
        Glide.with(context)
                .load(product.getImages().get(0))
                .into(holder.imageView);

        holder.nameText.setText(product.getName());
        holder.priceText.setText("Click to Know More");

        holder.select.setOnCheckedChangeListener(null);
        holder.select.setChecked(selectedPositions.contains(holder.getAdapterPosition()));

        holder.select.setOnCheckedChangeListener((buttonView, isChecked) -> {
            int currentPos = holder.getAdapterPosition();
            if (currentPos == RecyclerView.NO_POSITION) return;

            Product currentProduct = productList.get(currentPos);

            if (isChecked) {
                selectedPositions.add(currentPos);
                showQuantityDialog(context, currentProduct);
            } else {
                selectedPositions.remove(currentPos);
            }
            notifyItemChanged(currentPos);
        });

        holder.itemView.setOnClickListener(v -> {
            if (!holder.select.isPressed()) {
                showProductDialog(context, product);
            }
        });

    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        View overlay;
        TextView nameText;
        TextView priceText;
        CheckBox select;

        public ViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.productImage);
            overlay = itemView.findViewById(R.id.selectionOverlay);
            nameText = itemView.findViewById(R.id.productName);
            priceText = itemView.findViewById(R.id.productPrice);
            select = itemView.findViewById(R.id.productSelect);
        }
    }

    private void showProductDialog(Context context, Product product) {
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_product_details, null);

        ViewPager2 viewPager = dialogView.findViewById(R.id.viewPager);
        TextView imageCounter = dialogView.findViewById(R.id.imageCounter);
        TextView name = dialogView.findViewById(R.id.productName);
        TextView price = dialogView.findViewById(R.id.productPrice);
        TextView desc = dialogView.findViewById(R.id.productDescription);

        name.setText(product.getName());

        price.setText("Pcs: " + " ₹ " + product.getPriceforPcs() + "\n"
                + "Dz: " + " ₹ " + product.getPriceforDz() + "\n"
                + "Bags: " + " ₹ " + product.getPriceforBags() + "\n"
                + "Cr: " + " ₹ " + product.getPriceforCr());

        desc.setText(product.getDescription());

        ImageSliderAdapter sliderAdapter = new ImageSliderAdapter(context, product.getImages());
        viewPager.setAdapter(sliderAdapter);

        // Initialize counter to 1/N
        int totalImages = product.getImages().size();
        imageCounter.setText("1/" + totalImages);

        // Change counter on swipe
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                imageCounter.setText((position + 1) + "/" + totalImages);
            }
        });

        TextView title = new TextView(context);
        title.setText("Product Details");
        title.setTextSize(20);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 40, 0, 20);

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setCustomTitle(title);
        builder.setView(dialogView);
        builder.setPositiveButton("Close", null);

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.BLACK));
        }

        dialog.show();

    }

    private void showQuantityDialog(Context context, Product product) {
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_quantity_selector, null);

        ImageView imageView = dialogView.findViewById(R.id.dialogProductImage);
        TextView nameText = dialogView.findViewById(R.id.dialogProductName);
        TextView priceText = dialogView.findViewById(R.id.dialogProductPrice);
        TextView quantityText = dialogView.findViewById(R.id.dialogQuantityText);
        TextView btnMinus = dialogView.findViewById(R.id.dialogBtnMinus);
        TextView btnPlus = dialogView.findViewById(R.id.dialogBtnPlus);
        Spinner unitSpinner = dialogView.findViewById(R.id.dialogUnitSpinner);

        Glide.with(context).load(product.getImages().get(0)).into(imageView);
        nameText.setText(product.getName());
        priceText.setText("₹" + product.getPriceforPcs());

        int qty = product.getQuantity() > 0 ? product.getQuantity() : 1;
        quantityText.setText(String.valueOf(qty));
        product.setQuantity(qty);

        String[] units = context.getResources().getStringArray(R.array.unit_options);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, units);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        unitSpinner.setAdapter(adapter);

        unitSpinner.setSelection(0);
        product.setUnit(units[0]);

        unitSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int pos, long id) {
                product.setUnit(units[pos]);
                String unit = units[pos];

                switch (unit) {

                    case "Pcs":
                        priceText.setText("₹" + product.getPriceforPcs());
                        break;
                    case "Dz":
                        priceText.setText("₹" + product.getPriceforDz());
                        break;
                    case "Bags":
                        priceText.setText("₹" + product.getPriceforBags());
                        break;
                    case "Cr":
                        priceText.setText("₹" + product.getPriceforCr());
                        break;
                }

                if (view instanceof TextView) {
                    ((TextView) view).setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });

        btnMinus.setTextColor(Color.WHITE);
        btnMinus.setBackgroundColor(ContextCompat.getColor(context, android.R.color.holo_red_dark));
        btnMinus.setOnClickListener(v -> {
            int currentQty = Integer.parseInt(quantityText.getText().toString());
            if (currentQty > 1) {
                currentQty--;
                quantityText.setText(String.valueOf(currentQty));
                product.setQuantity(currentQty);
            }
        });

        btnPlus.setTextColor(Color.WHITE);
        btnPlus.setBackgroundColor(ContextCompat.getColor(context, android.R.color.holo_green_dark));
        btnPlus.setOnClickListener(v -> {
            int currentQty = Integer.parseInt(quantityText.getText().toString()) + 1;
            quantityText.setText(String.valueOf(currentQty));
            product.setQuantity(currentQty);
        });


        androidx.appcompat.app.AlertDialog parentDialog = new MaterialAlertDialogBuilder(context, R.style.BlackDialogTheme)
                .setTitle("Select Quantity")
                .setView(dialogView)
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .create();

        // Manual input dialog on quantity click
        quantityText.setOnClickListener(v -> {
            parentDialog.dismiss(); // hide parent

            final EditText input = new EditText(context);
            input.setInputType(InputType.TYPE_CLASS_NUMBER);
            input.setText(quantityText.getText().toString());
            input.setSelection(input.getText().length());
            input.requestFocus();

            androidx.appcompat.app.AlertDialog manualDialog = new MaterialAlertDialogBuilder(context, R.style.BlackDialogTheme)
                    .setTitle("Enter Quantity")
                    .setView(input)
                    .setPositiveButton("OK", (d, which) -> {
                        String entered = input.getText().toString().trim();
                        if (!entered.isEmpty()) {
                            int enteredQty = Integer.parseInt(entered);
                            if (enteredQty > 0) {
                                quantityText.setText(String.valueOf(enteredQty));
                                product.setQuantity(enteredQty);
                            } else {
                                Toast.makeText(context, "Quantity must be at least 1", Toast.LENGTH_SHORT).show();
                            }
                        }
                        parentDialog.show(); // reopen parent
                    })
                    .setNegativeButton("Cancel", (d, which) -> parentDialog.show())
                    .create();

            manualDialog.setOnShowListener(dlg -> {
                InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
                input.postDelayed(() -> imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT), 100);
            });

            manualDialog.show();
        });

        parentDialog.show();
    }

    public void filter(String text) {
        productList.clear();
        if (text.isEmpty()) {
            productList.addAll(fullList);
        } else {
            String query = text.toLowerCase();
            for (Product item : fullList) {
                if (item.getName().toLowerCase().contains(query)) {
                    productList.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

}
