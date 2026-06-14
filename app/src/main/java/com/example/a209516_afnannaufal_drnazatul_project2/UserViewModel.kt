package com.example.a209516_afnannaufal_drnazatul_project2

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

open class UserViewModel(application: Application) : AndroidViewModel(application) {

    private var repository: SubjectRepository? = null
    val subjects: StateFlow<List<SubjectRecord>>

    init {
        var entityFlow: Flow<List<SubjectEntity>> = flowOf(emptyList())

        try {
            val dao = SubjectDatabase.getDatabase(application).subjectDao()
            repository = SubjectRepository(dao)
            entityFlow = repository!!.getAllSubjects()
        } catch (e: Exception) {
            // Running in Preview / no real Application context — fall back to empty list
        }

        subjects = entityFlow
            .map { entityList ->
                entityList.map { entity ->
                    SubjectRecord(
                        id = entity.id,
                        name = entity.name,
                        credits = entity.credits,
                        grade = entity.grade,
                        lecturer = entity.lecturer,
                        color = try {
                            Color(android.graphics.Color.parseColor("#${entity.colorHex}"))
                        } catch (e: Exception) {
                            Color(0xFF2196F3)
                        }
                    )
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }

    // ── Color helper ─────────────────────────────────────────────────────────
    private fun colorToHex(color: Color): String {
        return when {
            color == Color(0xFF2196F3) -> "FF2196F3"  // Blue
            color == Color(0xFF4CAF50) -> "FF4CAF50"  // Green
            color == Color(0xFFFF9800) -> "FFFF9800"  // Orange
            color == Color(0xFFE91E63) -> "FFE91E63"  // Pink
            else -> "FF2196F3"                         // Default blue
        }
    }

    // ── Profile & Search ─────────────────────────────────────────────────────
    var profile by mutableStateOf(StudentProfile())
    var searchQuery by mutableStateOf("")

    // ── GPA ──────────────────────────────────────────────────────────────────
    val totalGPA: Double
        get() {
            val list = subjects.value
            if (list.isEmpty()) return 0.0
            var totalPoints = 0.0
            var totalCredits = 0
            for (sub in list) {
                val gradeValue = when (sub.grade.uppercase()) {
                    "A" -> 4.0; "A-" -> 3.67; "B+" -> 3.33; "B" -> 3.0
                    "B-" -> 2.67; "C+" -> 2.33; "C" -> 2.0; else -> 0.0
                }
                totalPoints += (gradeValue * sub.credits)
                totalCredits += sub.credits
            }
            return if (totalCredits == 0) 0.0 else totalPoints / totalCredits
        }

    // ── Form Drafts ───────────────────────────────────────────────────────────
    var isEditing by mutableStateOf(false)
    var editingId by mutableStateOf<Int?>(null)
    var draftName by mutableStateOf("")
    var draftCredits by mutableStateOf("")
    var draftGrade by mutableStateOf("")
    var draftColor by mutableStateOf<Color?>(null)

    // ── Timer ─────────────────────────────────────────────────────────────────
    var isTimerRunning by mutableStateOf(false)
    var timeLeft by mutableStateOf(1500)

    // ── Actions ───────────────────────────────────────────────────────────────
    fun addSubject(selectedColor: Color) {
        viewModelScope.launch {
            repository?.insert(
                SubjectEntity(
                    name = draftName,
                    credits = draftCredits.toIntOrNull() ?: 0,
                    grade = draftGrade,
                    colorHex = colorToHex(selectedColor)
                )
            )
        }
    }

    fun saveEdit(selectedColor: Color) {
        viewModelScope.launch {
            repository?.update(
                SubjectEntity(
                    id = editingId ?: 0,
                    name = draftName,
                    credits = draftCredits.toIntOrNull() ?: 0,
                    grade = draftGrade,
                    colorHex = colorToHex(selectedColor)
                )
            )
        }
    }

    fun deleteSubject(subject: SubjectRecord) {
        viewModelScope.launch {
            repository?.delete(
                SubjectEntity(
                    id = subject.id,
                    name = subject.name,
                    credits = subject.credits,
                    grade = subject.grade,
                    colorHex = colorToHex(subject.color)
                )
            )
        }
    }

    fun updateName(newName: String) { profile = profile.copy(name = newName) }
    fun logout() { profile = StudentProfile(name = "") }

    fun clearDrafts() {
        draftName = ""; draftCredits = ""; draftGrade = ""
        draftColor = null; isEditing = false; editingId = null
    }

    fun startEditing(subject: SubjectRecord) {
        isEditing = true
        editingId = subject.id
        draftName = subject.name
        draftCredits = subject.credits.toString()
        draftGrade = subject.grade
        draftColor = subject.color
    }
}