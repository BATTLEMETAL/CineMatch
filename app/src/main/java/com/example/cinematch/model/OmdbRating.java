package com.example.cinematch.model;

import com.google.gson.annotations.SerializedName;

/**
 * Model pojedynczej oceny filmu z OMDb API.
 * Przykładowe źródła: "Internet Movie Database", "Rotten Tomatoes", "Metacritic".
 */
public class OmdbRating {

    @SerializedName("Source")
    private String source;

    @SerializedName("Value")
    private String value;

    // === GETTERY ===

    public String getSource() {
        return source;
    }

    public String getValue() {
        return value;
    }

    // === METODA DO DEBUGOWANIA ===

    @Override
    public String toString() {
        return source + ": " + value;
    }
}
