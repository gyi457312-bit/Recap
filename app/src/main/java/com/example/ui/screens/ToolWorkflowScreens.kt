package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AiSettings
import com.example.data.model.SubtitleSegment
import com.example.media.BurmeseVoiceOption
import com.example.media.MediaEngine
import com.example.media.SrtUtils
import com.example.media.TtsVoiceEngine
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.CardInkDark
import com.example.ui.theme.PastelAqua
import com.example.ui.theme.PastelCoral
import com.example.ui.theme.PastelLavender
import com.example.ui.theme.PastelLime
import com.example.ui.theme.PastelPeach
import com.example.ui.theme.PastelPeriwinkle
import com.example.ui.theme.PastelSeafoam
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioInkMuted
import com.example.ui.theme.StudioLime
import com.example.ui.theme.StudioOnLime
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceHigh
import com.example.viewmodel.SplitToolState

@Composable
fun VoiceStudioScreen(
    script: String,
    pitch: Float,
    rate: Float,
    style: String,
    exportMessage: String?,
    ttsEngine: TtsVoiceEngine,
    onScriptChange: (String) -> Unit,
    onPitchChange: (Float) -> Unit,
    onRateChange: (Float) -> Unit,
    onStyleChange: (String) -> Unit,
    onExportWav: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { ttsEngine.stop(); onBack() }
    val context = LocalContext.current
    val isSpeaking by ttsEngine.isSpeaking.collectAsState()
    val isSynthesizing by ttsEngine.isSynthesizing.collectAsState()
    val selectedVoice by ttsEngine.selectedVoice.collectAsState()
    val statusMsg by ttsEngine.statusMessage.collectAsState()
    val hasBurmese by ttsEngine.hasBurmeseVoice.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        StudioTopBar(
            title = "Voice Studio",
            subtitle = "Free Burmese AI Voice & MP3 Export",
            onBack = { ttsEngine.stop(); onBack() }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(color = PastelLavender, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Mic, contentDescription = null, tint = CardInkDark, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Free Burmese AI Voice (No Voice Pack Needed)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = CardInkDark)
                            Text(statusMsg, style = MaterialTheme.typography.bodySmall, color = CardInkDark.copy(alpha = 0.78f))
                        }
                    }
                    if (!hasBurmese) {
                        OutlinedButton(
                            onClick = {
                                runCatching { context.startActivity(android.content.Intent("com.android.settings.TTS_SETTINGS")) }
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CardInkDark.copy(alpha = 0.25f)),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Optional: Android Offline TTS Settings", color = CardInkDark.copy(alpha = 0.78f), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            Text("Burmese AI Voice", style = MaterialTheme.typography.titleSmall, color = StudioInk)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BurmeseVoiceOption.entries.forEach { option ->
                    FilterChip(
                        selected = selectedVoice == option,
                        onClick = { ttsEngine.selectVoice(option) },
                        label = { Text(option.shortLabel) },
                        modifier = Modifier.testTag("voice_option_${option.name.lowercase()}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StudioLime,
                            selectedLabelColor = StudioOnLime
                        )
                    )
                }
            }

            Text("Voice Preset", style = MaterialTheme.typography.titleSmall, color = StudioInk)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Storyteller", "Narrator", "Energetic", "Calm").forEach { preset ->
                    FilterChip(
                        selected = style == preset,
                        onClick = { onStyleChange(preset) },
                        label = { Text(preset) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StudioLime,
                            selectedLabelColor = StudioOnLime
                        )
                    )
                }
            }

            OutlinedTextField(
                value = script,
                onValueChange = onScriptChange,
                label = { Text("မြန်မာ / English Narration Script") },
                minLines = 5,
                maxLines = 9,
                modifier = Modifier.fillMaxWidth().testTag("voice_script_input")
            )

            Surface(
                color = StudioSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, StudioOutline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Pitch: ${"%.2f".format(pitch)}", style = MaterialTheme.typography.labelSmall, color = StudioLime)
                    Slider(
                        value = pitch,
                        onValueChange = onPitchChange,
                        valueRange = 0.6f..1.6f,
                        colors = SliderDefaults.colors(thumbColor = StudioLime, activeTrackColor = StudioLime)
                    )
                    Text("Speed: ${"%.2f".format(rate)}x", style = MaterialTheme.typography.labelSmall, color = StudioLime)
                    Slider(
                        value = rate,
                        onValueChange = onRateChange,
                        valueRange = 0.5f..1.8f,
                        colors = SliderDefaults.colors(thumbColor = StudioLime, activeTrackColor = StudioLime)
                    )
                }
            }

            if (!exportMessage.isNullOrBlank()) {
                Text(exportMessage, style = MaterialTheme.typography.bodySmall, color = StudioSuccess)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        if (isSpeaking || isSynthesizing) ttsEngine.stop() else ttsEngine.speak(script, pitch, rate, selectedVoice)
                    },
                    modifier = Modifier.weight(1f).height(50.dp).testTag("voice_preview_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StudioLime, contentColor = StudioOnLime)
                ) {
                    if (isSynthesizing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = StudioOnLime
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Loading...")
                    } else {
                        Icon(if (isSpeaking) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (isSpeaking) "Stop" else "Preview Voice")
                    }
                }
                OutlinedButton(
                    onClick = onExportWav,
                    enabled = !isSynthesizing,
                    modifier = Modifier.weight(1f).height(50.dp).testTag("voice_export_wav_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, StudioOutline)
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null, tint = StudioInk)
                    Spacer(Modifier.width(6.dp))
                    Text("Save MP3", color = StudioInk)
                }
            }
        }
    }
}

