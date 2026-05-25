package com.example.movieaap.Data

import android.content.Context
import androidx.room.Room
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AppContainer(private val context: Context) {

    // 1. Standart Film Verileri (TMDB)
    private val BASE_URL = "https://api.themoviedb.org/3/"

    // 2. Senin Yapay Zeka Sunucun (Bilgisayarının IP Adresi)
    private val BASE_URL_AI = "http://10.16.55.78:5000/"

    // TMDB için Retrofit
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    // AI Sunucusu için Retrofit
    private val retrofitAi = Retrofit.Builder()
        .baseUrl(BASE_URL_AI)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    // Servis Tanımlamaları
    private val apiService: TmdbApiService = retrofit.create(TmdbApiService::class.java)

    // AI araması için kullanacağın servis (Dosya ismin farklıysa burayı güncellemelisin)
    private val aiApiService: TmdbApiService = retrofitAi.create(TmdbApiService::class.java)

    // Room Veritabanı
    private val database by lazy {
        Room.databaseBuilder(context, MovieDatabase::class.java, "movie_db").build()
    }

    // Repository: Artık AI servisini de içine gönderiyoruz
    val movieRepository = MovieRepository(apiService, aiApiService, database.favoriteMovieDao())
}