package com.example.cinematch.presentation.watchlist;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.cinematch.R;
import com.example.cinematch.db.AppDatabase;
import com.example.cinematch.db.WatchlistItem;

import java.util.List;

public class WatchlistAdapter extends RecyclerView.Adapter<WatchlistAdapter.ViewHolder> {

    private final List<WatchlistItem> items;
    private final AppDatabase db;

    public WatchlistAdapter(List<WatchlistItem> items, AppDatabase db) {
        this.items = items;
        this.db = db;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_watchlist, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WatchlistItem item = items.get(position);

        holder.title.setText(item.getTitle());
        Glide.with(holder.itemView.getContext())
                .load(item.getPosterUrl())
                .into(holder.poster);

        holder.removeButton.setOnClickListener(v -> {
            new Thread(() -> {
                db.watchlistDao().delete(item);
                items.remove(position);
                ((WatchlistActivity) holder.itemView.getContext()).runOnUiThread(() -> {
                    notifyItemRemoved(position);
                    Toast.makeText(holder.itemView.getContext(), "Usunięto z Watchlisty", Toast.LENGTH_SHORT).show();
                });
            }).start();
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        ImageView poster;
        ImageView removeButton;

        public ViewHolder(View view) {
            super(view);
            title = view.findViewById(R.id.watchlistTitle);
            poster = view.findViewById(R.id.watchlistPoster);
            removeButton = view.findViewById(R.id.removeButton);
        }
    }
}
