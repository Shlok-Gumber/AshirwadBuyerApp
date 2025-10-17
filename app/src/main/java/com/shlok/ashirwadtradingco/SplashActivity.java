package com.shlok.ashirwadtradingco;

import android.animation.*;
import android.os.Bundle;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private LinearLayout line1, line2, line3, line4;
    private View logo, tagline, madeInIndia;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        line1 = findViewById(R.id.line1);
        line2 = findViewById(R.id.line2);
        line3 = findViewById(R.id.line3);
        line4 = findViewById(R.id.line4);
//        logo = findViewById(R.id.logo);
//        tagline = findViewById(R.id.tagline);
//        madeInIndia = findViewById(R.id.madeInIndia);

        animateLines(line1, true);
        animateLines(line2, false);
        animateLines(line3, true);
        animateLines(line4, false);

        logo = findViewById(R.id.logo);
        tagline = findViewById(R.id.tagline);
        madeInIndia = findViewById(R.id.madeInIndia);

        // Start logo animation after 1 second
        logo.postDelayed(this::animateLogo, 1000);
    }

    private void animateLines(LinearLayout line, boolean reverse) {
        line.post(() -> {
            int originalCount = line.getChildCount();

            // Duplicate children to create buffer
            for (int i = 0; i < originalCount; i++) {
                ImageView original = (ImageView) line.getChildAt(i);
                ImageView clone = new ImageView(this);
                clone.setImageDrawable(original.getDrawable());
                clone.setScaleType(original.getScaleType());

                // Create layout params with margins
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        original.getLayoutParams().height
                );

                // Get original margins and apply to clone
                LinearLayout.LayoutParams originalParams = (LinearLayout.LayoutParams) original.getLayoutParams();
                params.setMargins(
                        originalParams.leftMargin,
                        originalParams.topMargin,
                        originalParams.rightMargin,
                        originalParams.bottomMargin
                );

                clone.setLayoutParams(params);
                line.addView(clone);
            }

            line.postDelayed(() -> {
                // Calculate height of FIRST image only
                int firstImageHeight = line.getChildAt(0).getHeight();

                // Start animation from offset position
                if (reverse) {
                    line.setTranslationY(-firstImageHeight);
                }

                // Animation moves exactly one image height at a time
                float startY = reverse ? -firstImageHeight : 0f;
                float endY = reverse ? 0f : -firstImageHeight;

                ValueAnimator animator = ValueAnimator.ofFloat(startY, endY);
                animator.setDuration(2000); // Speed per image
                animator.setInterpolator(new LinearInterpolator());
                animator.setRepeatCount(ValueAnimator.INFINITE);
                animator.addUpdateListener(animation -> {
                    float value = (float) animation.getAnimatedValue();
                    line.setTranslationY(value);
                });
                animator.addListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationRepeat(Animator animation) {
                        if (reverse) {
                            // For reverse (downward): move last child to start
                            View lastChild = line.getChildAt(line.getChildCount() - 1);
                            line.removeViewAt(line.getChildCount() - 1);
                            line.addView(lastChild, 0);
                            line.setTranslationY(-firstImageHeight);
                        } else {
                            // For normal (upward): move first child to end
                            View firstChild = line.getChildAt(0);
                            line.removeViewAt(0);
                            line.addView(firstChild);
                            line.setTranslationY(0);
                        }
                    }
                });
                animator.start();
            }, 100);
        });
    }

    private void animateLogo() {
        logo.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(700).withEndAction(() -> {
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
        madeInIndia.animate().alpha(1f).setDuration(600).start();
    }
}