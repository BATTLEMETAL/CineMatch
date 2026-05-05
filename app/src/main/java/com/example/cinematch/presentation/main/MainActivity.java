package com.example.cinematch.presentation.main;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cinematch.R;
import com.example.cinematch.presentation.chat.ChatActivity;
import com.example.cinematch.presentation.genre.GenreActivity;
import com.example.cinematch.presentation.watchlist.WatchlistActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth; // ✅ Import dla Firebase Auth
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private EditText etQuery;
    private FloatingActionButton btnSearch;
    private RecyclerView rvMovies, rvRecommendations;
    private ProgressBar progressBar, recommendationsProgressBar;
    private LinearLayout recommendationsContainer;
    private TextView tvSearchResultsHeader;

    private MoviesAdapter searchAdapter, recommendationsAdapter;
    private MainViewModel viewModel;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        initViews();
        setupRecyclerViews();
        setupListeners();
        observeViewModel();

        signInAnonymously(); // ✅ Logujemy użytkownika anonimowo przy starcie aplikacji
    }

    private void initViews() {
        etQuery = findViewById(R.id.etQuery);
        btnSearch = findViewById(R.id.btnSearch);
        rvMovies = findViewById(R.id.rvMovies);
        rvRecommendations = findViewById(R.id.rvRecommendations);
        progressBar = findViewById(R.id.progressBar);
        recommendationsProgressBar = findViewById(R.id.recommendationsProgressBar);
        recommendationsContainer = findViewById(R.id.recommendationsContainer);
        tvSearchResultsHeader = findViewById(R.id.tvSearchResultsHeader);
    }

    private void setupRecyclerViews() {
        rvMovies.setLayoutManager(new LinearLayoutManager(this));
        searchAdapter = new MoviesAdapter(this);
        rvMovies.setAdapter(searchAdapter);

        rvRecommendations.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recommendationsAdapter = new MoviesAdapter(this);
        rvRecommendations.setAdapter(recommendationsAdapter);
    }

    private void setupListeners() {
        btnSearch.setOnClickListener(v -> searchMovies());
        etQuery.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                searchMovies();
                return true;
            }
            return false;
        });

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigation);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                return true;
            } else if (itemId == R.id.nav_genres) {
                startActivity(new Intent(this, GenreActivity.class));
                return true;
            } else if (itemId == R.id.nav_watchlist) {
                startActivity(new Intent(this, WatchlistActivity.class));
                return true;
            } else if (itemId == R.id.nav_chat) {
                startActivity(new Intent(this, ChatActivity.class));
                return true;
            }
            return false;
        });
    }

    private void observeViewModel() {
        recommendationsProgressBar.setVisibility(View.VISIBLE);
        viewModel.getRecommendations().observe(this, movies -> {
            recommendationsProgressBar.setVisibility(View.GONE);
            if (movies != null && !movies.isEmpty()) {
                recommendationsContainer.setVisibility(View.VISIBLE);
                recommendationsAdapter.setMovies(movies);
            } else {
                recommendationsContainer.setVisibility(View.GONE);
            }
        });
    }

    private void searchMovies() {
        String query = etQuery.getText().toString().trim();
        if (query.isEmpty()) {
            Toast.makeText(this, "Wprowadź tytuł filmu", Toast.LENGTH_SHORT).show();
            return;
        }
        hideKeyboard();
        tvSearchResultsHeader.setVisibility(View.VISIBLE);
        progressBar.setVisibility(View.VISIBLE);
        searchAdapter.setMovies(new ArrayList<>());

        viewModel.searchMovies(query).observe(this, movies -> {
            progressBar.setVisibility(View.GONE);
            if (movies != null) {
                searchAdapter.setMovies(movies);
                if (movies.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Brak filmów dla podanego zapytania.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(MainActivity.this, "Błąd sieci. Sprawdź połączenie.", Toast.LENGTH_LONG).show();
            }
        });
    }

    // --- ✅ NOWA METODA DO LOGOWANIA ---
    private void signInAnonymously() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        // Logujemy tylko wtedy, gdy nikt nie jest aktualnie zalogowany
        if (auth.getCurrentUser() == null) {
            auth.signInAnonymously().addOnCompleteListener(this, task -> {
                if (task.isSuccessful()) {
                    // Logowanie udane, możemy zapisać ID użytkownika lub po prostu kontynuować
                    Log.d("Firebase Auth", "signInAnonymously:success. UserID: " + auth.getCurrentUser().getUid());
                } else {
                    // Logowanie nieudane
                    Log.w("Firebase Auth", "signInAnonymously:failure", task.getException());
                    Toast.makeText(this, "Błąd uwierzytelniania.", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Log.d("Firebase Auth", "User already signed in. UserID: " + auth.getCurrentUser().getUid());
        }
    }

    private void hideKeyboard() {
        View view = getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }
}