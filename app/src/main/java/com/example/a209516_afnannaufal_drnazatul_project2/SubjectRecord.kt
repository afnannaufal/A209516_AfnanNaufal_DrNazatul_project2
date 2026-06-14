package com.example.a209516_afnannaufal_drnazatul_project2

import androidx.compose.ui.graphics.Color

data class SubjectRecord(
    val id: Int = 0,          // ← ADD THIS
    val name: String,
    val credits: Int,
    val grade: String,
    val lecturer: String = "Dr. Nazatul",
    val color: Color = Color(0xFF2196F3)
)

data class StudentProfile(
    val name: String = "",
    val studentId: String = "A209516",
    val faculty: String = "FTSM"
)