package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ExportResult
import com.example.data.model.VideoMetadataInfo
import com.example.media.MediaEngine
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.CardInkDark
import com.example.ui.theme.PastelLime
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioInkMuted
import com.example.ui.theme.StudioLime
import com.example.ui.theme.StudioOnLime
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSurface

@Composable
fun ExportRenderScreen(
    progress: Int,
    statusMessage: String,
    videoMeta: VideoMetadataInfo,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        StudioTopBar(title = "Video rendering", onBack = onBack)

        Text(
            text = "Creating your video",
            style = MaterialTheme.typography.headlineLarge,
            color = StudioInk
        )

        Spacer(Modifier.height(6.dp))

        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(168.dp)) {
            CircularProgressIndicator(
                progress = { (progress / 100f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxSize(),
                color = StudioLime,
                trackColor = StudioSurface,
                strokeWidth = 10.dp
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$progress%",
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 36.sp),
                    color = StudioLime
                )
                Text(
                    text = "MP4 + SRT + PNG",
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioInkMuted
                )
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = StudioSurface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, StudioOutline)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Export status", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = StudioInk)
                Text(statusMessage, style = MaterialTheme.typography.bodySmall, color = StudioLime)
                Spacer(Modifier.height(4.dp))
                Surface(color = PastelLime, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        text = "Engine measurements",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CardInkDark,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Text(
                    text = "Storage available: ${MediaEngine.getAvailableStorageGb()}\nSource: ${videoMeta.width}×${videoMeta.height} · ${videoMeta.mimeType}\nEncoder: On-device MediaStore / MediaMuxer",
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioInkMuted
                )
            }
        }
    }
}

@Composable
fun ExportResultScreen(
    result: ExportResult,
    coverFrame: Bitmap?,
    onCopyCaption: () -> Unit,
    onDoneHome: () -> Unit
) {
    BackHandler { onDoneHome() }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        StudioTopBar(title = "Export", onBack = onDoneHome)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(StudioSuccess.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Check, contentDescription = "Done", tint = StudioSuccess)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "ဗီဒီယို အသင့်ဖြစ်ပါပြီ",
                        style = MaterialTheme.typography.headlineMedium,
                        color = StudioInk
                    )
                    Text(
                        text = "Saved locally — ready to post!",
                        style = MaterialTheme.typography.bodySmall,
                        color = StudioSuccess
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = StudioSurface,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, StudioOutline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (coverFrame != null) {
                            Image(
                                bitmap = coverFrame.asImageBitmap(),
                                contentDescription = "Export preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(72.dp).clip(RoundedCornerShape(14.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Subtitle Package", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = StudioInk)
                            Text(result.fileName, style = MaterialTheme.typography.labelSmall, color = StudioLime, maxLines = 1)
                            Text(
                                "${result.resolution} · ${result.durationLabel} · ${result.fileSizeLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = StudioInkMuted
                            )
                        }
                    }
                    Text(
                        text = "သိမ်းထားသည့်နေရာ : ${result.savedLocation}",
                        style = MaterialTheme.typography.bodySmall,
                        color = StudioSuccess
                    )
                    result.srtSavedPath?.let {
                        Text("SRT: $it", style = MaterialTheme.typography.labelSmall, color = StudioInkMuted)
                    }
                    result.coverSavedPath?.let {
                        Text("Cover PNG: $it", style = MaterialTheme.typography.labelSmall, color = StudioInkMuted)
                    }
                }
            }

            // Caption & Hashtags Box (matching reference video!)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = StudioSurface,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, StudioOutline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Caption & Hashtags",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = StudioLime
                    )
                    Text(
                        text = result.caption,
                        style = MaterialTheme.typography.bodyMedium,
                        color = StudioInk
                    )
                    Text(
                        text = result.hashtags,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = PastelLime
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Caption", "${result.caption}\n\n${result.hashtags}"))
                                onCopyCaption()
                            },
                            modifier = Modifier.weight(1f).testTag("copy_caption_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StudioLime, contentColor = StudioOnLime)
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Copy")
                        }
                        OutlinedButton(
                            onClick = { MediaEngine.shareText(context, "${result.caption}\n\n${result.hashtags}") },
                            modifier = Modifier.weight(1f).testTag("share_caption_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, StudioOutline)
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp), tint = StudioInk)
                            Spacer(Modifier.width(6.dp))
                            Text("Share", color = StudioInk)
                        }
                    }
                }
            }

            if (result.isNoticeSampleAi) {
                FirebaseNoticeBanner(
                    text = "Caption & hashtags were generated from a local template. Enable Firebase for live Gemini AI copywriting, or connect a local Ollama/LM Studio server in AI Engine."
                )
            }

            Button(
                onClick = onDoneHome,
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("export_done_home_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PastelLime, contentColor = CardInkDark)
            ) {
                Icon(Icons.Filled.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Back to Home", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold))
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}
