package org.example.project.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import app.cash.paging.compose.collectAsLazyPagingItems
import app.cash.paging.compose.itemKey
import io.kamel.core.Resource
import io.kamel.core.utils.cacheControl
import io.kamel.image.KamelImage
import io.kamel.image.asyncPainterResource
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.utils.CacheControl
import kotlinx.coroutines.launch
import org.example.project.models.Movie


@Composable
fun MoviesScreen(viewModel: MovieViewModel, modifier: Modifier = Modifier) {

    // Collects the Flow<PagingData<Movie>> into a LazyPagingItems object
    val lazyMovieItems = viewModel.movies.collectAsLazyPagingItems()

    var query by remember { mutableStateOf("Batman") }

    Column(modifier.fillMaxSize()) {

        // --- Search Input ---
        TextField(
            value = query,
            onValueChange = {
                query = it
                viewModel.updateQuery(it) // Triggers new Pager flow
            },
            label = { Text("Search Movies (min 3 chars)") },
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        )

        // --- Paged List ---
        var number = 0
        LazyColumn(Modifier.fillMaxSize()) {
            items(
                count = lazyMovieItems.itemCount,
                key = lazyMovieItems.itemKey { it.imdbID + number++} // Stable keying
            ) { index ->
                val movie = lazyMovieItems[index]
                if (movie != null) {
                    MovieItem(movie)
                    Divider()
                }
            }

            // --- Handle Load State (Append) ---
            lazyMovieItems.apply {
                when (loadState.append) {
                    is LoadState.Loading -> {
                        item { LoadingIndicator(Modifier.fillMaxWidth()) }
                    }
                    is LoadState.Error -> {
                        item { Text("Error loading more data.", color = MaterialTheme.colorScheme.error) }
                    }
                    else -> {}
                }
            }
        }
    }

    // --- Handle Initial Load State (Refresh) ---
    if (lazyMovieItems.loadState.refresh is LoadState.Loading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else if (lazyMovieItems.loadState.refresh is LoadState.Error) {
        Text("Initial load error: ${(lazyMovieItems.loadState.refresh as LoadState.Error).error.message}",
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(16.dp))
    }
}

@Composable
fun MovieItem(movie: Movie) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Placeholder for the poster image
        Box(modifier = Modifier.size(60.dp), contentAlignment = Alignment.Center) {
            val coroutineScope = rememberCoroutineScope()
            val snackbarHostState = remember { SnackbarHostState() }
            val painterResource: Resource<Painter> = asyncPainterResource(movie.poster) {

                // Customizes HTTP request
                requestBuilder { // this: HttpRequestBuilder
                    header("Key", "Value")
                    parameter("Key", "Value")
                    cacheControl(CacheControl.MAX_AGE)
                }

            }
            KamelImage(
                resource = painterResource,
                contentDescription = "Profile",
                onLoading = { progress -> CircularProgressIndicator(progress) },
                onFailure = { exception ->
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(
                            message = exception.message.toString(),
                            actionLabel = "Hide",
                            duration = SnackbarDuration.Short
                        )
                    }
                }
            )
            SnackbarHost(hostState = snackbarHostState, modifier = Modifier.padding(16.dp))
        }

        Column(Modifier.weight(1f).padding(start = 16.dp)) {
            Text(text = movie.title, style = MaterialTheme.typography.titleMedium)
            Text(text = "Year: ${movie.year}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "IMDb ID: ${movie.imdbID}", style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
fun LoadingIndicator(modifier: Modifier = Modifier) {
    Box(modifier.padding(16.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(Modifier.size(32.dp))
    }
}