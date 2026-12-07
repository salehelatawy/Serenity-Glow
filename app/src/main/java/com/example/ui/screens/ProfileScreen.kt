package com.example.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.sp
import com.example.data.SerenityCatalog
import com.example.data.SerenityStrings
import com.example.model.SavedArtworkItem
import com.example.ui.components.GlassCard
import com.example.ui.components.ParchmentQuoteFrame
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentBlueSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.WarmDanger
import com.example.viewmodel.SerenityUiState

@Composable
fun ProfileScreen(
    state: SerenityUiState,
    strings: SerenityStrings,
    onOpenSavedArtwork: (SavedArtworkItem) -> Unit,
    onExportSavedArtwork: (SavedArtworkItem) -> Unit,
    onDeleteSavedArtwork: (SavedArtworkItem) -> Unit,
    onToggleLanguage: () -> Unit,
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val favQuotes = remember(state.favQuoteIds) {
        SerenityCatalog.quotes.filter { it.id in state.favQuoteIds }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Saved Artworks Gallery
        GlassCard(contentPadding = 16.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.profileGalleryTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary
                )
                Surface(
                    shape = CircleShape,
                    color = AccentBlueSoft
                ) {
                    Text(
                        text = "${state.savedArtworks.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (state.savedArtworks.isEmpty()) {
                Text(
                    text = strings.profileGalleryEmpty,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            } else {
                val rows = state.savedArtworks.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { item ->
                                SavedArtworkCard(
                                    item = item,
                                    strings = strings,
                                    onOpen = { onOpenSavedArtwork(item) },
                                    onExport = { onExportSavedArtwork(item) },
                                    onDelete = { onDeleteSavedArtwork(item) },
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
        }

        // Favorite Quotes Card
        GlassCard(contentPadding = 16.dp) {
            Text(
                text = strings.profileFavQuotesTitle,
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (favQuotes.isEmpty()) {
                Text(
                    text = strings.profileFavQuotesEmpty,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    favQuotes.forEach { q ->
                        ParchmentQuoteFrame(
                            quoteText = q.text.resolve(state.lang),
                            authorText = "— ${q.author.resolve(state.lang)}"
                        )
                    }
                }
            }
        }

        // Settings & External Artwork Guide Card
        GlassCard(contentPadding = 16.dp) {
            Text(
                text = strings.profileSettingsTitle,
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.lblSettingLang,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    onClick = onToggleLanguage,
                    shape = CircleShape,
                    color = Color(0xFFF6F2EC),
                    border = BorderStroke(1.dp, Color(0xFFE7E0D6)),
                    modifier = Modifier.testTag("profile_lang_toggle_button")
                ) {
                    Text(
                        text = strings.profileLangToggle,
                        style = MaterialTheme.typography.labelMedium,
                        color = InkPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Format Guide Info Box
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFFAF6F0),
                border = BorderStroke(1.dp, Color(0xFFEBE2D5))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = strings.importGuideTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = strings.importGuideBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onImportClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                        modifier = Modifier.testTag("profile_import_artwork_button")
                    ) {
                        Text(
                            text = strings.importGuideBtn,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedArtworkCard(
    item: SavedArtworkItem,
    strings: SerenityStrings,
    onOpen: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bmp = remember(item.previewPath) {
        BitmapFactory.decodeFile(item.previewPath)?.asImageBitmap()
    }

    Surface(
        modifier = modifier.testTag("saved_artwork_${item.id}"),
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, Color(0xFFECE5DB))
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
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
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Text(
                text = item.title,
                style = MaterialTheme.typography.labelMedium,
                color = InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MiniActionPill(
                    label = strings.btnOpen,
                    bg = AccentBlueSoft,
                    fg = InkPrimary,
                    onClick = onOpen,
                    modifier = Modifier.weight(1f)
                )
                MiniActionPill(
                    label = strings.btnDownload,
                    bg = Color(0xFFF6F2EC),
                    fg = InkPrimary,
                    onClick = onExport,
                    modifier = Modifier.weight(1f)
                )
                MiniActionPill(
                    label = strings.btnDelete,
                    bg = Color(0xFFFDF2F2),
                    fg = WarmDanger,
                    onClick = onDelete,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MiniActionPill(
    label: String,
    bg: Color,
    fg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bg
    ) {
        Box(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
