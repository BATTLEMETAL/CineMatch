package com.example.cinematch.model.imdb;

import com.google.gson.annotations.SerializedName;

public class ChartRating {
    @SerializedName("ranking")
    private int ranking;
    @SerializedName("rating")
    private double rating;

    public int getRanking() {
        return ranking;
    }
    public double getRating() {
        return rating;
    }
}