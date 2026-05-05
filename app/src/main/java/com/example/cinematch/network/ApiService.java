package com.example.cinematch.network;

import com.example.cinematch.model.Movie;
import com.example.cinematch.model.MovieResponse;
import com.example.cinematch.model.ProvidersResponse;
import com.example.cinematch.model.chat.OpenAiRequest;
import com.example.cinematch.model.chat.OpenAiResponse;
import com.example.cinematch.model.GenreResponse;
import com.example.cinematch.BuildConfig;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // 🔍 Wyszukiwanie filmów
    @GET("search/movie")
    Call<MovieResponse> searchMovies(
            @Query("query") String query,
            @Query("api_key") String apiKey
    );

    // 📄 Szczegóły filmu
    @GET("movie/{id}")
    Call<Movie> getMovieDetails(
            @Path("id") int id,
            @Query("api_key") String apiKey
    );

    // 🌐 Providerzy (gdzie obejrzeć)
    @GET("movie/{id}/watch/providers")
    Call<ProvidersResponse> getProviders(
            @Path("id") int movieId,
            @Query("api_key") String apiKey
    );

    // 🧠 OpenAI – czat
    @Headers({
            "Content-Type: application/json",
            "Authorization: Bearer " + BuildConfig.OPENAI_API_KEY
    })
    @POST("v1/chat/completions")
    Call<OpenAiResponse> getChatResponse(@Body OpenAiRequest request);

    // 🎭 Gatunki filmowe
    @GET("genre/movie/list")
    Call<GenreResponse> getGenres(
            @Query("api_key") String apiKey
    );

    // 🎬 Filmy według gatunku (prosta wersja, może się jeszcze przydać)
    @GET("discover/movie")
    Call<MovieResponse> getMoviesByGenre(
            @Query("api_key") String apiKey,
            @Query("with_genres") int genreId
    );

    // 💡 Rekomendacje na podstawie filmu
    @GET("movie/{movie_id}/recommendations")
    Call<MovieResponse> getRecommendations(
            @Path("movie_id") int movieId,
            @Query("api_key") String apiKey
    );

    // --- 👇 TO JEST NOWA, KLUCZOWA METODA 👇 ---
    // 🚀 Odkrywanie filmów z zaawansowanymi filtrami
    @GET("discover/movie")
    Call<MovieResponse> discoverMovies(
            @Query("api_key") String apiKey,
            @Query("sort_by") String sortBy,
            @Query("with_genres") int genreId,
            @Query("release_date.gte") String releaseDateGte,
            @Query("release_date.lte") String releaseDateLte
    );

    // --- ❌ USUNĄŁEM STĄD BŁĘDNĄ METODĘ getOmdbRatings ❌ ---
}