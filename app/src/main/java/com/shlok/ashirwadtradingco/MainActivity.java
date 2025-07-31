package com.shlok.ashirwadtradingco;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private List<Product> catalog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        catalog = CatalogLoader.loadCatalog(this);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new ProductAdapter(catalog); // pass product list
        recyclerView.setAdapter(adapter);

        findViewById(R.id.submitButton).setOnClickListener(v -> {
            Set<Integer> selected = adapter.getSelectedPositions();
            Toast.makeText(this, "Selected " + selected.size() + " item(s)", Toast.LENGTH_SHORT).show();

        });
    }
}
