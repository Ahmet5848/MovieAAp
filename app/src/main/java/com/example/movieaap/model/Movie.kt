package com.example.movieaap.model



import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movies") // Veritabanında "movies" adında bir tablo oluşturur
data class Movie(
    @PrimaryKey val id: Int, // API'den gelen benzersiz film ID'si
    val title: String,
    val posterPath: String
){
    val fullPosterUrl: String
        get() = "https://image.tmdb.org/t/p/w500$posterPath"
}