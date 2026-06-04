package com.rizz.mandiri.assignment.features.movie.presentation.movieListScreen

import androidx.paging.PagingData
import com.rizz.mandiri.assignment.features.movie.domain.entities.MovieResultEntity
import kotlinx.coroutines.flow.Flow

internal fun shouldRequestInitialMovieLoad(
    movies: Flow<PagingData<MovieResultEntity>>?,
): Boolean = movies == null
