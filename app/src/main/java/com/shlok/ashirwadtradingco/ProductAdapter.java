package com.shlok.ashirwadtradingco;

import android.app.AlertDialog;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    private final List<Product> productList;
    private final Set<Integer> selectedPositions = new HashSet<>();
    private final Context context;

    public ProductAdapter(Context context, List<Product> productList) {
        this.productList = productList;
        this.context = context;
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

        Glide.with(context)
                .load(product.getImages().get(0))
                .into(holder.imageView);

        holder.nameText.setText(product.getName());
        holder.priceText.setText("₹" + product.getPrice());

        holder.quantityLayout.setVisibility(selectedPositions.contains(position) ? View.VISIBLE : View.GONE);

        holder.select.setOnCheckedChangeListener(null);
        holder.select.setChecked(selectedPositions.contains(position));

        holder.select.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                selectedPositions.add(position);
                holder.quantityLayout.setVisibility(View.VISIBLE);
            } else {
                selectedPositions.remove(position);
                holder.quantityLayout.setVisibility(View.GONE);
            }
        });

        holder.btnMinus.setOnClickListener(v -> {
            int qty = Integer.parseInt(holder.quantityText.getText().toString());
            if (qty > 1) {
                qty--;
                holder.quantityText.setText(String.valueOf(qty));
                product.setQuantity(qty);
            }
        });

        holder.btnPlus.setOnClickListener(v -> {
            int qty = Integer.parseInt(holder.quantityText.getText().toString());
            qty++;
            holder.quantityText.setText(String.valueOf(qty));
            product.setQuantity(qty);
        });

        holder.quantityText.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("Enter Quantity");

            final EditText input = new EditText(context);
            input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
            input.setText(holder.quantityText.getText().toString());
            builder.setView(input);

            builder.setPositiveButton("OK", (dialog, which) -> {
                String newQty = input.getText().toString().trim();
                if (!newQty.isEmpty() && Integer.parseInt(newQty) > 0) {
                    int qty = Integer.parseInt(newQty);
                    holder.quantityText.setText(String.valueOf(qty));
                    product.setQuantity(qty);
                }
            });
            builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

            builder.show();
        });

        holder.itemView.setOnClickListener(v -> {
            showProductDialog(v.getContext(), productList.get(position));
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
        LinearLayout quantityLayout;
        TextView btnMinus, btnPlus, quantityText;

        public ViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.productImage);
            overlay = itemView.findViewById(R.id.selectionOverlay);
            nameText = itemView.findViewById(R.id.productName);
            priceText = itemView.findViewById(R.id.productPrice);
            select = itemView.findViewById(R.id.productSelect);
            quantityLayout = itemView.findViewById(R.id.quantityLayout);
            btnMinus = itemView.findViewById(R.id.btnMinus);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            quantityText = itemView.findViewById(R.id.quantityText);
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
        price.setText("₹" + product.getPrice());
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

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setView(dialogView);
        builder.setPositiveButton("Close", null);
        builder.show();
    }

}
