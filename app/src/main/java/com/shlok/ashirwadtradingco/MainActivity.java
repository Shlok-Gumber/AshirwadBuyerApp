package com.shlok.ashirwadtradingco;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProductAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        int[] imageIds = {
                R.drawable.test_1,
                R.drawable.test_2
        };

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new ProductAdapter(imageIds);
        recyclerView.setAdapter(adapter);

        findViewById(R.id.submitButton).setOnClickListener(v -> {
            Set<Integer> selected = adapter.getSelectedPositions();
            Toast.makeText(this, "Selected " + selected.size() + " item(s)", Toast.LENGTH_SHORT).show();
            // Later: Save to file / send to Firebase
        });
    }
}
