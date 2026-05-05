package com.example.cinematch.model;

import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

public class Comment {
    private int movieId;
    private String userId;
    private String userName; // Na razie będzie to "Użytkownik anonimowy"
    private float rating;
    private String text;
    @ServerTimestamp
    private Date timestamp;

    // Ważne: Pusty konstruktor jest wymagany przez Firestore
    public Comment() {}

    public Comment(int movieId, String userId, String userName, float rating, String text) {
        this.movieId = movieId;
        this.userId = userId;
        this.userName = userName;
        this.rating = rating;
        this.text = text;
    }

    // Gettery
    public int getMovieId() { return movieId; }
    public String getUserId() { return userId; }
    public String getUserName() { return userName; }
    public float getRating() { return rating; }
    public String getText() { return text; }
    public Date getTimestamp() { return timestamp; }
}