package com.example.cinematch.network;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiManager {

    private static final String TMDB_BASE_URL = "https://api.themoviedb.org/3/";
    private static final String OMDB_BASE_URL = "https://www.omdbapi.com/";
    private static final String OPENAI_BASE_URL = "https://api.openai.com/"; // ✅ Dodany URL OpenAI

    // Osobne instancje serwisów dla każdego API
    private static ApiService tmdbApiService;
    private static OmdbApiService omdbApiService;
    private static ApiService openAiApiService; // ✅ Osobna instancja dla OpenAI

    private static Retrofit buildRetrofit(String baseUrl, boolean enableLogging) {
        OkHttpClient.Builder clientBuilder = new OkHttpClient.Builder();
        if (enableLogging) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);
            clientBuilder.addInterceptor(logging);
        }

        return new Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(clientBuilder.build())
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }

    // Singleton dla serwisu TMDB
    public static synchronized ApiService getTmdbApiService() {
        if (tmdbApiService == null) {
            tmdbApiService = buildRetrofit(TMDB_BASE_URL, true).create(ApiService.class);
        }
        return tmdbApiService;
    }

    // Singleton dla serwisu OMDb
    public static synchronized OmdbApiService getOmdbApiService() {
        if (omdbApiService == null) {
            omdbApiService = buildRetrofit(OMDB_BASE_URL, true).create(OmdbApiService.class);
        }
        return omdbApiService;
    }

    // --- ✅ NOWA METODA DLA OPENAI ---
    // Singleton dla serwisu OpenAI
    public static synchronized ApiService getOpenAiApiService() {
        if (openAiApiService == null) {
            // Logowanie dla OpenAI może zawierać wrażliwe dane, więc je wyłączamy (`false`)
            openAiApiService = buildRetrofit(OPENAI_BASE_URL, false).create(ApiService.class);
        }
        return openAiApiService;
    }
}