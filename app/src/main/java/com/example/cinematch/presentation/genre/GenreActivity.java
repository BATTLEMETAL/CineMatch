package com.example.cinematch.presentation.genre;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinematch.BuildConfig; // ✅ Import dla bezpiecznego klucza API
import com.example.cinematch.R;
import com.example.cinematch.model.Genre;
import com.example.cinematch.model.GenreResponse;
import com.example.cinematch.network.ApiManager; // ✅ Używamy ApiManager
import com.example.cinematch.network.ApiService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GenreActivity extends AppCompatActivity implements GenreAdapter.OnGenreClickListener {

    private RecyclerView rvGenres;
    private ProgressBar progressBar;
    private GenreAdapter adapter;
    private ApiService api;

    // ✅ Używamy bezpiecznego klucza API z BuildConfig
    private static final String API_KEY = BuildConfig.TMDB_API_KEY;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_genre);

        rvGenres = findViewById(R.id.rvGenres);
        progressBar = findViewById(R.id.progressBar);

        rvGenres.setLayoutManager(new LinearLayoutManager(this));
        // Przekazujemy 'this', ponieważ Activity implementuje interfejs OnGenreClickListener
        adapter = new GenreAdapter(this);
        rvGenres.setAdapter(adapter);

        // ✅ KLUCZOWA POPRAWKA: Używamy nowego, poprawnego ApiManagera
        api = ApiManager.getTmdbApiService();

        fetchGenres();
    }

    private void fetchGenres() {
        progressBar.setVisibility(View.VISIBLE);
        api.getGenres(API_KEY).enqueue(new Callback<GenreResponse>() {
            @Override
            public void onResponse(Call<GenreResponse> call, Response<GenreResponse> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    // Używamy metody setGenres, którą zdefiniowaliśmy w adapterze
                    adapter.setGenres(response.body().getGenres());
                } else {
                    Toast.makeText(GenreActivity.this, "Błąd pobierania gatunków", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<GenreResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(GenreActivity.this, "Brak połączenia: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onGenreClick(Genre genre) {
        Intent intent = new Intent(this, GenreListActivity.class);
        intent.putExtra("genre_id", genre.getId());
        intent.putExtra("genre_name", genre.getName());
        startActivity(intent);
    }
}