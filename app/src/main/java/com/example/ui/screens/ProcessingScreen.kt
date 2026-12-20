package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AiSettings
import com.example.data.model.VideoMetadataInfo
import com.example.media.BurmeseVoiceOption
import com.example.media.SrtUtils
import com.example.media.TtsVoiceEngine
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.components.StepIndicatorBar
import com.example.ui.components.StudioTopBar
import com.example.ui.components.WaveformVisualizer
import com.example.ui.theme.CardInkDark
import com.example.ui.theme.PastelLavender
import com.example.ui.theme.PastelLime
import com.example.ui.theme.PastelMint
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioInkMuted
import com.example.ui.theme.StudioLime
import com.example.ui.theme.StudioOnLime
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceHigh
import com.example.viewmodel.ProcessingState

@Composable
fun TranscriptScreen(
    videoMeta: VideoMetadataInfo,
    waveformPeaks: List<Float>,
    processing: ProcessingState,
    onContinueInBackground: () -> Unit,
    onStop: () -> Unit,
    onSkipToEditor: () -> Unit
) {
    BackHandler { onStop(); onContinueInBackground() }
    var showDetails by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        StudioTopBar(
            title = "Subtitle",
            subtitle = "On-device audio transcript",
            onBack = { onStop(); onContinueInBackground() }
        )
        StepIndicatorBar(activeStep = 1)

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Creating transcript",
                style = MaterialTheme.typography.headlineLarge,
                color = StudioInk
            )

            // Video info card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = StudioSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, StudioOutline)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_drama_sample_1),
                        contentDescription = "Video thumbnail",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(62.dp).clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = videoMeta.displayName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = StudioInk,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(4.dp))
                        val aspectLabel = if (videoMeta.height >= videoMeta.width) "9:16" else "16:9"
                        Text(
                            text = "$aspectLabel · ${videoMeta.height}p · ${SrtUtils.formatShortTime(videoMeta.durationMs)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudioInkMuted
                        )
                    }
                }
            }

            // Mint Waveform Transcript Card matching reference video
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = PastelMint,
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Transcript",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = CardInkDark
                        )
                        Text(
                            text = "${processing.percent}%",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = CardInkDark
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    WaveformVisualizer(
                        peaks = waveformPeaks,
                        progressFraction = processing.percent / 100f,
                        activeColor = CardInkDark,
                        inactiveColor = CardInkDark.copy(alpha = 0.25f)
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "00:%02d elapsed".format(processing.elapsedSeconds),
                            style = MaterialTheme.typography.labelSmall,
                            color = CardInkDark.copy(alpha = 0.72f)
                        )
                        Text(
                            text = if (processing.isRunning) "Estimating..." else "Done",
                            style = MaterialTheme.typography.labelSmall,
                            color = CardInkDark.copy(alpha = 0.72f)
                        )
                    }
                }
            }

            // Expandable Processing details
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { showDetails = !showDetails },
                color = StudioSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, StudioOutline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Processing details",
                            style = MaterialTheme.typography.titleSmall,
                            color = StudioInk
                        )
                        Icon(
                            imageVector = if (showDetails) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = "Toggle details",
                            tint = StudioInkMuted
                        )
                    }
                    AnimatedVisibility(visible = showDetails) {
                        Text(
                            text = "${processing.statusDetail}\nLocal pipeline: MediaExtractor waveform + SRT timeline cue builder.",
                            style = MaterialTheme.typography.bodySmall,
                            color = StudioInkMuted,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = onContinueInBackground,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("bg_continue_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StudioLime, contentColor = StudioOnLime)
            ) {
                Text("Background မှာ ဆက်လုပ်မယ်", style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
                onClick = { onStop(); onSkipToEditor() },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("stop_processing_button"),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, StudioOutline)
            ) {
                Text("Stop processing & Edit", style = MaterialTheme.typography.labelLarge, color = StudioInk)
            }
        }
    }
}

