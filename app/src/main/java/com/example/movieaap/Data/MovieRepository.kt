package com.example.movieaap.Data

import com.example.movieaap.model.Movie
import com.example.movieaap.model.MovieDetail
import kotlinx.coroutines.flow.Flow

// Mapper fonksiyonları: API'den gelen veriyi modele dönüştürür
private fun MovieDto.toMovie(): Movie {
    return Movie(
        id = this.id,
        title = this.title,
        posterPath = this.posterPath ?: ""
    )
}

private fun MovieDetailDto.toMovieDetail(): MovieDetail {
    return MovieDetail(
        id = this.id,
        title = this.title,
        overview = this.overview ?: "No overview available.",
        posterPath = this.posterPath ?: "",
        releaseDate = this.releaseDate ?: "Unknown",
        rating = this.voteAverage,
        genres = this.genres.map { it.name }
    )
}

class MovieRepository(
    private val apiService: TmdbApiService,    // Normal TMDB işlemleri için
    private val aiApiService: TmdbApiService,  // Senin bilgisayarındaki AI sunucusu için
    private val favoriteMovieDao: FavoriteMovieDao
) {

    // --- TMDB API FONKSİYONLARI (apiService kullanır) ---

    suspend fun getNowPlayingMovies(): List<Movie> = try {
        apiService.getNowPlayingMovies().results.map { it.toMovie() }
    } catch (e: Exception) { emptyList() }

    suspend fun getPopularMovies(): List<Movie> = try {
        apiService.getPopularMovies().results.map { it.toMovie() }
    } catch (e: Exception) { emptyList() }

    suspend fun getTopRatedMovies(): List<Movie> = try {
        apiService.getTopRatedMovies().results.map { it.toMovie() }
    } catch (e: Exception) { emptyList() }

    suspend fun getUpcomingMovies(): List<Movie> = try {
        apiService.getUpcomingMovies().results.map { it.toMovie() }
    } catch (e: Exception) { emptyList() }

    suspend fun getMovieDetails(movieId: Int): MovieDetail? = try {
        apiService.getMovieDetails(movieId).toMovieDetail()
    } catch (e: Exception) { null }

    suspend fun searchMovies(query: String): List<Movie> = try {
        apiService.searchMovies(query = query).results.map { it.toMovie() }
    } catch (e: Exception) { emptyList() }


    // --- YAPAY ZEKA ÖNERİ FONKSİYONU (aiApiService kullanır) ---
    // Bilgisayarındaki Flask sunucusuna gider
    suspend fun getAiRecommendation(): MovieDetail? = try {
        // İsteği bilgisayarındaki IP adresine bağlı olan servise gönderiyoruz
        val response = aiApiService.getAiRecommendation()
        MovieDetail(
            id = response.id,
            title = response.title,
            overview = "Yapay Zeka tarafından size özel önerilen film.",
            posterPath = response.posterPath ?: "",
            releaseDate = "2026",
            rating = 8.5,
            genres = listOf("AI Recommendation")
        )
    } catch (e: Exception) {
        null
    }


    // --- ROOM (FAVORİ) FONKSİYONLARI ---

    fun getFavorites(): Flow<List<Movie>> {
        return favoriteMovieDao.getAllFavorites()
    }

    suspend fun addFavorite(movie: Movie) = favoriteMovieDao.insertMovie(movie)

    suspend fun removeFavorite(movie: Movie) = favoriteMovieDao.deleteMovie(movie)
}