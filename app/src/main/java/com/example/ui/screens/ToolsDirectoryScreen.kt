package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ToolType
import com.example.ui.components.PastelActionChip
import com.example.ui.theme.CardInkDark
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioInkMuted
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.StudioSurface

@Composable
fun ToolsDirectoryScreen(onToolClick: (ToolType) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(StudioBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("All Tools", style = MaterialTheme.typography.displaySmall, color = StudioInk)
            Text("10 free tools ready to run locally on Android", style = MaterialTheme.typography.bodySmall, color = StudioInkMuted)
            Spacer(Modifier.height(6.dp))
        }
        items(ToolType.entries) { tool ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onToolClick(tool) }
                    .testTag("directory_tool_${tool.routeId}"),
                color = StudioSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, StudioOutline)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(tool.cardColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            tool.title.take(2).uppercase(),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = CardInkDark
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(tool.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = StudioInk)
                            PastelActionChip(text = "FREE", containerColor = tool.cardColor)
                        }
                        Text(tool.burmeseSubtitle, style = MaterialTheme.typography.bodySmall, color = StudioInkMuted)
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = StudioInkMuted)
                }
            }
        }
    }
}
