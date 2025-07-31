package com.shlok.ashirwadtradingco;

import android.app.AlertDialog;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    private final List<Product> productList;
    private final Set<Integer> selectedPositions = new HashSet<>();
    private final Context context;

    public ProductAdapter(List<Product> productList) {
        this.productList = productList;
        this.context = null;
    }

    public Set<Integer> getSelectedPositions() {
        return selectedPositions;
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

        int imageResId = holder.itemView.getContext().getResources().getIdentifier(
                product.getImage(), "drawable", holder.itemView.getContext().getPackageName()
        );
        holder.imageView.setImageResource(imageResId);
        holder.nameText.setText(product.getName());
        holder.priceText.setText("₹" + product.getPrice());

        boolean isSelected = selectedPositions.contains(position);
        holder.overlay.setVisibility(isSelected ? View.VISIBLE : View.GONE);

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

        public ViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.productImage);
            overlay = itemView.findViewById(R.id.selectionOverlay);
            nameText = itemView.findViewById(R.id.productName);
            priceText = itemView.findViewById(R.id.productPrice);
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
