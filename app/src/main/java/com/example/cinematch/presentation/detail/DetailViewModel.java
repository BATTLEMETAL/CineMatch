package com.example.cinematch.presentation.detail;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.cinematch.repository.MovieRepository;
import com.example.cinematch.model.Comment; // ✅ Nowy import dla modelu Komentarza
import com.example.cinematch.model.Movie;
import com.example.cinematch.model.OmdbResponse;
import java.util.List; // ✅ Nowy import dla Listy

public class DetailViewModel extends AndroidViewModel {

    private MovieRepository repository;

    public DetailViewModel(@NonNull Application application) {
        super(application);
        repository = new MovieRepository(application);
    }

    public LiveData<Movie> getMovieDetails(int movieId) {
        return repository.getMovieDetails(movieId);
    }

    public LiveData<OmdbResponse> getOmdbRatings(String title, String year) {
        return repository.getOmdbRatings(title, year);
    }

    // --- ✅ NOWE METODY DLA KOMENTARZY ---

    /**
     * Przekazuje żądanie pobrania komentarzy do repozytorium.
     * @param movieId ID filmu, dla którego mają być pobrane komentarze.
     * @return LiveData z listą komentarzy.
     */
    public LiveData<List<Comment>> getComments(int movieId) {
        return repository.getComments(movieId);
    }

    /**
     * Przekazuje żądanie dodania nowego komentarza do repozytorium.
     * @param comment Obiekt komentarza do zapisania w Firestore.
     */
    public void addComment(Comment comment) {
        repository.addComment(comment);
    }
}