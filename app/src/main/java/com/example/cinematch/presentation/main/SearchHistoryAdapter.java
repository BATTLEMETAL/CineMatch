package com.example.cinematch.presentation.main;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinematch.R;

import java.util.List;

public class SearchHistoryAdapter extends RecyclerView.Adapter<SearchHistoryAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(String query);
    }

    private List<String> history;
    private final OnItemClickListener listener;

    public SearchHistoryAdapter(List<String> history, OnItemClickListener listener) {
        this.history = history;
        this.listener = listener;
    }

    public void setHistory(List<String> newHistory) {
        this.history = newHistory;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String query = history.get(position);
        holder.textView.setText(query);
        holder.itemView.setOnClickListener(v -> listener.onItemClick(query));
    }

    @Override
    public int getItemCount() {
        return history.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textView;

        public ViewHolder(View view) {
            super(view);
            textView = view.findViewById(R.id.tvHistoryItem);
        }
    }
}