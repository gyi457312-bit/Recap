package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MovieFilter
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AiSettings
import com.example.data.model.ToolType
import com.example.ui.components.FreeBadgePill
import com.example.ui.components.MyaRecapLogo
import com.example.ui.theme.CardInkDark
import com.example.ui.theme.CardInkSub
import com.example.ui.theme.PastelAqua
import com.example.ui.theme.PastelBlush
import com.example.ui.theme.PastelButter
import com.example.ui.theme.PastelCoral
import com.example.ui.theme.PastelLavender
import com.example.ui.theme.PastelLime
import com.example.ui.theme.PastelMint
import com.example.ui.theme.PastelPeach
import com.example.ui.theme.PastelPeriwinkle
import com.example.ui.theme.PastelSeafoam
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioInkMuted
import com.example.ui.theme.StudioLime

@Composable
fun HomeScreen(
    aiSettings: AiSettings,
    onToolClick: (ToolType) -> Unit,
    onOpenAiEngine: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBg)
    ) {
        // Pinned Header Bar (never scrolls off screen — matches reference video!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MyaRecapLogo()
            FreeBadgePill(onClick = onOpenAiEngine)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Section Title: Create
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "Create",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = StudioInk
                    )
                    Text(
                        text = aiSettings.mode.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioLime,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenAiEngine)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Iconic Asymmetric Bento Grid matching the reference video 1:1
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Left column: Long Recap (tall) + Voice Studio (compact)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TallBentoCard(
                            title = "Long Recap",
                            subtitle = "ဗီဒီယိုအရှည် recap လုပ်ရန်",
                            hint = "Auto recap script",
                            color = PastelPeach,
                            icon = Icons.Filled.MovieFilter,
                            heightDp = 158,
                            testTag = "tool_long_recap",
                            onClick = { onToolClick(ToolType.LONG_RECAP) }
                        )
                        CompactSquareBentoCard(
                            title = "Voice Studio",
                            subtitle = "Text to speech",
                            hint = "မြန်မာအသံထုတ်ရန်",
                            color = PastelLavender,
                            icon = Icons.Filled.Mic,
                            heightDp = 118,
                            testTag = "tool_voice_studio",
                            onClick = { onToolClick(ToolType.VOICE_STUDIO) }
                        )
                    }

                    // Right column: Subtitles (compact) + Audio Dub (tall)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TallBentoCard(
                            title = "Subtitles",
                            subtitle = "မြန်မာစာတန်းထိုး",
                            hint = "Smart captions",
                            color = PastelMint,
                            icon = Icons.Filled.Subtitles,
                            heightDp = 132,
                            testTag = "tool_subtitles",
                            onClick = { onToolClick(ToolType.SUBTITLES) }
                        )
                        TallBentoCard(
                            title = "Audio Dub",
                            subtitle = "အသံသွင်း / WAV",
                            hint = "Voice narration",
                            color = PastelLime,
                            icon = Icons.Filled.HeadsetMic,
                            heightDp = 144,
                            testTag = "tool_audio_dub",
                            onClick = { onToolClick(ToolType.AUDIO_DUB) }
                        )
                    }
                }
            }

            // Stacked wide pastel rows — all visible right on first screen!
            item {
                WideBentoCard(
                    title = "SRT File Translator",
                    subtitle = "Translate SRT to Burmese",
                    color = PastelCoral,
                    icon = Icons.Filled.Translate,
                    testTag = "tool_srt_translator",
                    onClick = { onToolClick(ToolType.SRT_TRANSLATOR) }
                )
            }
            item {
                WideBentoCard(
                    title = "Recap 2.0",
                    subtitle = "Localize an edited recap",
                    color = PastelButter,
                    icon = Icons.Filled.AutoAwesome,
                    testTag = "tool_recap_2",
                    onClick = { onToolClick(ToolType.RECAP_2) }
                )
            }
            item {
                WideBentoCard(
                    title = "Split Video",
                    subtitle = "Split long videos into clips",
                    color = PastelSeafoam,
                    icon = Icons.Filled.ContentCut,
                    testTag = "tool_split_video",
                    onClick = { onToolClick(ToolType.SPLIT_VIDEO) }
                )
            }

            // Extra requested free tools
            item {
                Text(
                    text = "More Free Tools",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = StudioInkMuted,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MiniToolCard(
                        title = "Caption &\nHashtags",
                        color = PastelPeriwinkle,
                        icon = Icons.Filled.Tag,
                        modifier = Modifier.weight(1f),
                        testTag = "tool_caption_hashtags",
                        onClick = { onToolClick(ToolType.CAPTION_HASHTAGS) }
                    )
                    MiniToolCard(
                        title = "Cover\nStudio",
                        color = PastelBlush,
                        icon = Icons.Filled.Image,
                        modifier = Modifier.weight(1f),
                        testTag = "tool_cover_studio",
                        onClick = { onToolClick(ToolType.COVER_STUDIO) }
                    )
                    MiniToolCard(
                        title = "Audio\nExtractor",
                        color = PastelAqua,
                        icon = Icons.Filled.MusicNote,
                        modifier = Modifier.weight(1f),
                        testTag = "tool_audio_extractor",
                        onClick = { onToolClick(ToolType.AUDIO_EXTRACTOR) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TallBentoCard(
    title: String,
    subtitle: String,
    hint: String,
    color: Color,
    icon: ImageVector,
    heightDp: Int,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        color = color,
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CardInkDark.copy(alpha = 0.10f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = CardInkDark,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = CardInkDark.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    ),
                    color = CardInkDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Medium,
                        lineHeight = 16.sp
                    ),
                    color = CardInkSub,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = hint,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = CardInkDark.copy(alpha = 0.70f),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun CompactSquareBentoCard(
    title: String,
    subtitle: String,
    hint: String,
    color: Color,
    icon: ImageVector,
    heightDp: Int,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        color = color,
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    imageVector = Icons.Filled.GraphicEq,
                    contentDescription = title,
                    tint = CardInkDark,
                    modifier = Modifier.size(26.dp)
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = CardInkDark.copy(alpha = 0.55f),
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    ),
                    color = CardInkDark
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = CardInkSub
                )
                Text(
                    text = hint,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, lineHeight = 14.sp),
                    color = CardInkDark.copy(alpha = 0.72f),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun WideBentoCard(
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
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardInkDark.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = CardInkDark,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    ),
                    color = CardInkDark
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = CardInkSub,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(CardInkDark.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open $title",
                    tint = CardInkDark,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun MiniToolCard(
    title: String,
    color: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        color = color,
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = CardInkDark,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, lineHeight = 15.sp),
                color = CardInkDark,
                maxLines = 2
            )
        }
    }
}
