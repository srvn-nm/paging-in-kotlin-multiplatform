package org.example.project.repository


import app.cash.paging.PagingSource
import app.cash.paging.PagingState
import org.example.project.models.Movie
import kotlin.math.ceil

class MoviePagingSource(
    private val service: MovieService,
    private val query: String,
    private val initialPage: Int = 1
) : PagingSource<Int, Movie>() { // Key is page number (Int), Value is Movie

    override fun getRefreshKey(state: PagingState<Int, Movie>): Int? {
        // Return the closest page number to the currently visible item
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Movie> {
        return try {
            val currentPage = params.key ?: initialPage

            // 1. Fetch data from the network
            val response = service.searchMovies(query, currentPage)

            // 2. Handle API error (e.g., search term too short, no results)
            if (response.response == "False") {
                return LoadResult.Page(
                    data = emptyList(),
                    prevKey = null,
                    nextKey = null
                )
            }

            val movies = response.search

            // 3. Calculate total pages for robust pagination control
            val totalResults = response.totalResults?.toIntOrNull() ?: 0
            // Assuming 10 items per page from OMDb API (10 items / page)
            val totalPages = if (totalResults > 0) ceil(totalResults.toDouble() / 10).toInt() else 0

            // 4. Determine prevKey and nextKey

            // We can only go back if we are past page 1
            val prevKey = if (currentPage > 1) currentPage - 1 else null

            // We can only go forward if the current page is less than the total pages
            val nextKey = if (currentPage < totalPages) currentPage + 1 else null

            // 5. Return the Paging data package
            LoadResult.Page(
                data = movies,
                prevKey = prevKey,
                nextKey = nextKey
            )
        } catch (e: Exception) {
            // Handle network errors (IO exceptions, timeouts, etc.)
            LoadResult.Error(e)
        }
    }
}