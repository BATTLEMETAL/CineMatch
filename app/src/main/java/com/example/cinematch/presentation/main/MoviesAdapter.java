package com.example.cinematch.presentation.main;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.cinematch.R;
import com.example.cinematch.model.Movie;
import com.example.cinematch.presentation.detail.DetailActivity;
import java.util.ArrayList;
import java.util.List;

public class MoviesAdapter extends RecyclerView.Adapter<MoviesAdapter.MovieViewHolder> {
    private final List<Movie> movies = new ArrayList<>();
    private final Context ctx;

    public MoviesAdapter(Context ctx) { this.ctx = ctx; }

    public void setMovies(List<Movie> list) {
        movies.clear();
        movies.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int pos) {
        Movie m = movies.get(pos);
        holder.tvTitle.setText(m.getTitle());
        holder.tvRating.setText(String.valueOf(m.getVoteAverage()));
        String url = "https://image.tmdb.org/t/p/w500" + m.getPosterPath();
        Glide.with(ctx).load(url).into(holder.ivPoster);

        holder.itemView.setOnClickListener(v -> {
            Intent i = new Intent(ctx, DetailActivity.class);
            i.putExtra("movie_id", m.getId());
            ctx.startActivity(i);
        });
    }

    @Override public int getItemCount() { return movies.size(); }

    static class MovieViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvRating;
        ImageView ivPoster;
        MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle   = itemView.findViewById(R.id.tvTitle);
            tvRating  = itemView.findViewById(R.id.tvRating);
            ivPoster  = itemView.findViewById(R.id.ivPoster);
        }
    }
}
