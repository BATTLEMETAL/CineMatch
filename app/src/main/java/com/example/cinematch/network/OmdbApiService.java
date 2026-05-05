package com.example.cinematch.network;

import com.example.cinematch.model.OmdbResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface OmdbApiService {

    @GET("/")
    Call<OmdbResponse> getMovieRatings(
            @Query("t") String title,        // Tytuł filmu
            @Query("y") String year,         // Rok (opcjonalny, ale zalecany)
            @Query("apikey") String apiKey   // Klucz API z OMDb
    );
}
