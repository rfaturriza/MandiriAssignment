@file:OptIn(ExperimentalLayoutApi::class)

package com.rizz.mandiri.assignment.features.movie.presentation.movieDetailScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.rizz.mandiri.assignment.core.utils.Constants
import com.rizz.mandiri.assignment.features.movie.domain.entities.ReviewResultEntity
import com.rizz.mandiri.assignment.features.movie.domain.entities.VideoResultEntity
import com.rizz.mandiri.assignment.features.movie.presentation.movieDetailScreen.components.YoutubeScreen
import com.rizz.mandiri.assignment.ui.components.ErrorContainer
import com.rizz.mandiri.assignment.ui.components.LoadingContainer
import com.rizz.mandiri.assignment.ui.components.GenreChip
import com.rizz.mandiri.assignment.ui.components.HeroBanner
import com.rizz.mandiri.assignment.ui.components.MetadataPillRow
import com.rizz.mandiri.assignment.ui.components.PrimaryActionButton
import com.rizz.mandiri.assignment.ui.components.ProductionMetaGrid
import com.rizz.mandiri.assignment.ui.components.SectionHeader
import com.rizz.mandiri.assignment.ui.components.SynopsisBlock
import com.rizz.mandiri.assignment.ui.components.TrailerRail
import com.rizz.mandiri.assignment.ui.theme.MandiriAssignmentTheme
import com.rizz.mandiri.assignment.ui.theme.WarmAmber

