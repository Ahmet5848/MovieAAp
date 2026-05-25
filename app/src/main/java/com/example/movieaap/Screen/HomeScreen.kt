import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Favorite // Favori ikonu için
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext // Context erişimi için
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.movieaap.Components.MovieItem
import com.example.movieaap.Components.MovieRow
import com.example.movieaap.MovieApplication // Application sınıfın
import com.example.movieaap.R
import com.example.movieaap.Screen.HomeViewModel
import androidx.compose.foundation.lazy.grid.items

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onSearchClick: () -> Unit,
    onProfileClick: () -> Unit,
    onMovieClick: (Int) -> Unit,
    onSettingsClick: () -> Unit,
    onFavoritesClick: () -> Unit, // Favoriler ekranına gitmek için yeni ekledik
    onShowAllClick: (category: String) -> Unit,
    homeViewModel: HomeViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                // HATA DÜZELTME: AppContainer artık object değil, Application üzerinden erişiyoruz.
                // Not: LocalContext.current burada kullanılamaz, o yüzden bu factory genelde
                // çağrıldığı yerden (NavGraph vb.) beslenmelidir. Şimdilik çözüm:
                val repository = (com.example.movieaap.MovieApplication.instance).container.movieRepository

                @Suppress("UNCHECKED_CAST")
                return HomeViewModel(repository) as T
            }
        }
    )
) {
    val uiState by homeViewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name), fontWeight = FontWeight.Bold) },
                actions = {
                    // --- FAVORİLER İKONU ---
                    IconButton(onClick = onFavoritesClick) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Favorites"
                        )
                    }
                    // --- PROFİL İKONU ---
                    IconButton(onClick = onProfileClick) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profile")
                    }
                    // --- AYARLAR İKONU ---
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.icon_desc_settings)
                        )
                    }
                }
            )
        },
        bottomBar = {
            BottomNavigationBar(onSearchClick = onSearchClick)
        }
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
            ) {
                MovieRow(
                    title = stringResource(R.string.now_playing),
                    movies = uiState.nowPlayingMovies,
                    favoriteMovies = uiState.favoriteMovies, // EKLEDİK
                    onFavoriteClick = { movie -> homeViewModel.toggleFavorite(movie) }, // EKLEDİK
                    onShowAllClick = { onShowAllClick("now_playing") },
                    onMovieClick = onMovieClick
                )

                MovieRow(
                    title = stringResource(R.string.popular),
                    movies = uiState.popularMovies,
                    favoriteMovies = uiState.favoriteMovies, // EKLEDİK
                    onFavoriteClick = { movie -> homeViewModel.toggleFavorite(movie) }, // EKLEDİK
                    onShowAllClick = { onShowAllClick("popular") },
                    onMovieClick = onMovieClick
                )

                MovieRow(
                    title = stringResource(R.string.top_rated),
                    movies = uiState.topRatedMovies,
                    favoriteMovies = uiState.favoriteMovies, // EKLEDİK
                    onFavoriteClick = { movie -> homeViewModel.toggleFavorite(movie) }, // EKLEDİK
                    onShowAllClick = { onShowAllClick("top_rated") },
                    onMovieClick = onMovieClick
                )

                MovieRow(
                    title = stringResource(R.string.upcoming),
                    movies = uiState.upcomingMovies,
                    favoriteMovies = uiState.favoriteMovies, // EKLEDİK
                    onFavoriteClick = { movie -> homeViewModel.toggleFavorite(movie) }, // EKLEDİK
                    onShowAllClick = { onShowAllClick("upcoming") },
                    onMovieClick = onMovieClick
                )
            }
        }
    }
}

@Composable
fun BottomNavigationBar(onSearchClick: () -> Unit) {
    NavigationBar {
        NavigationBarItem(
            selected = true,
            onClick = { /* Zaten ana sayfadayız */ },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text(stringResource(R.string.home)) }
        )
        NavigationBarItem(
            selected = false,
            onClick = onSearchClick,
            icon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            label = { Text(stringResource(R.string.search)) }
        )
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    viewModel: HomeViewModel,
    onMovieClick: (Int) -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Favorilerim") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(8.dp)
        ) {
            items(items = uiState.favoriteMovies) { movie ->
                MovieItem(
                    movie = movie,
                    onClick = { onMovieClick(movie.id) }
                )
            }
        }
    }
}