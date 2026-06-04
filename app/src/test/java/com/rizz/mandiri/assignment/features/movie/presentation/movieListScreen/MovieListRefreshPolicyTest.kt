package com.rizz.mandiri.assignment.features.movie.presentation.movieListScreen

import androidx.paging.PagingData
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlinx.coroutines.flow.flowOf

class MovieListRefreshPolicyTest {

    @Test
    fun `initial movie load is requested only when paging flow is missing`() {
        assertTrue(shouldRequestInitialMovieLoad(null))
        assertFalse(shouldRequestInitialMovieLoad(flowOf(PagingData.empty())))
    }
}
