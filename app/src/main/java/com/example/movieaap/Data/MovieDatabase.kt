package com.example.movieaap.Data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.movieaap.model.Movie

@Database(entities = [Movie::class], version = 1)
abstract class MovieDatabase : RoomDatabase() {
    abstract fun favoriteMovieDao(): FavoriteMovieDao
}