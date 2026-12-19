package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AspectRatioOption
import com.example.data.model.CoverConfig
import com.example.data.model.CoverLayerTab
import com.example.media.SrtUtils
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.CardInkDark
import com.example.ui.theme.PastelLavender
import com.example.ui.theme.PastelLime
import com.example.ui.theme.PastelMint
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioInkMuted
import com.example.ui.theme.StudioLime
import com.example.ui.theme.StudioOnLime
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.StudioSurface

@Composable
fun CoverScreen(
    cover: CoverConfig,
    extractedFrames: List<Pair<Long, Bitmap>>,
    onUpdateCover: ((CoverConfig) -> CoverConfig) -> Unit,
    onSaveCoverPng: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var showDurationDialog by remember { mutableStateOf(false) }

    val selectedFrame = extractedFrames.getOrNull(cover.selectedFrameIndex)?.second

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        StudioTopBar(
            title = "Cover",
            subtitle = "Recap Thumbnail Maker",
            onBack = onBack,
            trailing = {
                Button(
                    onClick = onSaveCoverPng,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = StudioLime, contentColor = StudioOnLime),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier.height(40.dp).testTag("save_cover_png_button")
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("PNG", style = MaterialTheme.typography.labelLarge)
                }
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live Preview Box matching the video!
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = PastelLavender,
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Live preview",
                            style = MaterialTheme.typography.labelLarge,
                            color = CardInkDark
                        )
                        Text(
                            text = "${cover.aspectRatio.label} · ${cover.durationSec}s",
                            style = MaterialTheme.typography.labelSmall,
                            color = CardInkDark.copy(alpha = 0.7f)
                        )
                    }
                    Spacer(Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .height(260.dp)
                            .aspectRatio(cover.aspectRatio.ratio.coerceIn(0.56f, 1.78f))
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF0A0C0E))
                            .border(
                                width = if (cover.useAccentBorder) 2.5.dp else 1.dp,
                                color = if (cover.useAccentBorder) StudioGold else StudioOutline,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .padding(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = cover.headline,
                                    color = Color(0xFFFDE047),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        lineHeight = 17.sp
                                    ),
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = cover.highlight,
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, lineHeight = 13.sp),
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                            }
                            if (selectedFrame != null) {
                                Image(
                                    bitmap = selectedFrame.asImageBitmap(),
                                    contentDescription = "Cover frame preview",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .padding(vertical = 6.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            }
                            Text(
                                text = cover.footer,
                                color = StudioLime,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    // Frame Picker Strip from Video
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        extractedFrames.forEachIndexed { idx, (timeMs, bmp) ->
                            val isSel = idx == cover.selectedFrameIndex
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Frame $idx",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(width = 62.dp, height = 74.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(
                                            width = if (isSel) 2.5.dp else 1.dp,
                                            color = if (isSel) CardInkDark else Color.Transparent,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            onUpdateCover { it.copy(selectedFrameIndex = idx, frameTimeMs = timeMs) }
                                        }
                                )
                                Text(
                                    text = SrtUtils.formatShortTime(timeMs),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = CardInkDark.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }

            // Edit Layers tabs matching video
            Text("Edit layers", style = MaterialTheme.typography.titleSmall, color = StudioInk)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CoverLayerTab.entries.forEach { layer ->
                    val selected = cover.activeLayer == layer
                    FilterChip(
                        selected = selected,
                        onClick = { onUpdateCover { it.copy(activeLayer = layer) } },
                        label = { Text(layer.label, fontSize = 12.sp) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StudioLime,
                            selectedLabelColor = StudioOnLime
                        )
                    )
                }
            }

            // Aspect Ratio selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AspectRatioOption.entries.forEach { ar ->
                    FilterChip(
                        selected = cover.aspectRatio == ar,
                        onClick = { onUpdateCover { it.copy(aspectRatio = ar) } },
                        label = { Text(ar.label) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PastelMint,
                            selectedLabelColor = CardInkDark
                        )
                    )
                }
            }

            // Duration CTA matching video ("ဗီဒီယိုအစမှာ ထည့်မယ်")
            Button(
                onClick = { showDurationDialog = true },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("cover_duration_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PastelLime, contentColor = CardInkDark)
            ) {
                Text(
                    text = "ဗီဒီယိုအစမှာ ထည့်မယ် (${cover.durationSec} s)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
                )
            }

            // Text layer editors
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = StudioSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, StudioOutline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Cover text", style = MaterialTheme.typography.titleSmall, color = StudioInk)
                    OutlinedTextField(
                        value = cover.headline,
                        onValueChange = { t -> onUpdateCover { it.copy(headline = t) } },
                        label = { Text("Headline (ခေါင်းစဉ်)") },
                        modifier = Modifier.fillMaxWidth().testTag("cover_headline_input")
                    )
                    OutlinedTextField(
                        value = cover.highlight,
                        onValueChange = { t -> onUpdateCover { it.copy(highlight = t) } },
                        label = { Text("Highlight (အထူးစာသား)") },
                        modifier = Modifier.fillMaxWidth().testTag("cover_highlight_input")
                    )
                    OutlinedTextField(
                        value = cover.footer,
                        onValueChange = { t -> onUpdateCover { it.copy(footer = t) } },
                        label = { Text("Footer / Channel") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showDurationDialog) {
        AlertDialog(
            onDismissRequest = { showDurationDialog = false },
            containerColor = StudioSurface,
            title = { Text("အစပိုင်း ဂရပ်ဖစ်ပြမည့်ကြာချိန်", color = StudioInk) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0.5f, 1.0f, 2.0f, 3.0f).forEach { sec ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onUpdateCover { it.copy(durationSec = sec) }
                                    showDurationDialog = false
                                },
                            color = if (cover.durationSec == sec) StudioLime else StudioBg,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "$sec s",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (cover.durationSec == sec) StudioOnLime else StudioInk,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDurationDialog = false }) {
                    Text("Close", color = StudioInkMuted)
                }
            }
        )
    }
}
