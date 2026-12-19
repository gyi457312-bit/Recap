package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AiEngineMode
import com.example.data.model.AiSettings
import com.example.media.MediaEngine
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.components.PastelActionChip
import com.example.ui.theme.CardInkDark
import com.example.ui.theme.PastelLime
import com.example.ui.theme.PastelMint
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioInkMuted
import com.example.ui.theme.StudioLime
import com.example.ui.theme.StudioOnLime
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSurface

@Composable
fun AiEngineScreen(
    settings: AiSettings,
    testStatus: String?,
    isTesting: Boolean,
    onSaveSettings: (AiSettings) -> Unit,
    onTestLocalServer: () -> Unit
) {
    var serverUrl by remember(settings.localServerUrl) { mutableStateOf(settings.localServerUrl) }
    var modelName by remember(settings.localModelName) { mutableStateOf(settings.localModelName) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(StudioBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("AI Engine", style = MaterialTheme.typography.displaySmall, color = StudioInk)
            Text("Free Local-First AI & On-Device Media Engines", style = MaterialTheme.typography.bodySmall, color = StudioInkMuted)
        }

        item {
            FirebaseNoticeBanner(
                text = "Gemini cloud AI in AI Studio requires Firebase setup (currently declined). You can run 100% locally using Offline Glossary or connect your own free local Ollama / LM Studio server on Wi-Fi below!"
            )
        }

        // Engine Mode Selector
        item {
            Text("Select Translation & Script Engine", style = MaterialTheme.typography.titleMedium, color = StudioInk)
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AiEngineMode.entries.forEach { mode ->
                    val selected = settings.mode == mode
                    val desc = when (mode) {
                        AiEngineMode.LOCAL_GLOSSARY -> "Built-in offline Chinese/English → Burmese phrase glossary. Instant, zero internet required."
                        AiEngineMode.LOCAL_LAN_LLM -> "Connect directly to your own free Ollama / LM Studio / LocalAI server (e.g. Qwen 2.5, Gemma 3, Llama)."
                        AiEngineMode.SAMPLE_PREVIEW -> "Returns clearly labeled sample preview responses until Firebase AI Logic is enabled."
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSaveSettings(settings.copy(mode = mode)) }
                            .testTag("ai_mode_${mode.name.lowercase()}"),
                        color = StudioSurface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) StudioLime else StudioOutline)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = { onSaveSettings(settings.copy(mode = mode)) },
                                colors = RadioButtonDefaults.colors(selectedColor = StudioLime, unselectedColor = StudioInkMuted)
                            )
                            Spacer(Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f).padding(top = 8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(mode.label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = StudioInk)
                                    PastelActionChip(
                                        text = mode.badge,
                                        containerColor = if (mode == AiEngineMode.LOCAL_GLOSSARY) PastelMint else PastelLime
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(desc, style = MaterialTheme.typography.bodySmall, color = StudioInkMuted)
                            }
                        }
                    }
                }
            }
        }

        // Local LAN Server Configuration (Ollama / LM Studio)
        item {
            Surface(
                color = StudioSurface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, StudioOutline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Dns, contentDescription = null, tint = StudioLime)
                        Spacer(Modifier.width(8.dp))
                        Text("Local AI Server Setup (Free · No API Key)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = StudioInk)
                    }
                    Text(
                        "On your PC/Termux, run Ollama (e.g. `ollama run qwen2.5:7b` with `OLLAMA_HOST=0.0.0.0`) on the same Wi-Fi, then enter the URL below.",
                        style = MaterialTheme.typography.bodySmall,
                        color = StudioInkMuted
                    )
                    OutlinedTextField(
                        value = serverUrl,
                        onValueChange = { serverUrl = it },
                        label = { Text("OpenAI-Compatible Base URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("local_ai_url_input")
                    )
                    OutlinedTextField(
                        value = modelName,
                        onValueChange = { modelName = it },
                        label = { Text("Model Name (e.g. qwen2.5:7b, gemma3:4b)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("local_ai_model_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                onSaveSettings(settings.copy(localServerUrl = serverUrl.trim(), localModelName = modelName.trim(), mode = AiEngineMode.LOCAL_LAN_LLM))
                            },
                            modifier = Modifier.weight(1f).testTag("save_local_ai_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = StudioLime, contentColor = StudioOnLime),
                            shape = RoundedCornerShape(14.dp)
                        ) { Text("Save & Use") }
                        Button(
                            onClick = {
                                onSaveSettings(settings.copy(localServerUrl = serverUrl.trim(), localModelName = modelName.trim()))
                                onTestLocalServer()
                            },
                            enabled = !isTesting,
                            modifier = Modifier.weight(1f).testTag("test_local_ai_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = PastelMint, contentColor = CardInkDark),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (isTesting) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = CardInkDark)
                            else Text("Test Server")
                        }
                    }
                    if (!testStatus.isNullOrBlank()) {
                        Text(testStatus, style = MaterialTheme.typography.bodySmall, color = StudioSuccess)
                    }
                }
            }
        }

        // Device Telemetry Card
        item {
            Surface(
                color = StudioSurface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, StudioOutline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Storage, contentDescription = null, tint = StudioLime)
                        Spacer(Modifier.width(8.dp))
                        Text("On-Device Engine Status", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = StudioInk)
                    }
                    StatusLine("Available Phone Storage", MediaEngine.getAvailableStorageGb())
                    StatusLine("MediaExtractor / MediaMuxer", "Ready (Lossless Split & Audio)")
                    StatusLine("Android TTS Voice Engine", "Ready (Local WAV Export)")
                    StatusLine("Room SQLite Local Database", "Ready (Offline Projects)")
                    StatusLine("SRT / Cover PNG Renderer", "Ready (MediaStore Export)")
                }
            }
        }
    }
}

@Composable
private fun StatusLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = StudioInkMuted)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = StudioSuccess, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text(value, style = MaterialTheme.typography.labelSmall, color = StudioInk)
        }
    }
}
