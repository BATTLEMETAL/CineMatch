package com.example.cinematch.presentation.watchlist;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinematch.R;
import com.example.cinematch.db.AppDatabase;
import com.example.cinematch.db.WatchlistItem;

import java.util.List;

public class WatchlistActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private WatchlistAdapter adapter;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_watchlist);

        recyclerView = findViewById(R.id.watchlistRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        db = AppDatabase.getInstance(this);

        loadWatchlist();
    }

    private void loadWatchlist() {
        new Thread(() -> {
            List<WatchlistItem> items = db.watchlistDao().getAllRaw();
            runOnUiThread(() -> {
                if (items.isEmpty()) {
                    Toast.makeText(this, "Brak zapisanych filmów", Toast.LENGTH_SHORT).show();
                }
                adapter = new WatchlistAdapter(items, db);
                recyclerView.setAdapter(adapter);
            });
        }).start();
    }
}
