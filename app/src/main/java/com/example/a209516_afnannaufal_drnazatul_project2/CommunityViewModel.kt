package com.example.a209516_afnannaufal_drnazatul_project2

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch

data class StudyTip(
    val id: String = "",
    val author: String = "",
    val tip: String = "",
    val timestamp: Long = 0L
)

class CommunityViewModel : ViewModel() {

    private var db: FirebaseFirestore? = null
    private var tipsCollection: com.google.firebase.firestore.CollectionReference? = null

    var tips by mutableStateOf<List<StudyTip>>(emptyList())
    var isLoading by mutableStateOf(false)
    var draftTip by mutableStateOf("")
    var draftAuthor by mutableStateOf("")
    var postSuccess by mutableStateOf(false)

    // ── Edit state ────────────────────────────────────────────────────────
    var isEditing by mutableStateOf(false)
    var editingId by mutableStateOf("")
    var editDraftTip by mutableStateOf("")
    var editDraftAuthor by mutableStateOf("")

    // ── Delete state ──────────────────────────────────────────────────────
    var tipToDelete by mutableStateOf<StudyTip?>(null)

    init {
        try {
            db = Firebase.firestore
            tipsCollection = db?.collection("study_tips")
            fetchTips()
        } catch (e: Exception) {
            // Running in Preview — Firebase not initialized
        }
    }

    fun fetchTips() {
        isLoading = true
        tipsCollection
            ?.orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            ?.addSnapshotListener { snapshot, error ->
                if (error != null) {
                    isLoading = false
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    tips = snapshot.documents.map { doc ->
                        StudyTip(
                            id = doc.id,
                            author = doc.getString("author") ?: "Anonymous",
                            tip = doc.getString("tip") ?: "",
                            timestamp = doc.getLong("timestamp") ?: 0L
                        )
                    }
                }
                isLoading = false
            }
        if (tipsCollection == null) isLoading = false
    }

    fun postTip() {
        if (draftTip.isBlank()) return
        viewModelScope.launch {
            val tip = hashMapOf(
                "author" to draftAuthor.ifBlank { "Anonymous" },
                "tip" to draftTip,
                "timestamp" to System.currentTimeMillis()
            )
            tipsCollection?.add(tip)
                ?.addOnSuccessListener {
                    postSuccess = true
                    draftTip = ""
                    draftAuthor = ""
                }
        }
    }

    // ── Start editing a tip ───────────────────────────────────────────────
    fun startEditing(tip: StudyTip) {
        isEditing = true
        editingId = tip.id
        editDraftTip = tip.tip
        editDraftAuthor = tip.author
    }

    // ── Save edited tip to Firestore ──────────────────────────────────────
    fun saveEdit() {
        if (editDraftTip.isBlank()) return
        viewModelScope.launch {
            val updated = hashMapOf(
                "author" to editDraftAuthor.ifBlank { "Anonymous" },
                "tip" to editDraftTip,
                "timestamp" to System.currentTimeMillis()
            )
            tipsCollection?.document(editingId)
                ?.set(updated)
                ?.addOnSuccessListener {
                    isEditing = false
                    editingId = ""
                    editDraftTip = ""
                    editDraftAuthor = ""
                }
        }
    }

    // ── Delete tip from Firestore ─────────────────────────────────────────
    fun deleteTip(tip: StudyTip) {
        viewModelScope.launch {
            tipsCollection?.document(tip.id)?.delete()
        }
        tipToDelete = null
    }

    fun cancelEdit() {
        isEditing = false
        editingId = ""
        editDraftTip = ""
        editDraftAuthor = ""
    }

    fun clearSuccess() { postSuccess = false }
}