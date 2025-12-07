package com.nyp.sit.it2161.noteapp

import android.app.Application
import com.nyp.sit.it2161.noteapp.data.NoteDatabase

class QuickNotesApplication : Application() {
    val database: NoteDatabase by lazy { NoteDatabase.getDatabase(this) }
}