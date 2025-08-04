package com.shlok.ashirwadtradingco;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;

import com.github.chrisbanes.photoview.PhotoView;

import java.util.List;

public class ImageSliderAdapter extends RecyclerView.Adapter<ImageSliderAdapter.ImageViewHolder> {
    private final Context context;
    private final List<String> imageNames;

    public ImageSliderAdapter(Context context, List<String> imageNames) {
        this.context = context;
        this.imageNames = imageNames;
    }

    @NonNull
    @Override
    public ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Make sure you're using the correct layout file name
        View view = LayoutInflater.from(context).inflate(R.layout.image_slider_item, parent, false);
        return new ImageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ImageViewHolder holder, int position) {
        String imageUrl = imageNames.get(position);

        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            Log.e("ImageSliderAdapter", "Image URL is null or empty at position " + position);
            return;
        }

        Log.d("ImageSliderAdapter", "Loading URL at position " + position + ": " + imageUrl);

        // Clear any previous image to avoid flickering
        holder.imageView.setImageDrawable(null);

        holder.imageView.setOnClickListener(v -> {
            showZoomDialog(position);
        });

        Glide.with(context)
                .load(imageUrl)
                .fitCenter()
                .placeholder(android.R.color.transparent) // <-- No placeholder icon
                .error(android.R.color.transparent)       // <-- No error icon
                .listener(new RequestListener<Drawable>() {
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e, Object model,
                                                Target<Drawable> target, boolean isFirstResource) {
                        int currentPosition = holder.getAdapterPosition();
                        if (currentPosition != RecyclerView.NO_POSITION) {
                            Log.e("GLIDE_ERROR", "❌ Failed to load image at position " + currentPosition + ": " + imageUrl);
                        } else {
                            Log.e("GLIDE_ERROR", "❌ Failed to load image (position unknown): " + imageUrl);
                        }
                        if (e != null) {
                            Log.e("GLIDE_ERROR", "Exception: " + e.getMessage());
                            e.printStackTrace();
                        }
                        return false;
                    }

                    @Override
                    public boolean onResourceReady(Drawable resource, Object model,
                                                   Target<Drawable> target,
                                                   com.bumptech.glide.load.DataSource dataSource,
                                                   boolean isFirstResource) {
                        int currentPosition = holder.getAdapterPosition();
                        if (currentPosition != RecyclerView.NO_POSITION) {
                            Log.d("GLIDE_SUCCESS", "✅ Successfully loaded image at position " + currentPosition + ": " + imageUrl);
                        } else {
                            Log.d("GLIDE_SUCCESS", "✅ Successfully loaded image (position unknown): " + imageUrl);
                        }
                        Log.d("GLIDE_SUCCESS", "Data source: " + dataSource.toString());
                        return false;
                    }
                })
                .into(holder.imageView);

    }

    @Override
    public int getItemCount() {
        return imageNames != null ? imageNames.size() : 0;
    }

    static class ImageViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;

        ImageViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);

            // Set some basic properties to ensure proper display
            if (imageView != null) {
                imageView.setAdjustViewBounds(true);
                imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);  // Change from CENTER_CROP
            } else {
                Log.e("ImageSliderAdapter", "❌ ImageView not found in layout!");
            }
        }
    }

    private void showZoomDialog(int startPosition) {
        android.app.Dialog dialog = new android.app.Dialog(context, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.setContentView(R.layout.dialog_fullscreen_slider);
        dialog.setCancelable(true);

        ViewPager2 viewPager = dialog.findViewById(R.id.fullscreenViewPager);
        FullscreenImageAdapter adapter = new FullscreenImageAdapter(context, imageNames);
        viewPager.setAdapter(adapter);
        viewPager.setCurrentItem(startPosition, false);

        viewPager.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

}