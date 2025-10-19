package com.shlok.ashirwadtradingco;

import android.animation.*;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private LinearLayout line1, line2, line3, line4;
    private View logo, tagline, madeInIndia;
    private BroadcastReceiver catalogLoadedReceiver;
    private boolean animationsComplete = false;
    private boolean catalogLoaded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        catalogLoadedReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                Log.d("SplashActivity", "Broadcast received: Catalog loaded");
                catalogLoaded = true;
                checkIfCanFinish();
            }
        };

        IntentFilter filter = new IntentFilter("CATALOG_LOADED");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(catalogLoadedReceiver, filter, Context.RECEIVER_EXPORTED);
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                registerReceiver(catalogLoadedReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
            }
        }

        Log.d("SplashActivity", "BroadcastReceiver registered for CATALOG_LOADED");

        line1 = findViewById(R.id.line1);
        line2 = findViewById(R.id.line2);
        line3 = findViewById(R.id.line3);
        line4 = findViewById(R.id.line4);

        animateLines(line1, true);
        animateLines(line2, false);
        animateLines(line3, true);
        animateLines(line4, false);

        logo = findViewById(R.id.logo);
        tagline = findViewById(R.id.tagline);
        madeInIndia = findViewById(R.id.madeInIndia);

        logo.postDelayed(this::animateLogo, 1000);
    }

    private void animateLines(LinearLayout line, boolean reverse) {
        line.post(() -> {
            int originalCount = line.getChildCount();

            // Duplicate children 2x to create buffer for smooth infinite scroll
            for (int i = 0; i < originalCount * 2; i++) {
                ImageView original = (ImageView) line.getChildAt(i % originalCount);
                ImageView clone = new ImageView(this);
                clone.setImageDrawable(original.getDrawable());
                clone.setScaleType(original.getScaleType());

                LinearLayout.LayoutParams originalParams = (LinearLayout.LayoutParams) original.getLayoutParams();
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        original.getHeight() > 0 ? original.getHeight() : originalParams.height
                );
                params.setMargins(originalParams.leftMargin, originalParams.topMargin,
                        originalParams.rightMargin, originalParams.bottomMargin);
                clone.setLayoutParams(params);
                line.addView(clone);
            }

            line.postDelayed(() -> {
                int firstImageHeight = line.getChildAt(0).getHeight();
                int totalHeight = firstImageHeight * line.getChildCount();

                // For reverse (downward), start from negative position
                if (reverse) {
                    line.setTranslationY(-firstImageHeight);
                }

                ValueAnimator animator = ValueAnimator.ofFloat(0f, reverse ? totalHeight : -totalHeight);
                animator.setDuration(line.getChildCount() * 2000);
                animator.setInterpolator(new LinearInterpolator());
                animator.setRepeatCount(ValueAnimator.INFINITE);

                animator.addUpdateListener(animation -> {
                    float value = (float) animation.getAnimatedValue();

                    if (reverse) {
                        line.setTranslationY(value - firstImageHeight);

                        if (value >= firstImageHeight) {
                            View last = line.getChildAt(line.getChildCount() - 1);
                            line.removeViewAt(line.getChildCount() - 1);
                            line.addView(last, 0);
                            animation.setCurrentPlayTime(0);
                        }
                    } else {
                        line.setTranslationY(value);

                        if (value <= -firstImageHeight) {
                            View first = line.getChildAt(0);
                            line.removeViewAt(0);
                            line.addView(first);
                            animation.setCurrentPlayTime(0);
                        }
                    }
                });

                animator.start();
            }, 100);
        });
    }

    private void animateLogo() {
        logo.animate().alpha(1f).setDuration(700).withEndAction(() -> {
            animateTagline();
        }).start();
    }

    private void animateTagline() {
        String[] words = ((android.widget.TextView) tagline).getText().toString().split(" ");
        StringBuilder builder = new StringBuilder();
        new android.os.Handler().postDelayed(new Runnable() {
            int index = 0;

            @Override
            public void run() {
                if (index < words.length) {
                    builder.append(words[index]).append(" ");
                    ((android.widget.TextView) tagline).setText(builder.toString());
                    tagline.animate().alpha(1f).setDuration(400).start();
                    index++;
                    tagline.postDelayed(this, 300);
                } else {
                    animateMadeInIndia();
                }
            }
        }, 300);
    }

    private void animateMadeInIndia() {
        madeInIndia.animate().alpha(1f).setDuration(600).withEndAction(() -> {
            Log.d("SplashActivity", "MAKE IN INDIA logo shown — waiting 2 seconds...");
            madeInIndia.postDelayed(() -> {
                Log.d("SplashActivity", "All animations complete after delay");

                SharedPreferences prefs = getSharedPreferences("UserProfile", MODE_PRIVATE);
                boolean isProfileComplete = prefs.getBoolean("isProfileComplete", false);

                Intent intent;
                if (!isProfileComplete) {
                    intent = new Intent(this, ProfileSetupActivity.class);
                } else {
                    intent = new Intent(this, MainActivity.class);
                }

                startActivity(intent);
                finish();

            }, 2000);
        }).start();
    }

    private void checkIfCanFinish() {
        Log.d("SplashActivity", "Checking if can finish - Animations: " + animationsComplete + ", Catalog: " + catalogLoaded);
        if (animationsComplete && catalogLoaded) {
            Log.d("SplashActivity", "Both conditions met - finishing activity");
            finish();
        } else if (animationsComplete && !catalogLoaded) {
            Log.d("SplashActivity", "Animations done but waiting for catalog...");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d("SplashActivity", "onDestroy called - unregistering receiver");
        if (catalogLoadedReceiver != null) {
            try {
                unregisterReceiver(catalogLoadedReceiver);
            } catch (Exception e) {
                Log.e("SplashActivity", "Error unregistering receiver", e);
            }
        }
    }
}