package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val toolType: String,
    val videoUriString: String?,
    val videoFileName: String,
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val fileSizeBytes: Long,
    val segmentsJson: String,
    val caption: String,
    val hashtags: String,
    val coverHeadline: String,
    val coverHighlight: String,
    val status: String, // "Draft", "Translated", "Exported"
    val updatedAt: Long = System.currentTimeMillis()
)
