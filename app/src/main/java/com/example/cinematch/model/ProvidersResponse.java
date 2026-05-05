package com.example.cinematch.model;

import com.google.gson.annotations.SerializedName;
import java.util.Map;

public class ProvidersResponse {

    @SerializedName("id")
    private int id;

    @SerializedName("results")
    private Map<String, CountryProviders> results;

    public int getId() {
        return id;
    }

    public Map<String, CountryProviders> getResults() {
        return results;
    }
}
