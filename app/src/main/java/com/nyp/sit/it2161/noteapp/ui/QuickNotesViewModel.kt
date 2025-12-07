package com.nyp.sit.it2161.noteapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.nyp.sit.it2161.noteapp.QuickNotesApplication
import com.nyp.sit.it2161.noteapp.data.Note
import com.nyp.sit.it2161.noteapp.data.NoteDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NoteViewModel(private val noteDao: NoteDao) : ViewModel() {

    // Hot flow required for UI to react to changes automatically
    val allNotes: StateFlow<List<Note>> = noteDao.getAllNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun saveNote(title: String, content: String, existingId: Int? = null) {
        val currentTime = System.currentTimeMillis()
        // If ID is -1 or null, Room treats 0 as "generate new ID"
        val noteId = if (existingId == -1) 0 else (existingId ?: 0)

        val note = Note(
            id = noteId,
            title = title,
            content = content,
            lastEdited = currentTime
        )
        viewModelScope.launch {
            if (noteId == 0) {
                noteDao.insertNote(note)
            } else {
                noteDao.updateNote(note)
            }
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            noteDao.deleteNote(note)
        }
    }

    suspend fun getNote(id: Int): Note? {
        return noteDao.getNoteById(id)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as QuickNotesApplication)
                NoteViewModel(application.database.noteDao())
            }
        }
    }
}