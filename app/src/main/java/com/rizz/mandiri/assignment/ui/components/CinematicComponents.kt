package com.rizz.mandiri.assignment.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.animation.animateContentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.rizz.mandiri.assignment.features.movie.domain.entities.GenreEntity
import com.rizz.mandiri.assignment.features.movie.domain.entities.ProductionCompanyEntity
import com.rizz.mandiri.assignment.features.movie.domain.entities.ProductionCountryEntity
import com.rizz.mandiri.assignment.features.movie.domain.entities.SpokenLanguageEntity
import com.rizz.mandiri.assignment.features.movie.domain.entities.VideoResultEntity
import com.rizz.mandiri.assignment.ui.theme.MandiriAssignmentTheme

/**
 * Full-bleed backdrop with a vertical scrim gradient and title overlaid at the bottom.
 * [imageUrl] should be the fully resolved image URL.
 */
@Composable
fun HeroBanner(
    imageUrl: String,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(MaterialTheme.shapes.extraLarge)
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Gradient scrim so text stays readable over any image
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.55f to Color.Transparent,
                        1f to Color(0xE6141414)
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Vertically-oriented poster card (2:3 ratio) with the movie title below.
 */
@Composable
fun PosterCard(
    posterUrl: String,
    title: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    Column(
        modifier = modifier
            .width(120.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = posterUrl,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Small genre chip backed by the theme's extraSmall shape.
 */
@Composable
fun GenreChip(
    name: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

/**
 * Convenience overload that accepts a [GenreEntity] directly.
 */
@Composable
fun GenreChip(
    genre: GenreEntity,
    modifier: Modifier = Modifier,
) {
    GenreChip(name = genre.name.orEmpty(), modifier = modifier)
}

/**
 * Row title with an optional "See all" action aligned to the end.
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    onSeeAllClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (onSeeAllClick != null) {
            TextButton(onClick = onSeeAllClick) {
                Text(
                    text = "See all",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

/**
 * A small pill-shaped label for a single piece of movie metadata (year, runtime, rating, etc.).
 * Pass an optional [icon] to place an icon before the text.
 */
@Composable
fun MetadataPill(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    tint = MaterialTheme.colorScheme.tertiary
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

/**
 * Horizontal row of [MetadataPill] items built from a list of label strings.
 */
@Composable
fun MetadataPillRow(
    pills: List<String>,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(pills) { label ->
            MetadataPill(text = label)
        }
    }
}

/**
 * Synopsis block that keeps long plot summaries readable in a compact layout.
 */
@Composable
fun SynopsisBlock(
    synopsis: String,
    modifier: Modifier = Modifier,
    collapsedMaxLines: Int = 3,
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Text(
            text = synopsis,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = if (expanded) Int.MAX_VALUE else collapsedMaxLines,
            overflow = if (expanded) TextOverflow.Clip else TextOverflow.Ellipsis
        )
        TextButton(onClick = { expanded = !expanded }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (expanded) "Show less" else "Show more",
                    style = MaterialTheme.typography.labelMedium
                )
                Icon(
                    imageVector = if (expanded) {
                        Icons.Filled.KeyboardArrowUp
                    } else {
                        Icons.Filled.KeyboardArrowDown
                    },
                    contentDescription = null
                )
            }
        }
    }
}

/**
 * Horizontally scrollable rail of trailer thumbnails with a play button overlay.
 * [onTrailerClick] receives the selected [VideoResultEntity] so callers can open a player.
 */
@Composable
fun TrailerRail(
    trailers: List<VideoResultEntity>,
    onTrailerClick: (VideoResultEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        itemsIndexed(trailers, key = { index, trailer ->
            uniqueItemKey(trailer.entityId ?: trailer.key, index)
        }) { _, trailer ->
            TrailerItem(trailer = trailer, onClick = { onTrailerClick(trailer) })
        }
    }
}

@Composable
private fun TrailerItem(
    trailer: VideoResultEntity,
    onClick: () -> Unit,
) {
    val thumbnailUrl = if (trailer.site.equals("YouTube", ignoreCase = true) && !trailer.key.isNullOrBlank()) {
        "https://img.youtube.com/vi/${trailer.key}/hqdefault.jpg"
    } else {
        ""
    }

    Column(
        modifier = Modifier
            .width(180.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(MaterialTheme.shapes.small)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            if (thumbnailUrl.isNotBlank()) {
                AsyncImage(
                    model = thumbnailUrl,
                    contentDescription = trailer.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            // Play button overlay
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(Color(0xCC000000))
                    .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Play trailer",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = trailer.name.orEmpty(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Grid-style panel showing production companies, countries, and spoken languages.
 * Each section renders as a labeled block; items are laid out in a [FlowRow].
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductionMetaGrid(
    companies: List<ProductionCompanyEntity>,
    countries: List<ProductionCountryEntity>,
    languages: List<SpokenLanguageEntity>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (companies.isNotEmpty()) {
            ProductionMetaSection(
                label = "Production Companies",
                items = companies.mapNotNull { it.name }
            )
        }
        if (countries.isNotEmpty()) {
            ProductionMetaSection(
                label = "Countries",
                items = countries.mapNotNull { it.name }
            )
        }
        if (languages.isNotEmpty()) {
            ProductionMetaSection(
                label = "Languages",
                items = languages.mapNotNull { it.englishName?.takeIf { n -> n.isNotBlank() } ?: it.name }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductionMetaSection(label: String, items: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items.forEach { name ->
                MetadataPill(text = name)
            }
        }
    }
}

/**
 * Full-width primary action button using the Netflix-red primary color.
 */
@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = MaterialTheme.shapes.small
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Previews
// ---------------------------------------------------------------------------

@Preview(showBackground = true, backgroundColor = 0xFF141414)
@Composable
private fun PreviewHeroBanner() {
    MandiriAssignmentTheme {
        HeroBanner(
            imageUrl = "",
            title = "Dune: Part Two",
            subtitle = "2024 · Sci-Fi · Adventure"
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF141414)
@Composable
private fun PreviewGenreChip() {
    MandiriAssignmentTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(8.dp)) {
            GenreChip(name = "Action")
            GenreChip(name = "Sci-Fi")
            GenreChip(name = "Drama")
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF141414)
@Composable
private fun PreviewPosterCard() {
    MandiriAssignmentTheme {
        PosterCard(
            posterUrl = "",
            title = "Interstellar",
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF141414)
@Composable
private fun PreviewSectionHeader() {
    MandiriAssignmentTheme {
        SectionHeader(title = "Popular Movies", onSeeAllClick = {}, modifier = Modifier.padding(16.dp))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF141414)
@Composable
private fun PreviewMetadataPill() {
    MandiriAssignmentTheme {
        MetadataPill(
            text = "2024",
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF141414)
@Composable
private fun PreviewMetadataPillRow() {
    MandiriAssignmentTheme {
        MetadataPillRow(
            pills = listOf("2024", "PG-13", "148 min", "English"),
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF141414)
@Composable
private fun PreviewSynopsisBlock() {
    MandiriAssignmentTheme {
        SynopsisBlock(
            synopsis = "Paul Atreides unites with Chani and the Fremen while on a warpath of revenge against the conspirators who destroyed his family. Facing a choice between the love of his life and the fate of the known universe, he endeavors to prevent a terrible future only he can foresee.",
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF141414)
@Composable
private fun PreviewTrailerRail() {
    MandiriAssignmentTheme {
        TrailerRail(
            trailers = listOf(
                VideoResultEntity(
                    iso6391 = "en",
                    iso31661 = "US",
                    name = "Official Trailer",
                    key = "abc123",
                    site = "YouTube",
                    size = 1080,
                    type = "Trailer",
                    official = true,
                    publishedAt = "2024-03-01T12:00:00.000Z",
                    entityId = "1"
                )
            ),
            onTrailerClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF141414)
@Composable
private fun PreviewProductionMetaGrid() {
    MandiriAssignmentTheme {
        ProductionMetaGrid(
            companies = listOf(
                ProductionCompanyEntity(
                    id = 1,
                    name = "Legendary Pictures",
                    logoPath = null,
                    originCountry = "US"
                )
            ),
            countries = listOf(
                ProductionCountryEntity(
                    iso31661 = "US",
                    name = "United States of America"
                )
            ),
            languages = listOf(
                SpokenLanguageEntity(
                    englishName = "English",
                    iso6391 = "en",
                    name = "English"
                )
            ),
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF141414)
@Composable
private fun PreviewPrimaryActionButton() {
    MandiriAssignmentTheme {
        PrimaryActionButton(
            text = "Watch Now",
            icon = Icons.Filled.PlayArrow,
            onClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
