@file:OptIn(ExperimentalMaterialApi::class)

package com.rizz.mandiri.assignment.features.movie.presentation.movieListScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.rizz.mandiri.assignment.core.utils.Constants.Companion.BASE_IMAGE_URL
import com.rizz.mandiri.assignment.features.movie.domain.entities.GenreEntity
import com.rizz.mandiri.assignment.features.movie.domain.entities.MovieResultEntity
import com.rizz.mandiri.assignment.ui.components.ErrorContainer
import com.rizz.mandiri.assignment.ui.components.HeroBanner
import com.rizz.mandiri.assignment.ui.components.LoadingContainer
import com.rizz.mandiri.assignment.ui.components.PosterCard
import com.rizz.mandiri.assignment.ui.components.SectionHeader
import com.rizz.mandiri.assignment.ui.components.uniqueItemKey
import com.rizz.mandiri.assignment.ui.theme.MandiriAssignmentTheme

@Composable
fun MovieListScreen(
    state: MovieListState,
    onEvent: (MovieListEvent) -> Unit,
) {
    val movies = state.movies?.collectAsLazyPagingItems()
    val shouldLoadInitial = shouldRequestInitialMovieLoad(state.movies)

    LaunchedEffect(state.movies) {
        if (shouldLoadInitial) {
            onEvent(MovieListEvent.GetMovies)
        }
    }

    val isRefreshing = movies?.loadState?.refresh is LoadState.Loading && movies.itemCount > 0
    val refreshState = rememberPullRefreshState(
        refreshing = isRefreshing,
        onRefresh = { movies?.refresh() },
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .pullRefresh(refreshState)
    ) {
        when {
            shouldLoadInitial -> LoadingContainer()
            movies?.loadState?.refresh is LoadState.Error && movies.itemCount == 0 -> {
                ErrorContainer(onRetry = { onEvent(MovieListEvent.GetMovies) })
            }

            else -> {
                val heroMovie = movies?.let { paged ->
                    (0 until minOf(paged.itemCount, 10)).firstNotNullOfOrNull { paged.peek(it) }
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        BrowseHeroSection(
                            heroMovie = heroMovie,
                            genre = state.genre,
                        )
                    }

                    item(span = { GridItemSpan(maxLineSpan) }) {
                        SectionHeader(
                            title = "All ${state.genre?.name ?: "Movies"}",
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }

                    items(
                        count = movies?.itemCount ?: 0,
                        key = { index ->
                            uniqueItemKey(movies?.peek(index)?.id, index)
                        },
                    ) { index ->
                        movies?.get(index)?.let { movie ->
                            PosterCard(
                                posterUrl = BASE_IMAGE_URL + movie.posterPath,
                                title = movie.title.orEmpty(),
                                modifier = Modifier.padding(4.dp),
                                onClick = { onEvent(MovieListEvent.NavigateToDetail(movie)) },
                            )
                        }
                    }

                    when (movies?.loadState?.append) {
                        is LoadState.Error -> {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                AppendErrorPanel(onRetry = { movies.retry() })
                            }
                        }

                        is LoadState.Loading -> {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                AppendLoadingPanel()
                            }
                        }

                        else -> Unit
                    }
                }
            }
        }

        PullRefreshIndicator(
            refreshing = isRefreshing,
            state = refreshState,
            modifier = Modifier.align(Alignment.TopCenter),
        )

        IconButton(
            onClick = { onEvent(MovieListEvent.NavigateBack) },
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = 8.dp, top = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color.White,
            )
        }
    }
}

@Composable
private fun BrowseHeroSection(
    heroMovie: MovieResultEntity?,
    genre: GenreEntity?,
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        if (heroMovie != null) {
            val imageUrl = when {
                !heroMovie.backdropPath.isNullOrBlank() -> BASE_IMAGE_URL + heroMovie.backdropPath
                !heroMovie.posterPath.isNullOrBlank() -> BASE_IMAGE_URL + heroMovie.posterPath
                else -> ""
            }
            val subtitle = buildString {
                heroMovie.releaseDate?.take(4)?.takeIf { it.isNotBlank() }?.let { append(it) }
                genre?.name?.takeIf { !it.isNullOrBlank() }?.let {
                    if (isNotEmpty()) append(" · ")
                    append(it)
                }
            }
            HeroBanner(
                imageUrl = imageUrl,
                title = heroMovie.title.orEmpty(),
                subtitle = subtitle.ifBlank { null },
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(MaterialTheme.colorScheme.surface)
            )
        }
    }
}

@Composable
private fun AppendLoadingPanel() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.primary,
            strokeWidth = 2.dp,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun AppendErrorPanel(onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .clip(MaterialTheme.shapes.small)
                .background(MaterialTheme.colorScheme.primary)
                .clickable(onClick = onRetry)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = "Retry",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF141414)
@Composable
private fun PreviewMovieListEmpty() {
    MandiriAssignmentTheme {
        MovieListScreen(
            state = MovieListState(genre = GenreEntity(id = 28, name = "Action")),
            onEvent = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF141414)
@Composable
private fun PreviewAppendLoadingPanel() {
    MandiriAssignmentTheme {
        AppendLoadingPanel()
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF141414)
@Composable
private fun PreviewAppendErrorPanel() {
    MandiriAssignmentTheme {
        AppendErrorPanel(onRetry = {})
    }
}