@Composable
fun SrtTranslatorScreen(
    segments: List<SubtitleSegment>,
    aiSettings: AiSettings,
    onImportSrt: (Uri) -> Unit,
    onTranslateAll: () -> Unit,
    onUpdateTranslation: (Int, String) -> Unit,
    onAddSegment: () -> Unit,
    onExportSrt: () -> Unit,
    onOpenEditor: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val srtPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onImportSrt(uri)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        StudioTopBar(
            title = "SRT File Translator",
            subtitle = "${segments.size} cues · ${aiSettings.mode.label}",
            onBack = onBack
        )

        Column(
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { srtPicker.launch(arrayOf("*/*")) },
                    modifier = Modifier.weight(1f).testTag("import_srt_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PastelCoral, contentColor = CardInkDark)
                ) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Import .SRT")
                }
                Button(
                    onClick = onTranslateAll,
                    modifier = Modifier.weight(1f).testTag("translate_srt_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StudioLime, contentColor = StudioOnLime)
                ) {
                    Icon(Icons.Filled.Translate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Translate All")
                }
            }

            FirebaseNoticeBanner(
                text = "Active Engine: ${aiSettings.mode.label} — Free Cloud Servers (MyMemory · Lingva · Pollinations) ကို API Key မလိုဘဲ တိုက်ရိုက်သုံးနိုင်ပါသည်။"
            )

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
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                "${SrtUtils.formatTimestamp(seg.startMs)} --> ${SrtUtils.formatTimestamp(seg.endMs)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = StudioLime
                            )
                            Text(seg.sourceText, style = MaterialTheme.typography.bodySmall, color = StudioInkMuted)
                            Spacer(Modifier.height(4.dp))
                            OutlinedTextField(
                                value = seg.translatedText,
                                onValueChange = { onUpdateTranslation(seg.id, it) },
                                placeholder = { Text("မြန်မာဘာသာပြန်") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                OutlinedButton(onClick = onAddSegment, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = StudioLime, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Cue", color = StudioInk)
                }
                OutlinedButton(onClick = onExportSrt, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) {
                    Icon(Icons.Filled.Download, contentDescription = null, tint = StudioInk, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Save .srt", color = StudioInk)
                }
                Button(
                    onClick = {
                        val content = SrtUtils.generateSrt(segments, true)
                        MediaEngine.shareSrtFile(context, content, "MyaRecap_Subtitles.srt")
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PastelLime, contentColor = CardInkDark)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Share")
                }
            }
            OutlinedButton(
                onClick = onOpenEditor,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Open in Video Editor", color = StudioLime)
            }
        }
    }
}

