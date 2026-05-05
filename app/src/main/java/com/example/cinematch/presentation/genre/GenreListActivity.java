package com.example.cinematch.presentation.genre;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinematch.BuildConfig; // ✅ Importujemy BuildConfig
import com.example.cinematch.R;
import com.example.cinematch.model.Movie;
import com.example.cinematch.model.MovieResponse;
import com.example.cinematch.network.ApiManager; // ✅ Używamy scentralizowanego ApiManagera
import com.example.cinematch.network.ApiService;
import com.example.cinematch.presentation.main.MoviesAdapter;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GenreListActivity extends AppCompatActivity {

    private RecyclerView rvMovies;
    private ProgressBar progressBar;
    private MoviesAdapter adapter;
    private ApiService api;

    // ✅ Używamy bezpiecznego klucza API z BuildConfig
    private static final String API_KEY = BuildConfig.TMDB_API_KEY;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_genre_list);

        initializeViews();
        setupRecyclerView();
        // ✅ Używamy ApiManagera dla spójności i bezpieczeństwa
        api = ApiManager.getTmdbApiService();

        int genreId = getIntent().getIntExtra("genre_id", -1);
        String genreName = getIntent().getStringExtra("genre_name");

        if (genreName != null) {
            // ✅ Ustawiamy dynamiczny, bardziej informacyjny tytuł
            setTitle("Top 10: " + genreName);
        }

        if (genreId != -1) {
            fetchTopMoviesByGenre(genreId);
        } else {
            showToast("Niepoprawny gatunek");
            finish();
        }
    }

    private void initializeViews() {
        rvMovies = findViewById(R.id.rvMoviesByGenre);
        progressBar = findViewById(R.id.progressBarGenre);
    }

    private void setupRecyclerView() {
        rvMovies.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MoviesAdapter(this);
        rvMovies.setAdapter(adapter);
    }

    // ✅ CAŁKOWICIE NOWA, ULEPSZONA METODA
    private void fetchTopMoviesByGenre(int genreId) {
        showLoading(true);

        String sortBy = "popularity.desc";

        Calendar calendar = Calendar.getInstance();
        Date today = calendar.getTime();
        calendar.add(Calendar.DAY_OF_YEAR, -30);
        Date monthAgo = calendar.getTime();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

        String releaseDateGte = dateFormat.format(monthAgo);
        String releaseDateLte = dateFormat.format(today);

        api.discoverMovies(API_KEY, sortBy, genreId, releaseDateGte, releaseDateLte)
                .enqueue(new Callback<MovieResponse>() {
                    @Override
                    public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                        showLoading(false);
                        if (response.isSuccessful() && response.body() != null) {
                            List<Movie> movies = response.body().getResults();

                            int limit = Math.min(movies.size(), 10);
                            List<Movie> top10Movies = movies.subList(0, limit);

                            adapter.setMovies(top10Movies);

                            if (top10Movies.isEmpty()) {
                                showToast("Brak popularnych filmów w tym gatunku w ostatnim miesiącu.");
                            }
                        } else {
                            showToast("Brak wyników dla wybranego gatunku");
                        }
                    }

                    @Override
                    public void onFailure(Call<MovieResponse> call, Throwable t) {
                        showLoading(false);
                        showToast("Błąd sieci: " + t.getMessage());
                    }
                });
    }

    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}