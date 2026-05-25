package com.example.movieaap.Data

import androidx.room.*
import com.example.movieaap.model.Movie
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteMovieDao {
    @Query("SELECT * FROM movies")
    fun getAllFavorites(): Flow<List<Movie>> // Flow kullanarak veritabanı değişince UI'ın otomatik güncellenmesini sağlarız

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovie(movie: Movie)

    @Delete
    suspend fun deleteMovie(movie: Movie)
    @Query("SELECT EXISTS(SELECT 1 FROM movies WHERE id = :id)")
    suspend fun isFavorite(id: Int): Boolean
}