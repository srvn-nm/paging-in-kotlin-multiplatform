package org.example.project.presentation

import androidx.paging.PagingData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import org.example.project.models.Movie
import org.example.project.repository.MovieRepository

class MovieViewModel(private val repository: MovieRepository) {

    // State to manage the query and starting page
    private val searchState = MutableStateFlow(SearchParameters("batman", 1))

    // Exposes the flow of PagingData
    @OptIn(ExperimentalCoroutinesApi::class)
    val movies: Flow<PagingData<Movie>> = searchState.flatMapLatest { params ->
        repository.getMovies(params.query, params.startPage)
    }

    fun updateQuery(newQuery: String) {
        if (newQuery.length >= 3) {
            // Reset to page 1 whenever the query changes
            searchState.update { it.copy(query = newQuery, startPage = 1) }
        }
    }

    private data class SearchParameters(
        val query: String,
        val startPage: Int
    )
}