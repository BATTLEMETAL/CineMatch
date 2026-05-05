package com.example.cinematch.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface WatchlistDao {
    @Insert
    void insert(WatchlistItem item);

    @Delete
    void delete(WatchlistItem item);

    @Query("DELETE FROM watchlist WHERE movieId = :movieId")
    void deleteById(int movieId);

    @Query("SELECT EXISTS(SELECT 1 FROM watchlist WHERE movieId = :movieId)")
    boolean exists(int movieId);

    @Query("SELECT * FROM watchlist")
    LiveData<List<WatchlistItem>> getAll();

    // 👇 Dodana metoda do użycia w tle (bez LiveData)
    @Query("SELECT * FROM watchlist")
    List<WatchlistItem> getAllRaw();
}
