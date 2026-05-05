package com.example.cinematch.presentation.main;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.cinematch.repository.MovieRepository;
import com.example.cinematch.model.Movie;
import java.util.List;

public class MainViewModel extends AndroidViewModel {

    private MovieRepository repository;

    public MainViewModel(@NonNull Application application) {
        super(application);
        repository = new MovieRepository(application);
    }

    public LiveData<List<Movie>> searchMovies(String query) {
        return repository.searchMovies(query);
    }

    public LiveData<List<Movie>> getRecommendations() {
        return repository.getRecommendations();
    }
}