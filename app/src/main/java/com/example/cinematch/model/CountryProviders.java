package com.example.cinematch.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class CountryProviders {

    @SerializedName("flatrate")
    private List<Provider> flatrate;

    @SerializedName("buy")
    private List<Provider> buy;

    @SerializedName("rent")
    private List<Provider> rent;

    public List<Provider> getFlatrate() {
        return flatrate;
    }

    public List<Provider> getBuy() {
        return buy;
    }

    public List<Provider> getRent() {
        return rent;
    }
}
