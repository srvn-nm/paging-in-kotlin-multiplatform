package org.example.project.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Movie(
    @SerialName("imdbID") val imdbID: String,
    @SerialName("Title") val title: String,
    @SerialName("Year") val year: String,
    @SerialName("Poster") val poster: String
)

@Serializable
data class SearchResponse(
    @SerialName("Search")
    val search: List<Movie> = emptyList(),
    @SerialName("totalResults")
    val totalResults: String? = null,
    @SerialName("Response")
    val response: String
)


data class PagingState<T>(
    val data: List<T> = emptyList(),
    val currentPage: Int = 1,
    val isLoading: Boolean = false,
    val canLoadMore: Boolean = true,
    val errorMessage: String? = null
)