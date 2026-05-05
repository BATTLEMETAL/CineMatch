package com.example.cinematch.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.cinematch.BuildConfig;
import com.example.cinematch.db.AppDatabase;
import com.example.cinematch.db.WatchlistItem;
import com.example.cinematch.model.Comment;
import com.example.cinematch.model.Movie;
import com.example.cinematch.model.MovieResponse;
import com.example.cinematch.model.OmdbResponse;
import com.example.cinematch.network.ApiManager;
import com.example.cinematch.network.ApiService;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MovieRepository {

    private static final String TMDB_API_KEY = BuildConfig.TMDB_API_KEY;
    private static final String OMDB_API_KEY = BuildConfig.OMDB_API_KEY;
    private AppDatabase database;
    private ApiService tmdbApiService;
    private FirebaseFirestore firestore; // ✅ Nowa zmienna dla Firestore

    public MovieRepository(Context context) {
        this.database = AppDatabase.getInstance(context);
        this.tmdbApiService = ApiManager.getTmdbApiService();
        this.firestore = FirebaseFirestore.getInstance(); // ✅ Inicjalizacja Firestore
    }

    public LiveData<Movie> getMovieDetails(int movieId) {
        MutableLiveData<Movie> movieData = new MutableLiveData<>();
        tmdbApiService.getMovieDetails(movieId, TMDB_API_KEY).enqueue(new Callback<Movie>() {
            @Override
            public void onResponse(Call<Movie> call, Response<Movie> response) {
                if (response.isSuccessful()) {
                    movieData.setValue(response.body());
                } else {
                    movieData.setValue(null);
                }
            }
            @Override
            public void onFailure(Call<Movie> call, Throwable t) {
                movieData.setValue(null);
            }
        });
        return movieData;
    }

    public LiveData<OmdbResponse> getOmdbRatings(String title, String year) {
        MutableLiveData<OmdbResponse> omdbData = new MutableLiveData<>();
        ApiManager.getOmdbApiService().getMovieRatings(title, year, OMDB_API_KEY).enqueue(new Callback<OmdbResponse>() {
            @Override
            public void onResponse(Call<OmdbResponse> call, Response<OmdbResponse> response) {
                if (response.isSuccessful()) {
                    omdbData.setValue(response.body());
                } else {
                    omdbData.setValue(null);
                }
            }
            @Override
            public void onFailure(Call<OmdbResponse> call, Throwable t) {
                omdbData.setValue(null);
            }
        });
        return omdbData;
    }

    public LiveData<List<Movie>> searchMovies(String query) {
        MutableLiveData<List<Movie>> searchResults = new MutableLiveData<>();
        tmdbApiService.searchMovies(query, TMDB_API_KEY).enqueue(new Callback<MovieResponse>() {
            @Override
            public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    searchResults.setValue(response.body().getResults());
                } else {
                    searchResults.setValue(new ArrayList<>());
                }
            }
            @Override
            public void onFailure(Call<MovieResponse> call, Throwable t) {
                searchResults.setValue(null);
            }
        });
        return searchResults;
    }

    public LiveData<List<Movie>> getRecommendations() {
        MutableLiveData<List<Movie>> recommendations = new MutableLiveData<>();
        new Thread(() -> {
            List<WatchlistItem> watchlist = database.watchlistDao().getAllRaw();
            if (watchlist.isEmpty()) {
                recommendations.postValue(new ArrayList<>());
                return;
            }
            Collections.shuffle(watchlist);
            List<WatchlistItem> sourceItems = watchlist.subList(0, Math.min(watchlist.size(), 3));
            Set<Movie> recommendedMovies = new HashSet<>();
            Set<Integer> watchlistedMovieIds = new HashSet<>();
            for (WatchlistItem item : watchlist) {
                watchlistedMovieIds.add(item.getMovieId());
            }
            AtomicInteger callsCounter = new AtomicInteger(sourceItems.size());
            if (sourceItems.isEmpty()) {
                recommendations.postValue(new ArrayList<>());
                return;
            }
            for (WatchlistItem item : sourceItems) {
                tmdbApiService.getRecommendations(item.getMovieId(), TMDB_API_KEY).enqueue(new Callback<MovieResponse>() {
                    @Override
                    public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            for (Movie movie : response.body().getResults()) {
                                if (!watchlistedMovieIds.contains(movie.getId())) {
                                    recommendedMovies.add(movie);
                                }
                            }
                        }
                        if (callsCounter.decrementAndGet() == 0) {
                            List<Movie> sortedList = new ArrayList<>(recommendedMovies);
                            sortedList.sort((m1, m2) -> Double.compare(m2.getVoteAverage(), m1.getVoteAverage()));
                            recommendations.postValue(sortedList);
                        }
                    }
                    @Override
                    public void onFailure(Call<MovieResponse> call, Throwable t) {
                        if (callsCounter.decrementAndGet() == 0) {
                            List<Movie> sortedList = new ArrayList<>(recommendedMovies);
                            sortedList.sort((m1, m2) -> Double.compare(m2.getVoteAverage(), m1.getVoteAverage()));
                            recommendations.postValue(sortedList);
                        }
                    }
                });
            }
        }).start();
        return recommendations;
    }

    // --- ✅ NOWE METODY DLA KOMENTARZY ---
    public LiveData<List<Comment>> getComments(int movieId) {
        MutableLiveData<List<Comment>> commentsData = new MutableLiveData<>();
        firestore.collection("comments")
                .whereEqualTo("movieId", movieId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        commentsData.setValue(null); // Sygnalizuj błąd
                        return;
                    }
                    if (value != null) {
                        List<Comment> comments = value.toObjects(Comment.class);
                        commentsData.setValue(comments);
                    }
                });
        return commentsData;
    }

    public void addComment(Comment comment) {
        firestore.collection("comments").add(comment);
    }
}