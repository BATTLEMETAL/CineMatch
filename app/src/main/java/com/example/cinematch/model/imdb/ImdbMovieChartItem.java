package com.example.cinematch.model.imdb;

import com.google.gson.annotations.SerializedName;

public class ImdbMovieChartItem {
    @SerializedName("id")
    private String id;
    @SerializedName("image")
    private Image image;
    @SerializedName("title")
    private String title;
    @SerializedName("year")
    private int year;
    @SerializedName("chartRating")
    private ChartRating chartRating;

    // Gettery
    public String getId() { return id; }
    public Image getImage() { return image; }
    public String getTitle() { return title; }
    public int getYear() { return year; }
    public ChartRating getChartRating() { return chartRating; }
}