@Composable
fun DetailMovieScreen(
    state: DetailMovieState,
    onEvent: (DetailMovieEvent) -> Unit,
) {
    LaunchedEffect(Unit) {
        onEvent(DetailMovieEvent.GetDetailMovie)
        onEvent(DetailMovieEvent.GetReviewers)
        onEvent(DetailMovieEvent.GetTrailers)
    }

    ReviewsDialog(
        openDialog = state.isDialogOpen,
        onCloseDialog = { onEvent(DetailMovieEvent.CloseDialog) },
        state = state,
        onRetry = { onEvent(DetailMovieEvent.GetReviewers) }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when {
            state.isFetchingDetail -> LoadingContainer()
            state.detailMovie == null -> ErrorContainer(
                onRetry = { onEvent(DetailMovieEvent.GetDetailMovie) }
            )
            else -> DetailMovieContent(state = state, onEvent = onEvent)
        }

        // Floating back button — always visible at the top-start edge
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = 8.dp, top = 4.dp)
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(0x80000000))
                .clickable { onEvent(DetailMovieEvent.NavigateBack) },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun DetailMovieContent(
    state: DetailMovieState,
    onEvent: (DetailMovieEvent) -> Unit,
) {
    val movie = state.detailMovie ?: return
    val trailers = state.trailers.orEmpty()
    var selectedTrailer by remember { mutableStateOf<VideoResultEntity?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Full-bleed hero banner using backdrop (falling back to poster)
        item {
            val heroImageUrl = Constants.BASE_IMAGE_URL +
                    (movie.backdropPath?.takeIf { it.isNotBlank() } ?: movie.posterPath.orEmpty())
            HeroBanner(
                imageUrl = heroImageUrl,
                title = movie.title.orEmpty(),
            )
        }

        // Metadata pills + genre chips
        item {
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val pills = buildList {
                    movie.releaseDate?.take(4)?.takeIf { it.isNotBlank() }?.let { add(it) }
                    movie.voteAverage?.let { add("★ ${"%.1f".format(it)}") }
                    movie.popularity?.let { add("${"%.0f".format(it)} fans") }
                }
                if (pills.isNotEmpty()) {
                    MetadataPillRow(pills = pills)
                }
                if (movie.genres.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        movie.genres.forEach { genre -> GenreChip(genre = genre) }
                    }
                }
            }
        }

        // Synopsis
        if (!movie.overview.isNullOrBlank()) {
            item {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(top = 20.dp)
                ) {
                    SectionHeader(title = "Synopsis")
                    Spacer(modifier = Modifier.height(8.dp))
                    SynopsisBlock(synopsis = movie.overview)
                }
            }
        }

        // Trailers rail + inline player
        if (trailers.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(top = 24.dp)
                ) {
                    SectionHeader(title = "Trailers")
                    Spacer(modifier = Modifier.height(8.dp))
                    TrailerRail(
                        trailers = trailers,
                        onTrailerClick = { trailer ->
                            selectedTrailer =
                                if (selectedTrailer?.key == trailer.key) null else trailer
                        }
                    )
                }
            }

            if (selectedTrailer != null) {
                item(key = "player_${selectedTrailer!!.key}") {
                    Column(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .padding(top = 12.dp)
                    ) {
                        Text(
                            text = selectedTrailer!!.name.orEmpty(),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(MaterialTheme.shapes.small)
                        ) {
                            YoutubeScreen(
                                videoId = selectedTrailer!!.key.orEmpty(),
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }

        // See Reviews button
        item {
            PrimaryActionButton(
                text = "See Reviews",
                onClick = { onEvent(DetailMovieEvent.OpenDialog) },
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 24.dp)
            )
        }

        // Production details grid
        if (movie.productionCompanies.isNotEmpty() ||
            movie.productionCountries.isNotEmpty() ||
            movie.spokenLanguages.isNotEmpty()
        ) {
            item {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(top = 28.dp)
                ) {
                    SectionHeader(title = "Production Details")
                    Spacer(modifier = Modifier.height(12.dp))
                    ProductionMetaGrid(
                        companies = movie.productionCompanies,
                        countries = movie.productionCountries,
                        languages = movie.spokenLanguages
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.navigationBarsPadding())
        }
    }
}

@Composable
private fun ReviewsDialog(
    openDialog: Boolean,
    onCloseDialog: () -> Unit,
    state: DetailMovieState,
    onRetry: () -> Unit,
) {
    if (!openDialog) return

    val reviews = state.reviewers?.collectAsLazyPagingItems()

    Dialog(
        onDismissRequest = onCloseDialog,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (reviews?.loadState?.refresh) {
                is LoadState.Error -> ErrorContainer(onRetry = onRetry)
                is LoadState.Loading -> LoadingContainer()
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            top = 72.dp,
                            start = 16.dp,
                            end = 16.dp,
                            bottom = 32.dp
                        )
                    ) {
                        if (reviews?.itemCount == 0) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 48.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No reviews yet.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        items(reviews?.itemCount ?: 0) { index ->
                            reviews?.get(index)?.let { review ->
                                ReviewItem(review = review)
                                Divider(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    thickness = 1.dp,
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }

                        when (reviews?.loadState?.append) {
                            is LoadState.Error -> item {
                                ErrorContainer(onRetry = { reviews.retry() })
                            }
                            is LoadState.Loading -> item {
                                LoadingContainer(message = "Loading more reviews…")
                            }
                            else -> Unit
                        }
                    }
                }
            }

            // Dialog top bar pinned above the list
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Reviews",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable(onClick = onCloseDialog),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ReviewItem(review: ReviewResultEntity) {
    val rating = review.authorDetails?.rating ?: 0.0
    val ratingText = rating.toString().trimEnd('0').trimEnd('.')
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = review.authorDetails?.username.orEmpty()
                    .ifBlank { review.author.orEmpty() },
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            if (rating > 0) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = WarmAmber,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = ratingText,
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmAmber
                    )
                }
            }
        }
        Text(
            text = review.content.orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF141414)
@Composable
private fun PreviewDetailMovieScreen() {
    MandiriAssignmentTheme {
        DetailMovieScreen(
            state = DetailMovieState(),
            onEvent = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF141414)
@Composable
private fun PreviewReviewsDialog() {
    MandiriAssignmentTheme {
        ReviewsDialog(
            openDialog = true,
            onCloseDialog = {},
            state = DetailMovieState(),
            onRetry = {}
        )
    }
}