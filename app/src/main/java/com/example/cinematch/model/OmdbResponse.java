package com.example.cinematch.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class OmdbResponse {
    @SerializedName("Title")
    private String title;

    @SerializedName("Year")
    private String year;

    @SerializedName("Rated")
    private String rated;

    @SerializedName("Released")
    private String released;

    @SerializedName("Runtime")
    private String runtime;

    @SerializedName("Genre")
    private String genre;

    @SerializedName("Director")
    private String director;

    @SerializedName("Writer")
    private String writer;

    @SerializedName("Actors")
    private String actors;

    @SerializedName("Plot")
    private String plot;

    @SerializedName("Language")
    private String language;

    @SerializedName("Country")
    private String country;

    @SerializedName("Awards")
    private String awards;

    @SerializedName("Poster")
    private String poster;

    @SerializedName("Ratings")
    private List<OmdbRating> ratings;

    @SerializedName("Metascore")
    private String metascore;

    @SerializedName("imdbRating")
    private String imdbRating;

    @SerializedName("imdbVotes")
    private String imdbVotes;

    @SerializedName("imdbID")
    private String imdbID;

    // === GETTERY ===

    public String getTitle() {
        return title;
    }

    public String getYear() {
        return year;
    }

    public String getRated() {
        return rated;
    }

    public String getReleased() {
        return released;
    }

    public String getRuntime() {
        return runtime;
    }

    public String getGenre() {
        return genre;
    }

    public String getDirector() {
        return director;
    }

    public String getWriter() {
        return writer;
    }

    public String getActors() {
        return actors;
    }

    public String getPlot() {
        return plot;
    }

    public String getLanguage() {
        return language;
    }

    public String getCountry() {
        return country;
    }

    public String getAwards() {
        return awards;
    }

    public String getPoster() {
        return poster;
    }

    public List<OmdbRating> getRatings() {
        return ratings;
    }

    public String getMetascore() {
        return metascore;
    }

    public String getImdbRating() {
        return imdbRating;
    }

    public String getImdbVotes() {
        return imdbVotes;
    }

    public String getImdbID() {
        return imdbID;
    }

    // === METODY POMOCNICZE ===

    // Rotten Tomatoes
    public String getRottenTomatoesRating() {
        if (ratings != null) {
            for (OmdbRating rating : ratings) {
                if ("Rotten Tomatoes".equalsIgnoreCase(rating.getSource())) {
                    return rating.getValue();
                }
            }
        }
        return "Brak";
    }

    // Metacritic (z pola Metascore)
    public String getFormattedMetascore() {
        return metascore != null && !metascore.equals("N/A") ? metascore : "Brak";
    }

    // IMDb (z pola imdbRating)
    public String getFormattedImdbRating() {
        return imdbRating != null && !imdbRating.equals("N/A") ? imdbRating : "Brak";
    }
}
