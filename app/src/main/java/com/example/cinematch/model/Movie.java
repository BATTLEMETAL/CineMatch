package com.example.cinematch.model;

import com.google.gson.annotations.SerializedName;

public class Movie {

    // --- Dane z TMDb ---
    @SerializedName("id")
    private int id;

    @SerializedName("title")
    private String title;

    @SerializedName("overview")
    private String overview;

    @SerializedName("vote_average")
    private double voteAverage;

    @SerializedName("poster_path")
    private String posterPath;

    @SerializedName("release_date") // ✅ Dodane
    private String releaseDate;

    // --- Z OMDb / ręcznie uzupełniane ---
    private String imdbId;                  // IMDb ID (np. tt1234567)
    private double imdbRating;              // IMDb rating (np. 8.1)
    private int rottenTomatoesRating;       // RT rating (np. 84%)
    private int metacriticRating;           // MC rating (np. 71)

    // --- Gettery i settery ---

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getOverview() { return overview; }
    public void setOverview(String overview) { this.overview = overview; }

    public double getVoteAverage() { return voteAverage; }
    public void setVoteAverage(double voteAverage) { this.voteAverage = voteAverage; }

    public String getPosterPath() { return posterPath; }
    public void setPosterPath(String posterPath) { this.posterPath = posterPath; }

    public String getReleaseDate() { return releaseDate; } // ✅ Getter
    public void setReleaseDate(String releaseDate) { this.releaseDate = releaseDate; } // ✅ Setter

    public String getImdbId() { return imdbId; }
    public void setImdbId(String imdbId) { this.imdbId = imdbId; }

    public double getImdbRating() { return imdbRating; }
    public void setImdbRating(double imdbRating) { this.imdbRating = imdbRating; }

    public int getRottenTomatoesRating() { return rottenTomatoesRating; }
    public void setRottenTomatoesRating(int rottenTomatoesRating) { this.rottenTomatoesRating = rottenTomatoesRating; }

    public int getMetacriticRating() { return metacriticRating; }
    public void setMetacriticRating(int metacriticRating) { this.metacriticRating = metacriticRating; }
}
