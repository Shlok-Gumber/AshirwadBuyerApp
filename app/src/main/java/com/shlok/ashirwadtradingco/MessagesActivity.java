package com.shlok.ashirwadtradingco;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MessagesActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "messages_prefs";
    private static final String MESSAGES_KEY = "messages";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages);

        LinearLayout container = findViewById(R.id.messagesContainer);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String allMessages = prefs.getString(MESSAGES_KEY, "No messages yet.");
        String[] messages = allMessages.split("\n");

        // loop backwards so recent messages come first
        for (int i = messages.length - 1; i >= 0; i--) {
            String msg = messages[i];
            if (msg.trim().isEmpty()) continue;

            int idx = msg.lastIndexOf("(");
            String messageText = (idx > 0) ? msg.substring(0, idx).trim() : msg;
            String timeText = (idx > 0) ? msg.substring(idx) : "";

            // Message TextView
            TextView messageView = new TextView(this);
            messageView.setText("Message: " + messageText + "\n" + timeText);
            messageView.setTextColor(Color.WHITE);
            messageView.setTextSize(16f);
            messageView.setTypeface(null, Typeface.BOLD);
            messageView.setPadding(16, 16, 16, 16);
            messageView.setLineSpacing(6f, 1.0f);

            container.addView(messageView);

            // Divider with spacing
            LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 2);
            dividerParams.setMargins(16, 0, 16, 24);

            TextView divider = new TextView(this);
            divider.setBackgroundColor(Color.WHITE);
            divider.setLayoutParams(dividerParams);

            container.addView(divider);
        }
    }
}
