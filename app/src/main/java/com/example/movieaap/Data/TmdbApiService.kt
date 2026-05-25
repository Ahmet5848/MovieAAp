package com.example.movieaap.Data

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// Ana film verileri için TMDB adresi
private const val BASE_URL = "https://api.themoviedb.org/3/"
// Bulduğun API Key'i buraya tanımladık
private const val API_KEY = "e40bffe9ae515aa8c739216b639b1e9c"

interface TmdbApiService {
    @GET("movie/now_playing")
    suspend fun getNowPlayingMovies(
        @Query("api_key") apiKey: String = API_KEY
    ): MovieListResponse

    @GET("movie/popular")
    suspend fun getPopularMovies(
        @Query("api_key") apiKey: String = API_KEY
    ): MovieListResponse

    @GET("movie/top_rated")
    suspend fun getTopRatedMovies(
        @Query("api_key") apiKey: String = API_KEY
    ): MovieListResponse

    @GET("movie/upcoming")
    suspend fun getUpcomingMovies(
        @Query("api_key") apiKey: String = API_KEY
    ): MovieListResponse

    @GET("search/movie")
    suspend fun searchMovies(
        @Query("api_key") apiKey: String = API_KEY,
        @Query("query") query: String
    ): MovieListResponse

    @GET("movie/{movie_id}")
    suspend fun getMovieDetails(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String = API_KEY
    ): MovieDetailDto

    // Sadece bu fonksiyon senin bilgisayarındaki Python sunucusuna gider
    @GET("http://10.0.2.2:5000/recommendation")
    suspend fun getAiRecommendation(): MovieDetailDto
}