@Composable
fun AutoTranslateScreen(
    aiSettings: AiSettings,
    waveformPeaks: List<Float>,
    processing: ProcessingState,
    onRetryFreeCloud: () -> Unit,
    onOpenAiEngine: () -> Unit,
    onStop: () -> Unit
) {
    BackHandler { onStop() }
    val pulse by rememberInfiniteTransition(label = "wave").animateFloat(
        initialValue = 0.2f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wavePulse"
    )
    val stages = listOf("Prepare", "Send", "Reply", "Check")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "AI Auto Translate",
                    style = MaterialTheme.typography.headlineMedium,
                    color = StudioInk
                )
                Text(
                    text = aiSettings.mode.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioLime
                )
            }
            Text(
                text = "00:%02d".format(processing.elapsedSeconds),
                style = MaterialTheme.typography.labelLarge,
                color = StudioInkMuted
            )
        }

        // Animated waveform visualizer card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = StudioSurface,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, StudioOutline)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "မြန်မာဘာသာသို့ အလိုအလျောက် ပြန်ဆိုနေသည်…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = StudioInk
                )
                Spacer(Modifier.height(14.dp))
                WaveformVisualizer(
                    peaks = waveformPeaks,
                    progressFraction = if (processing.isRunning) pulse else 1f,
                    activeColor = PastelLavender,
                    inactiveColor = StudioSurfaceHigh
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    stages.forEach { st ->
                        val active = st == processing.stageLabel
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = if (active) StudioLime else StudioSurfaceHigh,
                            shape = RoundedCornerShape(50)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = st,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (active) StudioOnLime else StudioInkMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        // Batch Progress Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = PastelLime,
            shape = RoundedCornerShape(22.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Batch 1 / 1",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CardInkDark
                    )
                    Text(
                        text = "${processing.percent}%",
                        style = MaterialTheme.typography.displaySmall.copy(fontSize = 32.sp),
                        color = CardInkDark
                    )
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { processing.percent / 100f },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                    color = CardInkDark,
                    trackColor = CardInkDark.copy(alpha = 0.2f)
                )
            }
        }

        // Done / Remaining counters
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.weight(1f),
                color = StudioSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, StudioOutline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "${processing.doneCount}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = StudioLime
                    )
                    Text("ပြီးပြီ (Done)", style = MaterialTheme.typography.bodySmall, color = StudioInkMuted)
                }
            }
            Surface(
                modifier = Modifier.weight(1f),
                color = PastelMint,
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "${processing.remainingCount}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = CardInkDark
                    )
                    Text("ကျန်သေးတယ်", style = MaterialTheme.typography.bodySmall, color = CardInkDark.copy(alpha = 0.72f))
                }
            }
        }

        if (processing.hasError && !processing.errorMessage.isNullOrBlank()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF3A1A1D),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFFF6B6B).copy(alpha = 0.7f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Server ချိတ်ဆက်မှု အမှား",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFFFF8A8A)
                    )
                    Text(
                        text = processing.errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = StudioInk
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onRetryFreeCloud,
                            modifier = Modifier.weight(1f).testTag("retry_free_cloud_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = StudioLime, contentColor = StudioOnLime),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Free Server နဲ့ပြန်လုပ်", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = onOpenAiEngine,
                            modifier = Modifier.weight(1f).testTag("open_ai_engine_error_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, StudioLime)
                        ) {
                            Text("AI Engine", color = StudioLime, fontSize = 12.sp)
                        }
                    }
                }
            }
        } else {
            FirebaseNoticeBanner(
                text = when (aiSettings.mode) {
                    com.example.data.model.AiEngineMode.FREE_CLOUD ->
                        "Free Cloud Servers ချိတ်ဆက်ထားသည် (MyMemory → Lingva → Pollinations AI) — API Key မလို၊ Offline ဖြစ်လျှင် Local Glossary သို့ အလိုအလျောက် ပြောင်းပေးမည်။"
                    com.example.data.model.AiEngineMode.LOCAL_GLOSSARY ->
                        "Offline Glossary (100% Local) ဖြင့် ဘာသာပြန်နေသည် — Internet မလိုပါ။"
                    com.example.data.model.AiEngineMode.LOCAL_LAN_LLM ->
                        "Local AI Server (${aiSettings.localServerUrl}) ဖြင့် ချိတ်ဆက်နေသည်။ PC/Termux မရှိရင် AI Engine tab မှာ Free Cloud Servers သို့ ပြောင်းပါ။"
                    com.example.data.model.AiEngineMode.SAMPLE_PREVIEW ->
                        "Sample Template Preview ဖြင့် ပြသနေသည် — တကယ့်ဘာသာပြန်ရန် AI Engine တွင် Free Cloud Servers ကို ရွေးပါ။"
                }
            )
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = onStop,
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("stop_translate_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = StudioSurfaceHigh, contentColor = StudioInk)
        ) {
            Text(if (processing.hasError) "Editor သို့ သွားမယ်" else "Auto ရပ်မယ်", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun AutoVoiceScreen(
    script: String,
    waveformPeaks: List<Float>,
    progress: Int,
    status: String,
    savedPath: String?,
    isGenerating: Boolean,
    pitch: Float,
    rate: Float,
    ttsEngine: TtsVoiceEngine,
    onScriptChange: (String) -> Unit,
    onRegenerateVoice: () -> Unit,
    onContinueToEditor: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { ttsEngine.stop(); onBack() }
    val isSpeaking by ttsEngine.isSpeaking.collectAsState()
    val isSynthesizing by ttsEngine.isSynthesizing.collectAsState()
    val selectedVoice by ttsEngine.selectedVoice.collectAsState()
    val pulse by rememberInfiniteTransition(label = "voice_wave").animateFloat(
        initialValue = 0.25f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "voiceWavePulse"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        StudioTopBar(
            title = "Burmese Voiceover",
            subtitle = "Script → မြန်မာလို အသံထုတ်ရန်",
            onBack = { ttsEngine.stop(); onBack() }
        )
        StepIndicatorBar(activeStep = 3)

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = PastelLavender,
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Mic, contentDescription = null, tint = CardInkDark, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "မြန်မာ AI အသံထုတ်ခြင်း (Free)",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = CardInkDark
                            )
                        }
                        Text(
                            text = "$progress%",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = CardInkDark
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    WaveformVisualizer(
                        peaks = waveformPeaks,
                        progressFraction = if (isGenerating || isSpeaking || isSynthesizing) pulse else (progress / 100f),
                        activeColor = CardInkDark,
                        inactiveColor = CardInkDark.copy(alpha = 0.25f)
                    )
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { (progress / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
                        color = CardInkDark,
                        trackColor = CardInkDark.copy(alpha = 0.2f)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = status,
                        style = MaterialTheme.typography.bodySmall,
                        color = CardInkDark.copy(alpha = 0.85f)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BurmeseVoiceOption.entries.forEach { option ->
                    FilterChip(
                        selected = selectedVoice == option,
                        onClick = { ttsEngine.selectVoice(option) },
                        label = { Text(option.shortLabel) },
                        modifier = Modifier.testTag("auto_voice_option_${option.name.lowercase()}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StudioLime,
                            selectedLabelColor = StudioOnLime
                        )
                    )
                }
            }

            Text(
                text = "Generated Script (ပြင်ဆင်နိုင်သည်)",
                style = MaterialTheme.typography.titleSmall,
                color = StudioInk
            )
            OutlinedTextField(
                value = script,
                onValueChange = onScriptChange,
                modifier = Modifier.fillMaxWidth().weight(1f).testTag("auto_voice_script_input"),
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = StudioInk)
            )

            if (!savedPath.isNullOrBlank()) {
                val labelPrefix = if (savedPath.endsWith(".wav", ignoreCase = true)) "WAV saved:" else "MP3 saved:"
                Text(
                    text = "$labelPrefix $savedPath",
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioLime
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (isSpeaking || isSynthesizing) ttsEngine.stop() else ttsEngine.speak(script, pitch, rate, selectedVoice)
                    },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("auto_voice_preview_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, StudioLime)
                ) {
                    if (isSynthesizing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = StudioLime
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Loading...", color = StudioLime)
                    } else {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = StudioLime
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isSpeaking) "Stop" else "နားဆင်မယ်", color = StudioLime)
                    }
                }
                OutlinedButton(
                    onClick = onRegenerateVoice,
                    enabled = !isGenerating && !isSynthesizing,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("auto_voice_regen_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, StudioOutline)
                ) {
                    Text("ပြန်ထုတ်မယ်", color = StudioInk)
                }
            }

            Button(
                onClick = { ttsEngine.stop(); onContinueToEditor() },
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("auto_voice_to_editor_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StudioLime, contentColor = StudioOnLime)
            ) {
                Text(
                    "Video Editor ထဲ ဆက်သွားမယ်",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
                )
            }
        }
    }
}
