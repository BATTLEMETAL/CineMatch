// plik: com/example/cinematch/network/ImdbApiService.java
package com.example.cinematch.network;

import com.example.cinematch.model.imdb.ImdbMovieChartItem; // Ten import zadziała po stworzeniu modeli
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface ImdbApiService {

    /**
     * Pobiera rankingi filmów, np. Top 250.
     * @param chartType typ rankingu, np. "TOP_250"
     * @param first ile pierwszych wyników pobrać
     */
    @GET("title/v2/get-chart-rankings")
    Call<List<ImdbMovieChartItem>> getChartRankings(
            @Query("rankingsChartType") String chartType,
            @Query("first") int first
    );
}