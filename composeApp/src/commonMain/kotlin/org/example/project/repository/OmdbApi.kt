package org.example.project.repository

import app.cash.paging.Pager
import app.cash.paging.PagingConfig
import app.cash.paging.PagingData
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.coroutines.flow.Flow
import org.example.project.models.Movie
import org.example.project.models.SearchResponse
import org.example.project.repository.models.ApiConfig

class MovieService(private val client: HttpClient) {

    suspend fun searchMovies(query: String, page: Int): SearchResponse {
        return client.get(ApiConfig.BASE_URL) {
            parameter("s", query)      // Search term
            parameter("page", page)    // Paging parameter
            parameter("apikey", ApiConfig.API_KEY) // API Key
        }.body<SearchResponse>()
    }
}

class MovieRepository(private val service: MovieService) {

    fun getMovies(query: String, startPage: Int = 1): Flow<PagingData<Movie>> {
        return Pager(
            // PagingConfig remains the same
            config = PagingConfig(pageSize = 10, initialLoadSize = 10, enablePlaceholders = false),
            // Uses the Cash App PagingSource
            pagingSourceFactory = { MoviePagingSource(service, query, startPage) }
        ).flow
    }
}