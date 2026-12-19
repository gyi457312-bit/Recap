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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ProjectEntity
import com.example.media.MediaEngine
import com.example.media.SrtUtils
import com.example.ui.components.PastelActionChip
import com.example.ui.theme.PastelLavender
import com.example.ui.theme.PastelLime
import com.example.ui.theme.PastelMint
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioInkMuted
import com.example.ui.theme.StudioLime
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.StudioSurface

@Composable
fun ProjectsScreen(
    projects: List<ProjectEntity>,
    onOpenProject: (ProjectEntity) -> Unit,
    onDuplicateProject: (ProjectEntity) -> Unit,
    onDeleteProject: (ProjectEntity) -> Unit
) {
    var search by remember { mutableStateOf("") }
    val filtered = remember(projects, search) {
        if (search.isBlank()) projects
        else projects.filter { it.title.contains(search, ignoreCase = true) || it.toolType.contains(search, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBg)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text("Projects", style = MaterialTheme.typography.displaySmall, color = StudioInk)
        Text("Saved locally on your phone (Room SQLite)", style = MaterialTheme.typography.bodySmall, color = StudioInkMuted)
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = StudioInkMuted) },
            placeholder = { Text("Search projects...") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().testTag("projects_search_input")
        )
        Spacer(Modifier.height(12.dp))

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = StudioInkMuted, modifier = Modifier.size(56.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("No projects yet", style = MaterialTheme.typography.titleMedium, color = StudioInk)
                    Text("Start a Subtitle, Recap, or Split Video project from Home.", style = MaterialTheme.typography.bodySmall, color = StudioInkMuted)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { project ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenProject(project) }
                            .testTag("project_card_${project.id}"),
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
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(StudioLime.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Movie, contentDescription = null, tint = StudioLime)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    project.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = StudioInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    "${project.height}p · ${SrtUtils.formatShortTime(project.durationMs)} · ${MediaEngine.formatBytes(project.fileSizeBytes)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StudioInkMuted
                                )
                                Spacer(Modifier.height(5.dp))
                                val chipColor = when (project.status) {
                                    "Exported" -> PastelLime
                                    "Translated" -> PastelMint
                                    else -> PastelLavender
                                }
                                PastelActionChip(text = project.status, containerColor = chipColor)
                            }
                            IconButton(onClick = { onDuplicateProject(project) }) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Duplicate", tint = StudioInkMuted, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { onDeleteProject(project) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = StudioInkMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
