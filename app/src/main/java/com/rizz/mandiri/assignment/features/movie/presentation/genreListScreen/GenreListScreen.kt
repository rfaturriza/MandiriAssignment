package com.rizz.mandiri.assignment.features.movie.presentation.genreListScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rizz.mandiri.assignment.features.movie.domain.entities.GenreEntity
import com.rizz.mandiri.assignment.ui.components.ErrorContainer
import com.rizz.mandiri.assignment.ui.theme.MandiriAssignmentTheme
import com.rizz.mandiri.assignment.ui.theme.NetflixRed

private val cardAccentColors = listOf(
    Color(0xFF1C3F60),
    Color(0xFF5C1A1A),
    Color(0xFF1A4A2E),
    Color(0xFF4A3000),
    Color(0xFF3D1A5C),
    Color(0xFF00404A),
    Color(0xFF4A2000),
    Color(0xFF3A3A00),
    Color(0xFF004050),
    Color(0xFF50001A),
    Color(0xFF1A1A4A),
    Color(0xFF2A4A00),
)

@Composable
fun GenreListScreen(
    state: GenreListState,
    onEvent: (GenreListEvent) -> Unit,
) {
    LaunchedEffect(state.genresResult.second) {
        if (state.genresResult.second?.isEmpty() == true) {
            onEvent(GenreListEvent.GetGenres)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (state.genresResult.second == null) {
            ErrorContainer(onRetry = { onEvent(GenreListEvent.GetGenres) })
        } else {
            val genres = state.genresResult.second.orEmpty()
            if (genres.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                        .statusBarsPadding(),
                    verticalArrangement = Arrangement.Top,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    GenreListHeader()
                    Box(
                        modifier = Modifier
                            .padding(top = 24.dp)
                            .height(220.dp)
                    ) {
                        ErrorContainer(
                            message = "No genres available right now.",
                            onRetry = { onEvent(GenreListEvent.GetGenres) }
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 0.dp,
                        bottom = 32.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        GenreListHeader()
                    }
                    items(count = genres.size) { index ->
                        val genre = genres[index]
                        GenreCard(
                            genre = genre,
                            accentColor = cardAccentColors[index % cardAccentColors.size],
                            onClick = { onEvent(GenreListEvent.NavigateToMovieList(genre)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GenreListHeader(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 16.dp, bottom = 8.dp)
    ) {
        Text(
            text = "MOO-FLIX",
            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 4.sp),
            color = NetflixRed,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Choose Your\nGenre",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            lineHeight = 40.sp,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Explore thousands of movies by genre",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun GenreCard(
    genre: GenreEntity,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.5f)
            .clip(MaterialTheme.shapes.medium)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(accentColor, Color(0xFF1A1A1A))
                )
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = genre.name.orEmpty(),
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF141414)
@Composable
private fun GenreListScreenPreview() {
    MandiriAssignmentTheme {
        GenreListScreen(
            state = GenreListState(
                genresResult = Pair(
                    false,
                    listOf(
                        GenreEntity(id = 28, name = "Action"),
                        GenreEntity(id = 35, name = "Comedy"),
                        GenreEntity(id = 18, name = "Drama"),
                        GenreEntity(id = 27, name = "Horror"),
                        GenreEntity(id = 878, name = "Science Fiction"),
                        GenreEntity(id = 10749, name = "Romance"),
                        GenreEntity(id = 16, name = "Animation"),
                        GenreEntity(id = 99, name = "Documentary"),
                    )
                )
            ),
            onEvent = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF141414)
@Composable
private fun GenreListErrorPreview() {
    MandiriAssignmentTheme {
        GenreListScreen(
            state = GenreListState(genresResult = Pair(false, null)),
            onEvent = {}
        )
    }
}