package com.example.a209516_afnannaufal_drnazatul_project2
// This room table with color stored as hex string
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val credits: Int,
    val grade: String,
    val lecturer: String = "Dr. Nazatul",
    val colorHex: String = "FF2196F3" // ← Store as String to avoid ULong/Long issues
)