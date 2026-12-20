package com.example.ui.screens

import android.widget.VideoView
import androidx.core.net.toUri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.BrandingWatermark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.model.AspectRatioOption
import com.example.data.model.BlurBox
import com.example.data.model.EditorToolTab
import com.example.data.model.SubtitleSegment
import com.example.data.model.VideoMetadataInfo
import com.example.data.model.VisualFilter
import com.example.data.model.VisualSettings
import com.example.media.MediaEngine
import com.example.media.SrtUtils
import com.example.ui.theme.CardInkDark
import com.example.ui.theme.PastelLavender
import com.example.ui.theme.PastelLime
import com.example.ui.theme.PastelMint
import com.example.ui.theme.PastelPeach
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioInkMuted
import com.example.ui.theme.StudioLime
import com.example.ui.theme.StudioOnLime
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceHigh
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    projectTitle: String,
    videoMeta: VideoMetadataInfo,
    segments: List<SubtitleSegment>,
    blurBoxes: List<BlurBox>,
    activeBlurIndex: Int,
    visual: VisualSettings,
    activeEditorTab: EditorToolTab,
    onSelectEditorTab: (EditorToolTab) -> Unit,
    onUpdateVisual: ((VisualSettings) -> VisualSettings) -> Unit,
    onAddBlurBox: () -> Unit,
    onRemoveBlurBox: () -> Unit,
    onSelectBlurIndex: (Int) -> Unit,
    onUpdateActiveBlur: ((BlurBox) -> BlurBox) -> Unit,
    onUpdateSegmentText: (Int, String) -> Unit,
    onAddSegment: () -> Unit,
    onDeleteSegment: (Int) -> Unit,
    onExportSrt: () -> Unit,
    onSendToVoiceStudio: () -> Unit,
    voiceOverSavedPath: String?,
    onPreviewVoiceOver: () -> Unit,
    onRegenerateVoiceOver: () -> Unit,
    onStartExport: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var isPlaying by remember { mutableStateOf(false) }
    var currentPosMs by remember { mutableLongStateOf(0L) }
    var showScriptTab by remember { mutableStateOf(false) }
    var showExportSheet by remember { mutableStateOf(false) }
    var mediaPlayerRef by remember { mutableStateOf<android.media.MediaPlayer?>(null) }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }

    val durationMs = videoMeta.durationMs.coerceAtLeast(10_000L)
    val videoUri = remember(videoMeta.uriString) {
        videoMeta.uriString?.takeIf { it.startsWith("content://") }?.toUri()
    }

    // Sync playback timer for demo preview OR read real position from VideoView
    LaunchedEffect(isPlaying, durationMs, visual.speed, videoUri) {
        while (isPlaying) {
            delay(100)
            val vv = videoViewRef
            if (videoUri != null && vv != null && vv.isPlaying) {
                currentPosMs = vv.currentPosition.toLong().coerceIn(0L, durationMs)
            } else {
                currentPosMs = (currentPosMs + (100 * visual.speed).toLong()) % durationMs
            }
        }
    }

    val activeSubtitle = remember(currentPosMs, segments) {
        segments.firstOrNull { currentPosMs in it.startMs..it.endMs }
            ?: segments.firstOrNull()
    }

    // Build visual filter ColorMatrix
    val colorMatrix = remember(visual) {
        val m = ColorMatrix()
        when (visual.filter) {
            VisualFilter.CINEMA -> m.setToSaturation(1.18f)
            VisualFilter.VINTAGE -> m.setToSaturation(0.55f)
            VisualFilter.WARM -> m.setToSaturation(1.25f)
            VisualFilter.ORIGINAL -> m.setToSaturation(visual.saturation)
        }
        ColorFilter.colorMatrix(m)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        // Editor Top Bar matching reference video
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("editor_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = StudioInk)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Video Editor",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = StudioInk
                )
                Text(
                    text = projectTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioInkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onExportSrt, modifier = Modifier.testTag("editor_save_srt_button")) {
                Icon(Icons.Filled.SaveAlt, contentDescription = "Export SRT", tint = StudioInk)
            }
            Button(
                onClick = { showExportSheet = true },
                modifier = Modifier.height(40.dp).testTag("editor_export_button"),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = StudioLime, contentColor = StudioOnLime),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 0.dp)
            ) {
                Text("Export", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold))
            }
        }

        // Video Preview Canvas with Blur Boxes, Subtitle Overlay, Watermark, Color Filter
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.42f)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .aspectRatio(visual.aspectRatio.ratio.coerceIn(0.56f, 1.78f))
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.Black)
                    .border(1.dp, StudioOutline, RoundedCornerShape(18.dp))
            ) {
                val canvasW = constraints.maxWidth.toFloat()
                val canvasH = constraints.maxHeight.toFloat()

                // Real VideoView when a local content:// video is picked, otherwise cinematic drama preview
                if (videoUri != null) {
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                videoViewRef = this
                                setVideoURI(videoUri)
                                setOnPreparedListener { mp ->
                                    mediaPlayerRef = mp
                                    mp.isLooping = true
                                    val vol = if (visual.muteOriginalAudio) 0f else 1f
                                    mp.setVolume(vol, vol)
                                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                                        runCatching {
                                            mp.playbackParams = mp.playbackParams.setSpeed(visual.speed.coerceIn(0.5f, 2.0f))
                                        }
                                    }
                                    if (isPlaying) {
                                        start()
                                    } else {
                                        runCatching { seekTo(1) }
                                    }
                                }
                                setOnErrorListener { _, _, _ -> true }
                            }
                        },
                        update = { view ->
                            videoViewRef = view
                            mediaPlayerRef?.let { mp ->
                                val vol = if (visual.muteOriginalAudio) 0f else 1f
                                runCatching { mp.setVolume(vol, vol) }
                                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                                    runCatching {
                                        if (kotlin.math.abs(mp.playbackParams.speed - visual.speed) > 0.05f) {
                                            mp.playbackParams = mp.playbackParams.setSpeed(visual.speed.coerceIn(0.5f, 2.0f))
                                        }
                                    }
                                }
                            }
                            runCatching {
                                if (isPlaying && !view.isPlaying) view.start()
                                else if (!isPlaying && view.isPlaying) view.pause()
                            }
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = (if (visual.flipHorizontal) -1f else 1f) * visual.zoom
                                scaleY = visual.zoom
                            }
                    )
                } else {
                    Image(
                        painter = painterResource(
                            id = if ((currentPosMs / 5000L) % 2L == 0L) R.drawable.img_drama_sample_1
                            else R.drawable.img_drama_sample_2
                        ),
                        contentDescription = "Drama preview",
                        contentScale = ContentScale.Crop,
                        colorFilter = colorMatrix,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = (if (visual.flipHorizontal) -1f else 1f) * visual.zoom
                                scaleY = visual.zoom
                            }
                    )
                }

                // Filter tint overlay for real video visibility
                val filterTint = when (visual.filter) {
                    VisualFilter.CINEMA -> Color(0x280D4F6C)
                    VisualFilter.VINTAGE -> Color(0x38704214)
                    VisualFilter.WARM -> Color(0x2CFF9E44)
                    VisualFilter.ORIGINAL -> Color.Transparent
                }
                if (filterTint != Color.Transparent) {
                    Box(Modifier.fillMaxSize().background(filterTint))
                }

                // Exposure tint
                if (visual.exposure != 0f) {
                    Box(
                        Modifier.fillMaxSize().background(
                            if (visual.exposure > 0) Color.White.copy(alpha = (visual.exposure * 0.25f).coerceIn(0f, 0.35f))
                            else Color.Black.copy(alpha = (-visual.exposure * 0.35f).coerceIn(0f, 0.45f))
                        )
                    )
                }

                // Multi-Box Blur Overlay (for covering hardcoded Chinese subtitles!)
                blurBoxes.forEachIndexed { idx, box ->
                    val isSelected = idx == activeBlurIndex && activeEditorTab == EditorToolTab.BLUR
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (box.xFraction * canvasW).roundToInt(),
                                    (box.yFraction * canvasH).roundToInt()
                                )
                            }
                            .size(
                                width = (box.widthFraction * maxWidth.value).dp,
                                height = (box.heightFraction * maxHeight.value).dp
                            )
                            .clip(RoundedCornerShape((box.cornerRadius * 20).dp))
                            .background(Color.Black.copy(alpha = (box.opacity * 0.72f * box.strength).coerceIn(0.15f, 0.92f)))
                            .border(
                                width = if (isSelected) 1.5.dp else 0.5.dp,
                                color = if (isSelected) StudioLime else Color.White.copy(alpha = 0.25f),
                                shape = RoundedCornerShape((box.cornerRadius * 20).dp)
                            )
                            .clickable {
                                onSelectBlurIndex(idx)
                                onSelectEditorTab(EditorToolTab.BLUR)
                            },
                        contentAlignment = Alignment.TopStart
                    ) {
                        if (isSelected) {
                            Text(
                                text = "Blur ${idx + 1}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = StudioLime.copy(alpha = 0.9f),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                // Burned-in Burmese Subtitle Overlay (proper lineHeight & padding so Burmese glyphs never clip!)
                if (activeSubtitle != null) {
                    val displayText = activeSubtitle.translatedText.ifBlank { activeSubtitle.sourceText }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 10.dp, vertical = 14.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = visual.subtitleBgOpacity.coerceIn(0.2f, 0.95f)))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = displayText,
                            color = StudioGold,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = visual.subtitleFontSizeSp.coerceIn(11f, 22f).sp,
                                lineHeight = (visual.subtitleFontSizeSp.coerceIn(11f, 22f) * 1.45f).sp,
                                fontWeight = FontWeight.Bold
                            ),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Optional custom overlay text
                if (visual.customOverlayText.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 12.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.55f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = visual.customOverlayText,
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                // Brand Watermark
                if (visual.showWatermark && visual.watermarkText.isNotBlank()) {
                    Text(
                        text = visual.watermarkText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = StudioLime.copy(alpha = 0.85f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.Black.copy(alpha = 0.45f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // Transport Controls Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { isPlaying = !isPlaying },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(StudioLime)
                    .testTag("editor_play_pause_button")
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = StudioOnLime
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = SrtUtils.formatShortTime(currentPosMs),
                style = MaterialTheme.typography.labelSmall,
                color = StudioLime
            )
            Slider(
                value = (currentPosMs.toFloat() / durationMs).coerceIn(0f, 1f),
                onValueChange = { frac ->
                    val target = (frac * durationMs).toLong()
                    currentPosMs = target
                    runCatching { videoViewRef?.seekTo(target.toInt()) }
                },
                modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
                colors = SliderDefaults.colors(
                    thumbColor = StudioLime,
                    activeTrackColor = StudioLime,
                    inactiveTrackColor = StudioSurfaceHigh
                )
            )
            Text(
                text = SrtUtils.formatShortTime(durationMs),
                style = MaterialTheme.typography.labelSmall,
                color = StudioInkMuted
            )
        }

        // Timeline / Script Tab Switch
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showScriptTab = false }
                    .testTag("editor_timeline_tab"),
                color = if (!showScriptTab) PastelMint else StudioSurface,
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Timeline",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (!showScriptTab) CardInkDark else StudioInkMuted
                    )
                }
            }
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showScriptTab = true }
                    .testTag("editor_script_tab"),
                color = if (showScriptTab) PastelLavender else StudioSurface,
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Script (${segments.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (showScriptTab) CardInkDark else StudioInkMuted
                    )
                }
            }
        }

        // Dynamic Editor Panel (Timeline Tool Controls OR Full Subtitle Script Editor)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.40f)
                .padding(horizontal = 14.dp, vertical = 4.dp)
        ) {
            if (showScriptTab) {
                ScriptEditorList(
                    segments = segments,
                    onUpdateText = onUpdateSegmentText,
                    onAdd = onAddSegment,
                    onDelete = onDeleteSegment,
                    onSeekTo = { currentPosMs = it }
                )
            } else {
                EditorToolPanel(
                    activeTab = activeEditorTab,
                    blurBoxes = blurBoxes,
                    activeBlurIndex = activeBlurIndex,
                    visual = visual,
                    onAddBlurBox = onAddBlurBox,
                    onRemoveBlurBox = onRemoveBlurBox,
                    onSelectBlurIndex = onSelectBlurIndex,
                    onUpdateActiveBlur = onUpdateActiveBlur,
                    onUpdateVisual = onUpdateVisual,
                    onSendToVoiceStudio = onSendToVoiceStudio,
                    voiceOverSavedPath = voiceOverSavedPath,
                    onPreviewVoiceOver = onPreviewVoiceOver,
                    onRegenerateVoiceOver = onRegenerateVoiceOver
                )
            }
        }

        // Bottom Horizontal Icon Toolbar (exact match to reference video!)
        EditorBottomToolRow(
            activeTab = activeEditorTab,
            onSelectTab = onSelectEditorTab
        )
    }

    if (showExportSheet) {
        ModalBottomSheet(
            onDismissRequest = { showExportSheet = false },
            containerColor = StudioSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Export Video Package", style = MaterialTheme.typography.headlineSmall, color = StudioInk)
                Text(
                    text = "Saves MP4 + Myanmar SRT subtitle file + Cover thumbnail PNG directly to your phone (${MediaEngine.getAvailableStorageGb()} free).",
                    style = MaterialTheme.typography.bodySmall,
                    color = StudioInkMuted
                )
                Button(
                    onClick = {
                        showExportSheet = false
                        onStartExport()
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("confirm_render_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StudioLime, contentColor = StudioOnLime)
                ) {
                    Text("Render လုပ်မယ်", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold))
                }
                OutlinedButton(
                    onClick = {
                        showExportSheet = false
                        onStartExport()
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, StudioOutline)
                ) {
                    Text("Background မှာ render ဆက်လုပ်မယ်", color = StudioInk)
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun ScriptEditorList(
    segments: List<SubtitleSegment>,
    onUpdateText: (Int, String) -> Unit,
    onAdd: () -> Unit,
    onDelete: (Int) -> Unit,
    onSeekTo: (Long) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(segments, key = { it.id }) { seg ->
                Surface(
                    color = StudioSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, StudioOutline)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${SrtUtils.formatShortTime(seg.startMs)} → ${SrtUtils.formatShortTime(seg.endMs)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = StudioLime,
                                modifier = Modifier.clickable { onSeekTo(seg.startMs) }
                            )
                            IconButton(onClick = { onDelete(seg.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete line", tint = StudioInkMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                        if (seg.sourceText.isNotBlank()) {
                            Text(
                                text = seg.sourceText,
                                style = MaterialTheme.typography.bodySmall,
                                color = StudioInkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        OutlinedTextField(
                            value = seg.translatedText,
                            onValueChange = { onUpdateText(seg.id, it) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = false,
                            maxLines = 2,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = StudioInk)
                        )
                    }
                }
            }
        }
        TextButton(onClick = onAdd, modifier = Modifier.align(Alignment.End).testTag("add_subtitle_line_button")) {
            Icon(Icons.Filled.Add, contentDescription = null, tint = StudioLime, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Add subtitle line", color = StudioLime)
        }
    }
}

@Composable
private fun EditorToolPanel(
    activeTab: EditorToolTab,
    blurBoxes: List<BlurBox>,
    activeBlurIndex: Int,
    visual: VisualSettings,
    onAddBlurBox: () -> Unit,
    onRemoveBlurBox: () -> Unit,
    onSelectBlurIndex: (Int) -> Unit,
    onUpdateActiveBlur: ((BlurBox) -> BlurBox) -> Unit,
    onUpdateVisual: ((VisualSettings) -> VisualSettings) -> Unit,
    onSendToVoiceStudio: () -> Unit,
    voiceOverSavedPath: String?,
    onPreviewVoiceOver: () -> Unit,
    onRegenerateVoiceOver: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = StudioSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, StudioOutline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when (activeTab) {
                EditorToolTab.BLUR -> {
                    val box = blurBoxes.getOrNull(activeBlurIndex) ?: BlurBox(1)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Box ${activeBlurIndex + 1} / ${blurBoxes.size}",
                            style = MaterialTheme.typography.titleSmall,
                            color = StudioLime
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = false,
                                onClick = onAddBlurBox,
                                label = { Text("+ Add box", fontSize = 11.sp) }
                            )
                            if (blurBoxes.size > 1) {
                                FilterChip(
                                    selected = false,
                                    onClick = onRemoveBlurBox,
                                    label = { Text("Remove", fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                    LabeledSlider("Strength", box.strength) { v -> onUpdateActiveBlur { it.copy(strength = v) } }
                    LabeledSlider("Opacity", box.opacity) { v -> onUpdateActiveBlur { it.copy(opacity = v) } }
                    LabeledSlider("Corner", box.cornerRadius) { v -> onUpdateActiveBlur { it.copy(cornerRadius = v) } }
                    LabeledSlider("Y Position", box.yFraction, 0.05f..0.88f) { v -> onUpdateActiveBlur { it.copy(yFraction = v) } }
                }

                EditorToolTab.VISUAL, EditorToolTab.EFFECTS -> {
                    Text("Color & effects", style = MaterialTheme.typography.titleSmall, color = StudioInk)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        VisualFilter.entries.forEach { f ->
                            FilterChip(
                                selected = visual.filter == f,
                                onClick = { onUpdateVisual { it.copy(filter = f) } },
                                label = { Text(f.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = StudioLime,
                                    selectedLabelColor = StudioOnLime
                                )
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Flip, contentDescription = null, tint = StudioLime, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Flip Horizontal", color = StudioInk, style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(
                            checked = visual.flipHorizontal,
                            onCheckedChange = { f -> onUpdateVisual { it.copy(flipHorizontal = f) } }
                        )
                    }
                    LabeledSlider("Zoom", visual.zoom, 1.0f..1.6f) { v -> onUpdateVisual { it.copy(zoom = v) } }
                    LabeledSlider("Exposure", visual.exposure, -1f..1f) { v -> onUpdateVisual { it.copy(exposure = v) } }
                }

                EditorToolTab.TEXT -> {
                    Text("Overlay & Subtitle Size", style = MaterialTheme.typography.titleSmall, color = StudioInk)
                    OutlinedTextField(
                        value = visual.customOverlayText,
                        onValueChange = { t -> onUpdateVisual { it.copy(customOverlayText = t) } },
                        label = { Text("Top banner / Episode title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LabeledSlider("Subtitle size", visual.subtitleFontSizeSp, 12f..26f) { v ->
                        onUpdateVisual { it.copy(subtitleFontSizeSp = v) }
                    }
                    LabeledSlider("Caption background", visual.subtitleBgOpacity, 0f..1f) { v ->
                        onUpdateVisual { it.copy(subtitleBgOpacity = v) }
                    }
                }

                EditorToolTab.BRAND -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Show Brand Watermark", style = MaterialTheme.typography.titleSmall, color = StudioInk)
                        Switch(
                            checked = visual.showWatermark,
                            onCheckedChange = { b -> onUpdateVisual { it.copy(showWatermark = b) } }
                        )
                    }
                    OutlinedTextField(
                        value = visual.watermarkText,
                        onValueChange = { t -> onUpdateVisual { it.copy(watermarkText = t) } },
                        label = { Text("Channel handle") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                EditorToolTab.AUDIO -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (visual.muteOriginalAudio) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                tint = StudioLime
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Mute original audio", color = StudioInk)
                        }
                        Switch(
                            checked = visual.muteOriginalAudio,
                            onCheckedChange = { m -> onUpdateVisual { it.copy(muteOriginalAudio = m) } }
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Burmese AI Voiceover", color = StudioInk, style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = visual.enableBurmeseVoiceOver,
                            onCheckedChange = { v -> onUpdateVisual { it.copy(enableBurmeseVoiceOver = v) } }
                        )
                    }
                    if (!voiceOverSavedPath.isNullOrBlank()) {
                        Text("Attached: $voiceOverSavedPath", style = MaterialTheme.typography.labelSmall, color = StudioLime)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onPreviewVoiceOver,
                            colors = ButtonDefaults.buttonColors(containerColor = StudioLime, contentColor = StudioOnLime),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Play Voice")
                        }
                        OutlinedButton(
                            onClick = onRegenerateVoiceOver,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, StudioOutline),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Re-generate", color = StudioInk)
                        }
                    }
                    Button(
                        onClick = onSendToVoiceStudio,
                        colors = ButtonDefaults.buttonColors(containerColor = PastelLavender, contentColor = CardInkDark),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Open Voice Studio (Burmese Dub)")
                    }
                }

                EditorToolTab.SPEED -> {
                    Text("Playback Speed: ${"%.2f".format(visual.speed)}x", style = MaterialTheme.typography.titleSmall, color = StudioLime)
                    LabeledSlider("Speed", visual.speed, 0.5f..2.0f) { v -> onUpdateVisual { it.copy(speed = v) } }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0.75f, 1.0f, 1.25f, 1.5f).forEach { sp ->
                            FilterChip(
                                selected = kotlin.math.abs(visual.speed - sp) < 0.05f,
                                onClick = { onUpdateVisual { it.copy(speed = sp) } },
                                label = { Text("${sp}x") }
                            )
                        }
                    }
                }

                EditorToolTab.CANVAS -> {
                    Text("Aspect Ratio Canvas", style = MaterialTheme.typography.titleSmall, color = StudioInk)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AspectRatioOption.entries.forEach { ar ->
                            FilterChip(
                                selected = visual.aspectRatio == ar,
                                onClick = { onUpdateVisual { it.copy(aspectRatio = ar) } },
                                label = { Text(ar.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = StudioLime,
                                    selectedLabelColor = StudioOnLime
                                )
                            )
                        }
                    }
                }

                EditorToolTab.TEMPLATES -> {
                    Text("Quick Recap Presets", style = MaterialTheme.typography.titleSmall, color = StudioInk)
                    val templates = listOf(
                        "Recap Gold" to VisualFilter.CINEMA,
                        "TikTok Crisp" to VisualFilter.ORIGINAL,
                        "Retro Drama" to VisualFilter.VINTAGE,
                        "Warm Story" to VisualFilter.WARM
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        templates.forEach { (name, f) ->
                            FilterChip(
                                selected = visual.selectedTemplate == name,
                                onClick = { onUpdateVisual { it.copy(selectedTemplate = name, filter = f) } },
                                label = { Text(name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PastelPeach,
                                    selectedLabelColor = CardInkDark
                                )
                            )
                        }
                    }
                }

                EditorToolTab.COVER -> {
                    Text("Tap Cover below to customize thumbnail.", color = StudioInkMuted)
                }
            }
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float> = 0f..1f,
    onValueChange: (Float) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().height(36.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = StudioInkMuted,
            modifier = Modifier.width(82.dp)
        )
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(
                thumbColor = StudioLime,
                activeTrackColor = StudioLime,
                inactiveTrackColor = StudioSurfaceHigh
            )
        )
        val pct = if (range.endInclusive <= 2.1f && range.start >= 0f) "${(value * 100).roundToInt()}%" else "%.1f".format(value)
        Text(
            text = pct,
            style = MaterialTheme.typography.labelSmall,
            color = StudioInk,
            modifier = Modifier.width(42.dp),
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun EditorBottomToolRow(
    activeTab: EditorToolTab,
    onSelectTab: (EditorToolTab) -> Unit
) {
    val items: List<Pair<EditorToolTab, ImageVector>> = listOf(
        EditorToolTab.BLUR to Icons.Filled.BlurOn,
        EditorToolTab.TEXT to Icons.Filled.TextFields,
        EditorToolTab.BRAND to Icons.Filled.BrandingWatermark,
        EditorToolTab.VISUAL to Icons.Filled.Palette,
        EditorToolTab.COVER to Icons.Filled.Image,
        EditorToolTab.AUDIO to Icons.Filled.MusicNote,
        EditorToolTab.SPEED to Icons.Filled.Speed,
        EditorToolTab.EFFECTS to Icons.Filled.AutoAwesome,
        EditorToolTab.CANVAS to Icons.Filled.AspectRatio,
        EditorToolTab.TEMPLATES to Icons.Filled.Style
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioSurface)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items.forEach { (tab, icon) ->
            val selected = tab == activeTab
            val chipColor = when (tab) {
                EditorToolTab.COVER -> PastelLavender
                EditorToolTab.BLUR -> PastelMint
                EditorToolTab.VISUAL -> PastelLime
                else -> StudioLime
            }
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (selected) chipColor else StudioSurfaceHigh)
                    .clickable { onSelectTab(tab) }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("editor_tool_${tab.name.lowercase()}"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = tab.label,
                    tint = if (selected) CardInkDark else StudioInk,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (selected) CardInkDark else StudioInkMuted
                )
            }
        }
    }
}
