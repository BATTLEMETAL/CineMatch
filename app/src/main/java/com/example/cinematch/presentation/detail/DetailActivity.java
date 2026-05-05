package com.example.cinematch.presentation.detail;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.cinematch.BuildConfig;
import com.example.cinematch.R;
import com.example.cinematch.db.AppDatabase;
import com.example.cinematch.db.WatchlistItem;
import com.example.cinematch.model.Comment;
import com.example.cinematch.model.Movie;
import com.example.cinematch.model.OmdbResponse;
import com.example.cinematch.model.Provider;
import com.example.cinematch.model.ProvidersResponse;
import com.example.cinematch.network.ApiManager;
import com.example.cinematch.network.ApiService;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetailActivity extends AppCompatActivity {

    // Istniejące widoki
    private ImageView ivPoster;
    private TextView tvTitle, tvOverview, tvOverallRating, tvImdbRating, tvRottenTomatoesRating, tvMetacriticRating, tvNoProviders;
    private ProgressBar progressDetail, ratingsProgressBar;
    private RecyclerView rvProviders;
    private FloatingActionButton fabAddToWatchlist;
    private LinearLayout ratingsContainer;
    private CollapsingToolbarLayout collapsingToolbar;

    // Nowe widoki dla komentarzy
    private RatingBar ratingBarUser;
    private EditText etComment;
    private Button btnSubmitComment;
    private RecyclerView rvComments;
    private CommentsAdapter commentsAdapter;

    private AppDatabase db;
    private DetailViewModel viewModel;
    private Movie currentMovie;
    private boolean isInWatchlist = false;
    private static final String TMDB_API_KEY = BuildConfig.TMDB_API_KEY;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        viewModel = new ViewModelProvider(this).get(DetailViewModel.class);
        db = AppDatabase.getInstance(this);

        initViews();
        setupToolbar();

        int movieId = getIntent().getIntExtra("movie_id", 0);
        if (movieId > 0) {
            observeViewModel(movieId);
            observeComments(movieId); // ✅ Obserwujemy komentarze
        } else {
            Toast.makeText(this, "Nieprawidłowe ID filmu", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        // Istniejące
        ivPoster = findViewById(R.id.ivPosterDetail);
        tvTitle = findViewById(R.id.tvTitleDetail);
        tvOverview = findViewById(R.id.tvOverview);
        tvOverallRating = findViewById(R.id.tvOverallRating);
        tvImdbRating = findViewById(R.id.tvImdbRating);
        tvRottenTomatoesRating = findViewById(R.id.tvRottenTomatoesRating);
        tvMetacriticRating = findViewById(R.id.tvMetacriticRating);
        tvNoProviders = findViewById(R.id.tvNoProviders);
        progressDetail = findViewById(R.id.progressDetail);
        ratingsProgressBar = findViewById(R.id.ratingsProgressBar);
        fabAddToWatchlist = findViewById(R.id.fabAddToWatchlist);
        ratingsContainer = findViewById(R.id.ratingsContainer);
        collapsingToolbar = findViewById(R.id.collapsing_toolbar);
        rvProviders = findViewById(R.id.rvProviders);
        rvProviders.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        // Nowe
        ratingBarUser = findViewById(R.id.ratingBarUser);
        etComment = findViewById(R.id.etComment);
        btnSubmitComment = findViewById(R.id.btnSubmitComment);
        rvComments = findViewById(R.id.rvComments);

        commentsAdapter = new CommentsAdapter();
        rvComments.setLayoutManager(new LinearLayoutManager(this));
        rvComments.setAdapter(commentsAdapter);

        setupSubmitButtonListener();
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        }
    }

    private void observeViewModel(int movieId) {
        progressDetail.setVisibility(View.VISIBLE);
        viewModel.getMovieDetails(movieId).observe(this, movie -> {
            if (movie != null) {
                currentMovie = movie;
                displayMovieDetails();
                checkWatchlistState(movie);
                fetchProviders(movie.getId());
                String year = (movie.getReleaseDate() != null && movie.getReleaseDate().length() >= 4)
                        ? movie.getReleaseDate().substring(0, 4) : "";
                observeOmdbRatings(movie.getTitle(), year);
            } else {
                progressDetail.setVisibility(View.GONE);
                Toast.makeText(this, "Nie udało się załadować szczegółów filmu.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void observeOmdbRatings(String title, String year) {
        ratingsProgressBar.setVisibility(View.VISIBLE);
        ratingsContainer.setVisibility(View.GONE);
        viewModel.getOmdbRatings(title, year).observe(this, omdbResponse -> {
            ratingsProgressBar.setVisibility(View.GONE);
            ratingsContainer.setVisibility(View.VISIBLE);
            if (omdbResponse != null) {
                processRatings(omdbResponse);
            } else {
                tvOverallRating.setText("N/A");
                tvImdbRating.setText("Brak danych IMDb");
            }
        });
    }

    // ✅ NOWA METODA DO OBSERWOWANIA KOMENTARZY
    private void observeComments(int movieId) {
        viewModel.getComments(movieId).observe(this, comments -> {
            if (comments != null) {
                commentsAdapter.setComments(comments);
            }
        });
    }

    // ✅ NOWA METODA DO OBSŁUGI PUBLIKACJI KOMENTARZA
    private void setupSubmitButtonListener() {
        btnSubmitComment.setOnClickListener(v -> {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user == null) {
                Toast.makeText(this, "Błąd: Użytkownik nie jest zalogowany.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (currentMovie == null) {
                Toast.makeText(this, "Błąd: Film nie jest załadowany.", Toast.LENGTH_SHORT).show();
                return;
            }

            float rating = ratingBarUser.getRating();
            String text = etComment.getText().toString().trim();

            if (rating == 0) {
                Toast.makeText(this, "Proszę, wybierz ocenę (gwiazdki).", Toast.LENGTH_SHORT).show();
                return;
            }
            if (text.isEmpty()) {
                Toast.makeText(this, "Komentarz nie może być pusty.", Toast.LENGTH_SHORT).show();
                return;
            }

            Comment newComment = new Comment(
                    currentMovie.getId(),
                    user.getUid(),
                    "Użytkownik", // W przyszłości można dodać pole na imię
                    rating,
                    text
            );

            viewModel.addComment(newComment);
            Toast.makeText(this, "Dziękujemy za opinię!", Toast.LENGTH_SHORT).show();

            // Wyczyść pola i schowaj klawiaturę
            ratingBarUser.setRating(0);
            etComment.setText("");
            hideKeyboard();
        });
    }

    private void hideKeyboard() {
        View view = this.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    // Pozostałe metody pozostają bez większych zmian
    private void displayMovieDetails() {
        String year = (currentMovie.getReleaseDate() != null && currentMovie.getReleaseDate().length() >= 4) ? " (" + currentMovie.getReleaseDate().substring(0, 4) + ")" : "";
        String fullTitle = currentMovie.getTitle() + year;
        collapsingToolbar.setTitle(fullTitle);
        tvTitle.setText(fullTitle);
        tvOverview.setText(currentMovie.getOverview());
        Glide.with(this).load("https://image.tmdb.org/t/p/w780" + currentMovie.getPosterPath()).into(ivPoster);
    }

    private void fetchProviders(int movieId) {
        ApiService api = ApiManager.getTmdbApiService();
        api.getProviders(movieId, TMDB_API_KEY).enqueue(new Callback<ProvidersResponse>() {
            @Override
            public void onResponse(Call<ProvidersResponse> call, Response<ProvidersResponse> response) {
                progressDetail.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().getResults().containsKey("PL") && response.body().getResults().get("PL").getFlatrate() != null) {
                    List<Provider> providers = response.body().getResults().get("PL").getFlatrate();
                    if (!providers.isEmpty()) {
                        rvProviders.setAdapter(new ProvidersAdapter(providers));
                        tvNoProviders.setVisibility(View.GONE);
                    } else {
                        tvNoProviders.setVisibility(View.VISIBLE);
                    }
                } else {
                    tvNoProviders.setVisibility(View.VISIBLE);
                }
            }
            @Override
            public void onFailure(Call<ProvidersResponse> call, Throwable t) {
                progressDetail.setVisibility(View.GONE);
                tvNoProviders.setText("Nie udało się pobrać platform.");
                tvNoProviders.setVisibility(View.VISIBLE);
            }
        });
    }

    private void processRatings(OmdbResponse omdb) {
        List<Float> overallScores = new ArrayList<>();
        String imdb = omdb.getImdbRating();
        if (imdb != null && !imdb.equals("N/A")) {
            tvImdbRating.setText(String.format("%s/10 (IMDb)", imdb));
            overallScores.add(Float.parseFloat(imdb.split("/")[0]));
        } else { tvImdbRating.setVisibility(View.GONE); }
        String rotten = omdb.getRottenTomatoesRating();
        if (!rotten.equals("Brak")) {
            tvRottenTomatoesRating.setText(String.format("%s (Rotten Tomatoes)", rotten));
            overallScores.add(Float.parseFloat(rotten.replace("%", "")) / 10f);
        } else { tvRottenTomatoesRating.setVisibility(View.GONE); }
        String meta = omdb.getMetascore();
        if (meta != null && !meta.equals("N/A")) {
            tvMetacriticRating.setText(String.format("%s/100 (Metacritic)", meta));
            overallScores.add(Float.parseFloat(meta) / 10f);
        } else { tvMetacriticRating.setVisibility(View.GONE); }
        if (!overallScores.isEmpty()) {
            float sum = 0; for (Float score : overallScores) { sum += score; }
            float avg = sum / overallScores.size();
            tvOverallRating.setText(String.format(Locale.US, "%.1f", avg));
        } else { tvOverallRating.setText("N/A"); }
    }

    private void checkWatchlistState(Movie movie) {
        fabAddToWatchlist.setVisibility(View.VISIBLE);
        new Thread(() -> {
            isInWatchlist = db.watchlistDao().exists(movie.getId());
            runOnUiThread(() -> {
                updateWatchlistIcon();
                fabAddToWatchlist.setOnClickListener(v -> {
                    if (isInWatchlist) removeFromWatchlist(movie.getId());
                    else addToWatchlist(movie);
                });
            });
        }).start();
    }

    private void updateWatchlistIcon() {
        fabAddToWatchlist.setImageResource(isInWatchlist ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
    }

    private void addToWatchlist(Movie movie) {
        WatchlistItem item = new WatchlistItem();
        item.setMovieId(movie.getId());
        item.setTitle(movie.getTitle());
        item.setPosterUrl("https://image.tmdb.org/t/p/w500" + movie.getPosterPath());
        new Thread(() -> {
            db.watchlistDao().insert(item);
            isInWatchlist = true;
            runOnUiThread(() -> {
                updateWatchlistIcon();
                animateFab(fabAddToWatchlist);
                Toast.makeText(this, "Dodano do Watchlisty", Toast.LENGTH_SHORT).show();
            });
        }).start();
    }

    private void removeFromWatchlist(int movieId) {
        new Thread(() -> {
            db.watchlistDao().deleteById(movieId);
            isInWatchlist = false;
            runOnUiThread(() -> {
                updateWatchlistIcon();
                animateFab(fabAddToWatchlist);
                Toast.makeText(this, "Usunięto z Watchlisty", Toast.LENGTH_SHORT).show();
            });
        }).start();
    }

    private void animateFab(FloatingActionButton fab) {
        fab.animate().rotation(360f).setDuration(500).start();
    }
}