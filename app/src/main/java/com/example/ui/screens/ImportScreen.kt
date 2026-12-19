package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AiSettings
import com.example.data.model.ToolType
import com.example.ui.components.StepIndicatorBar
import com.example.ui.components.StudioTopBar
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

@Composable
fun ImportScreen(
    selectedTool: ToolType,
    aiSettings: AiSettings,
    onToggleOneTapAuto: (Boolean) -> Unit,
    onToggleAutoVoice: (Boolean) -> Unit,
    onVideoSelected: (android.net.Uri, Boolean) -> Unit,
    onVideoLinkSubmitted: (String) -> Unit,
    onStartDemo: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var showLinkDialog by remember { mutableStateOf(false) }
    var videoLinkInput by remember { mutableStateOf("") }

    // Zero-permission Android Photo Picker (Google Play compliant!)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onVideoSelected(uri, true)
        }
    }

    // SAF Document Picker for video files
    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onVideoSelected(uri, true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        StudioTopBar(
            title = selectedTool.title,
            subtitle = selectedTool.burmeseSubtitle,
            onBack = onBack
        )
        StepIndicatorBar(activeStep = 0)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Start with a video",
                style = MaterialTheme.typography.headlineLarge,
                color = StudioInk
            )
            Text(
                text = "ဗီဒီယို ရွေးချယ် စတင်ပါ — Gallery, Files သို့မဟုတ် Video Link မှ ရွေးနိုင်ပါသည်။",
                style = MaterialTheme.typography.bodyMedium,
                color = StudioInkMuted
            )
            Spacer(Modifier.height(4.dp))

            // Big Gallery Card (Lime-yellow matching the video!)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(136.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                        )
                    }
                    .testTag("import_gallery_card"),
                color = PastelLime,
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Gallery",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = CardInkDark
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "ဖုန်းထဲက ဗီဒီယို (No Storage Permission)",
                            style = MaterialTheme.typography.bodySmall,
                            color = CardInkDark.copy(alpha = 0.75f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(CardInkDark.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VideoLibrary,
                            contentDescription = "Pick from Gallery",
                            tint = CardInkDark,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }

            ImportSourceRow(
                title = "Files",
                subtitle = "Device folder / MP4 / MKV / MOV",
                color = PastelLavender,
                icon = Icons.Filled.FolderOpen,
                testTag = "import_files_card",
                onClick = { documentPickerLauncher.launch(arrayOf("video/*")) }
            )

            ImportSourceRow(
                title = "Video Link",
                subtitle = "Paste direct http/https video URL",
                color = PastelMint,
                icon = Icons.Filled.Link,
                testTag = "import_link_card",
                onClick = { showLinkDialog = true }
            )

            Spacer(Modifier.height(4.dp))

            // One-Tap Auto Checkbox Card (exact match to video!)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onToggleOneTapAuto(!aiSettings.oneTapAuto) }
                    .testTag("one_tap_auto_card"),
                color = StudioSurface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(
                    width = if (aiSettings.oneTapAuto) 1.5.dp else 1.dp,
                    color = if (aiSettings.oneTapAuto) StudioLime else StudioOutline
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Checkbox(
                        checked = aiSettings.oneTapAuto,
                        onCheckedChange = onToggleOneTapAuto,
                        colors = CheckboxDefaults.colors(
                            checkedColor = StudioLime,
                            checkmarkColor = StudioOnLime,
                            uncheckedColor = StudioInkMuted
                        ),
                        modifier = Modifier.testTag("one_tap_auto_checkbox")
                    )
                    Spacer(Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f).padding(top = 6.dp)) {
                        Text(
                            text = "One-Tap Auto",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = StudioInk
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "တစ်ဆင့်ချင်း နှိပ်စရာမလိုဘဲ Transcript → AI Script → မြန်မာအသံထုတ် → Edit အထိ အလိုအလျောက် ဆက်လုပ်ပေးမည်။",
                            style = MaterialTheme.typography.bodySmall,
                            color = StudioInkMuted
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onToggleAutoVoice(!aiSettings.autoGenerateVoice) }
                        ) {
                            Checkbox(
                                checked = aiSettings.autoGenerateVoice,
                                onCheckedChange = onToggleAutoVoice,
                                colors = CheckboxDefaults.colors(
                                    checkedColor = StudioLime,
                                    checkmarkColor = StudioOnLime,
                                    uncheckedColor = StudioInkMuted
                                ),
                                modifier = Modifier.testTag("auto_voice_checkbox")
                            )
                            Text(
                                text = "မြန်မာလို အသံဖိုင်ပါ တခါထဲထုတ်မယ် (Auto TTS → WAV)",
                                style = MaterialTheme.typography.bodySmall,
                                color = StudioInk
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${aiSettings.mode.label} · Stop at Edit",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudioLime
                        )
                    }
                }
            }

            // Try Sample Demo button so users can immediately test every editor tool
            OutlinedButton(
                onClick = onStartDemo,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("try_demo_button"),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, StudioOutline)
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = StudioLime,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Demo Drama ဖြင့် စမ်းသပ်ကြည့်မယ်",
                    style = MaterialTheme.typography.labelLarge,
                    color = StudioInk
                )
            }
        }

        // Bottom Lime Primary Action Button
        Button(
            onClick = {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .height(54.dp)
                .testTag("choose_video_button"),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = StudioLime,
                contentColor = StudioOnLime
            )
        ) {
            Text(
                text = "Choose video",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
            )
        }
    }

    if (showLinkDialog) {
        AlertDialog(
            onDismissRequest = { showLinkDialog = false },
            containerColor = StudioSurface,
            title = { Text("Paste Video URL", color = StudioInk) },
            text = {
                OutlinedTextField(
                    value = videoLinkInput,
                    onValueChange = { videoLinkInput = it },
                    placeholder = { Text("https://example.com/drama.mp4") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("video_link_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLinkDialog = false
                        onVideoLinkSubmitted(videoLinkInput.trim())
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StudioLime, contentColor = StudioOnLime)
                ) { Text("Import") }
            },
            dismissButton = {
                TextButton(onClick = { showLinkDialog = false }) { Text("Cancel", color = StudioInkMuted) }
            }
        )
    }
}

@Composable
private fun ImportSourceRow(
    title: String,
    subtitle: String,
    color: Color,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        color = color,
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = CardInkDark,
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = CardInkDark
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = CardInkDark.copy(alpha = 0.72f)
                )
            }
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(CardInkDark.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Add",
                    tint = CardInkDark,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
