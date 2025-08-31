package com.shlok.ashirwadtradingco;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.style.StyleSpan;
import android.graphics.Typeface;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MessagesActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "messages_prefs";
    private static final String MESSAGES_KEY = "messages";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages);

        TextView messagesView = findViewById(R.id.messagesView);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String allMessages = prefs.getString(MESSAGES_KEY, "No messages yet.");

        String[] messages = allMessages.split("\n");

        SpannableStringBuilder builder = new SpannableStringBuilder();
        for (String msg : messages) {
            if (msg.trim().isEmpty()) continue;

            int idx = msg.lastIndexOf("(");
            String messageText = (idx > 0) ? msg.substring(0, idx).trim() : msg;
            String timeText = (idx > 0) ? msg.substring(idx) : "";


            SpannableString boldLabel = new SpannableString("Message: " + messageText);
            boldLabel.setSpan(new StyleSpan(Typeface.BOLD), 0, boldLabel.length(),
                    SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE);

            // Separator line
            builder.append("----------------------------\n");
            builder.append(boldLabel);
            builder.append("\n");
            builder.append(timeText);
            builder.append("\n\n");
        }

        messagesView.setText(builder);
    }
}
