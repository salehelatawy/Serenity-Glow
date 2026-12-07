package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.SerenityCatalog
import com.example.data.SerenityStrings
import com.example.engine.ArtworkRenderer
import com.example.model.ArtworkItem
import com.example.ui.components.GlassCard
import com.example.ui.components.QuoteCard
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentBlueSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.viewmodel.SerenityUiState

@Composable
fun HomeScreen(
    state: SerenityUiState,
    strings: SerenityStrings,
    canvasBitmap: Bitmap?,
    onResumeColoring: () -> Unit,
    onSelectArtwork: (String) -> Unit,
    onImportClick: () -> Unit,
    onToggleQuoteFav: () -> Unit,
    onNextQuote: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeQuote = SerenityCatalog.quotes[state.quoteIndex]

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Continue Last Artwork Card
        GlassCard(contentPadding = 16.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.homeContinueTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = AccentBlueSoft
                ) {
                    Text(
                        text = strings.homeContinueBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val previewImage = remember(canvasBitmap, state.canvasVersion) {
                    canvasBitmap?.asImageBitmap()
                }
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFFFFCF7))
                        .border(1.dp, Color(0xFFEAE3D8), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (previewImage != null) {
                        Image(
                            bitmap = previewImage,
                            contentDescription = state.activeArtwork.title.resolve(state.lang),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = state.activeArtwork.title.resolve(state.lang),
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = strings.regionsLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onResumeColoring,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                        modifier = Modifier.testTag("home_resume_coloring_button")
                    ) {
                        Text(
                            text = strings.homeResumeBtn,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Curated Coloring Library Card
        GlassCard(contentPadding = 16.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.homeLibraryTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary
                )
                TextButton(
                    onClick = onImportClick,
                    modifier = Modifier.testTag("home_import_artwork_button")
                ) {
                    Text(
                        text = strings.homeImportLink,
                        style = MaterialTheme.typography.labelMedium,
                        color = AccentBlue
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val rows = state.artworks.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { art ->
                            ArtworkLibraryCard(
                                artwork = art,
                                title = art.title.resolve(state.lang),
                                selected = art.id == state.activeArtworkId,
                                onClick = { onSelectArtwork(art.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Daily Calm Reflection Quote
        QuoteCard(
            heading = strings.homeQuoteHeading,
            quote = activeQuote,
            lang = state.lang,
            isFavorite = activeQuote.id in state.favQuoteIds,
            onToggleFavorite = onToggleQuoteFav,
            onNextQuote = onNextQuote
        )
    }
}

@Composable
private fun ArtworkLibraryCard(
    artwork: ArtworkItem,
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val thumb = remember(artwork.id, artwork.customFilePath) {
        ArtworkRenderer.renderArtworkBitmap(artwork, size = 240).asImageBitmap()
    }

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("library_artwork_${artwork.id}"),
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.85f),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) AccentBlue else Color(0xFFECE5DB)
        )
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFFFFCF7))
                    .border(1.dp, Color(0xFFF0EAE1), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = thumb,
                    contentDescription = title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
