package com.example.movieaap.Navigation



import FavoritesScreen
import HomeScreen
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.movieaap.MovieApplication
import com.example.movieaap.Screen.*
import com.example.movieaap.screen.MovieListScreen
import com.example.movieaap.viewmodel.ThemeViewModel

@Composable
fun AppNavigation(themeViewModel: ThemeViewModel) {
    val navController = rememberNavController()

    // 1. ViewModel'i burada bir kez oluşturuyoruz (Shared ViewModel)
    val homeViewModel: HomeViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repository = MovieApplication.instance.container.movieRepository
                @Suppress("UNCHECKED_CAST")
                return HomeViewModel(repository) as T
            }
        }
    )

    NavHost(navController = navController, startDestination = "home") {

        // --- ANA SAYFA ---
        composable("home") {
            HomeScreen(
                homeViewModel = homeViewModel,
                onSearchClick = { navController.navigate("search") },
                onProfileClick = { navController.navigate("profile") },
                onSettingsClick = { navController.navigate("settings") },
                onFavoritesClick = { navController.navigate("favorites") }, // Favorilere git
                onMovieClick = { movieId -> navController.navigate("detail/$movieId") },
                onShowAllClick = { category -> navController.navigate("movieList/$category") }
            )
        }

        // --- FAVORİLER SAYFASI ---
        composable("favorites") {
            FavoritesScreen(
                viewModel = homeViewModel, // Aynı ViewModel'i paylaşıyoruz
                onMovieClick = { movieId -> navController.navigate("detail/$movieId") },
                onBack = { navController.popBackStack() }
            )
        }

        // --- ARAMA SAYFASI ---
        composable("search") {
            SearchScreen(
                onMovieClick = { movieId -> navController.navigate("detail/$movieId") },
                onNavigateUp = { navController.popBackStack() }
            )
        }

        // --- AYARLAR ---
        composable("settings") {
            SettingsScreen(navController = navController, themeViewModel = themeViewModel)
        }

        // --- FİLM DETAY ---
        composable(
            route = "detail/{movieId}",
            arguments = listOf(navArgument("movieId") { type = NavType.IntType })
        ) { backStackEntry ->
            val movieId = backStackEntry.arguments?.getInt("movieId") ?: 0
            MovieDetailScreen(
                movieId = movieId,
                onBack = { navController.popBackStack() }
            )
        }

        // --- PROFİL ---
        composable("profile") {
            ProfileScreen(onBack = { navController.popBackStack() })
        }

        // --- KATEGORİ LİSTESİ (SHOW ALL) ---
        composable(
            route = "movieList/{category}",
            arguments = listOf(navArgument("category") { type = NavType.StringType })
        ) { backStackEntry ->
            val category = backStackEntry.arguments?.getString("category") ?: ""
            MovieListScreen(
                category = category,
                onMovieClick = { movieId -> navController.navigate("detail/$movieId") },
                onNavigateUp = { navController.popBackStack() }
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(onBack: () -> Unit) {
    Scaffold(topBar = { TopAppBar(title = {Text("Profile")}, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "")}})}) {
        Box(modifier = Modifier.fillMaxSize().padding(it), contentAlignment = Alignment.Center) {
            Text("Profil Sayfası")
        }
    }
}