@Composable
fun LongRecapScreen(
    notes: String,
    tone: String,
    minutes: Int,
    outputScript: String,
    loading: Boolean,
    aiSettings: AiSettings,
    onNotesChange: (String) -> Unit,
    onToneChange: (String) -> Unit,
    onMinutesChange: (Int) -> Unit,
    onGenerate: () -> Unit,
    onSendToVoice: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        StudioTopBar(title = "Long Recap", subtitle = "မြန်မာ ဇာတ်လမ်းအကျဉ်း Script Maker", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(color = PastelPeach, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Auto Recap Script Generator", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CardInkDark)
                    Text("Engine: ${aiSettings.mode.label}", style = MaterialTheme.typography.bodySmall, color = CardInkDark.copy(alpha = 0.72f))
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = onNotesChange,
                label = { Text("ဇာတ်လမ်းအကျဉ်း / Story Notes") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth().testTag("recap_notes_input")
            )

            Text("Tone", style = MaterialTheme.typography.titleSmall, color = StudioInk)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Dramatic Suspense", "Romantic", "Funny Recap", "Action").forEach { t ->
                    FilterChip(
                        selected = tone == t,
                        onClick = { onToneChange(t) },
                        label = { Text(t) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = StudioLime, selectedLabelColor = StudioOnLime)
                    )
                }
            }

            Text("Length: ~$minutes မိနစ်", style = MaterialTheme.typography.titleSmall, color = StudioInk)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 3, 5, 10).forEach { m ->
                    FilterChip(
                        selected = minutes == m,
                        onClick = { onMinutesChange(m) },
                        label = { Text("${m}m") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PastelPeach, selectedLabelColor = CardInkDark)
                    )
                }
            }

            Button(
                onClick = onGenerate,
                enabled = !loading,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("generate_recap_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StudioLime, contentColor = StudioOnLime)
            ) {
                if (loading) CircularProgressIndicator(modifier = Modifier.size(20.dp), color = StudioOnLime, strokeWidth = 2.dp)
                else {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Generate Burmese Recap Script")
                }
            }

            FirebaseNoticeBanner(
                text = "Active Engine: ${aiSettings.mode.label} — Pollinations Free AI Server ဖြင့် မြန်မာ Recap Script ထုတ်ပေးမည် (Offline ဖြစ်လျှင် Template ပြောင်းပေးမည်)။"
            )

            if (outputScript.isNotBlank()) {
                Surface(
                    color = StudioSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, StudioOutline)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Generated Script", style = MaterialTheme.typography.titleSmall, color = StudioLime)
                        Text(outputScript, style = MaterialTheme.typography.bodyMedium, color = StudioInk)
                        Button(
                            onClick = { onSendToVoice(outputScript) },
                            colors = ButtonDefaults.buttonColors(containerColor = PastelLavender, contentColor = CardInkDark),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Send to Voice Studio")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SplitVideoScreen(
    splitState: SplitToolState,
    onSelectDuration: (Int) -> Unit,
    onPickVideoAndSplit: (Uri) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onPickVideoAndSplit(uri)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        StudioTopBar(title = "Split Video", subtitle = "Real Lossless MP4 Splitter (On-Device)", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(color = PastelSeafoam, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.ContentCut, contentDescription = null, tint = CardInkDark, modifier = Modifier.size(34.dp))
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("Lossless Clip Splitting", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = CardInkDark)
                        Text("Uses Android MediaExtractor + MediaMuxer locally. Zero re-encoding, fast & saves to Movies/MyaRecap.", style = MaterialTheme.typography.bodySmall, color = CardInkDark.copy(alpha = 0.78f))
                    }
                }
            }

            Text("Clip Length (per part)", style = MaterialTheme.typography.titleSmall, color = StudioInk)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(15, 30, 60, 90, 180).forEach { sec ->
                    FilterChip(
                        selected = splitState.segmentDurationSec == sec,
                        onClick = { onSelectDuration(sec) },
                        label = { Text(if (sec >= 60) "${sec / 60} min" else "${sec}s") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = StudioLime, selectedLabelColor = StudioOnLime)
                    )
                }
            }

            Button(
                onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) },
                enabled = !splitState.isSplitting,
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("pick_split_video_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StudioLime, contentColor = StudioOnLime)
            ) {
                Icon(Icons.Filled.ContentCut, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (splitState.isSplitting) "Splitting..." else "Choose Video & Split Now")
            }

            if (splitState.isSplitting || splitState.progress > 0f) {
                Surface(color = StudioSurface, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, StudioOutline)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(splitState.status, style = MaterialTheme.typography.bodyMedium, color = StudioLime)
                        LinearProgressIndicator(
                            progress = { splitState.progress },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                            color = StudioLime,
                            trackColor = StudioSurfaceHigh
                        )
                    }
                }
            }

            if (splitState.savedClips.isNotEmpty()) {
                Surface(color = StudioSurface, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, StudioSuccess.copy(alpha = 0.5f))) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Saved to Movies/MyaRecap:", style = MaterialTheme.typography.titleSmall, color = StudioSuccess)
                        splitState.savedClips.forEach { clip ->
                            Text("• $clip", style = MaterialTheme.typography.labelSmall, color = StudioInk)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CaptionStudioScreen(
    title: String,
    caption: String,
    hashtags: String,
    loading: Boolean,
    onTitleChange: (String) -> Unit,
    onGenerate: () -> Unit,
    onCopied: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        StudioTopBar(title = "Caption & Hashtags", subtitle = "TikTok / Reels / Facebook post copy", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(color = PastelPeriwinkle, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Viral Burmese hook, description & hashtags in one tap.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = CardInkDark,
                    modifier = Modifier.padding(16.dp)
                )
            }

            OutlinedTextField(
                value = title,
                onValueChange = onTitleChange,
                label = { Text("Video / Drama Title") },
                modifier = Modifier.fillMaxWidth().testTag("caption_title_input")
            )

            Button(
                onClick = onGenerate,
                enabled = !loading,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("generate_caption_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StudioLime, contentColor = StudioOnLime)
            ) {
                Text(if (loading) "Generating..." else "Generate Caption & Tags")
            }

            FirebaseNoticeBanner(
                text = "Pollinations Free AI Server ဖြင့် Caption & Hashtags ထုတ်ပေးမည် (Offline ဖြစ်လျှင် Local Template အလိုအလျောက် ပြောင်းပေးမည်)။"
            )

            if (caption.isNotBlank()) {
                Surface(color = StudioSurface, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, StudioOutline)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(caption, style = MaterialTheme.typography.bodyMedium, color = StudioInk)
                        Text(hashtags, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = StudioLime)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("Caption", "$caption\n\n$hashtags"))
                                    onCopied()
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = StudioLime, contentColor = StudioOnLime)
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Copy")
                            }
                            OutlinedButton(
                                onClick = { MediaEngine.shareText(context, "$caption\n\n$hashtags") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, tint = StudioInk, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Share", color = StudioInk)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AudioExtractorScreen(
    status: String?,
    onPickVideo: (Uri) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onPickVideo(uri)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        StudioTopBar(title = "Audio Extractor", subtitle = "Extract M4A track locally", onBack = onBack)

        Column(
            modifier = Modifier.weight(1f).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(color = PastelAqua, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.MusicNote, contentDescription = null, tint = CardInkDark, modifier = Modifier.size(34.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Lossless Audio Export", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = CardInkDark)
                        Text("Saves clean M4A audio directly into Music/MyaRecap on your phone.", style = MaterialTheme.typography.bodySmall, color = CardInkDark.copy(alpha = 0.78f))
                    }
                }
            }
            Button(
                onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) },
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("extract_audio_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StudioLime, contentColor = StudioOnLime)
            ) {
                Text("Select Video & Extract Audio")
            }
            if (!status.isNullOrBlank()) {
                Surface(color = StudioSurface, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, StudioOutline)) {
                    Text(status, style = MaterialTheme.typography.bodyMedium, color = StudioSuccess, modifier = Modifier.padding(16.dp))
                }
            }
        }
    }
}
