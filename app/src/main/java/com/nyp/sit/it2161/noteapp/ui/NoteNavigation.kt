package com.nyp.sit.it2161.noteapp.ui

import android.R.attr.defaultValue
import android.R.attr.type
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val ADD_EDIT = "add_edit?noteId={noteId}"
    const val VIEW = "view/{noteId}"
}


@Composable
fun QuickNotesApp() {
    val navController = rememberNavController()
    // Using the factory to ensure Room DB is injected
    val viewModel: NoteViewModel = viewModel(factory = NoteViewModel.Factory)

    NavHost(navController = navController, startDestination = Routes.SPLASH) {

        // --- 1. Splash Screen ---
        composable(Routes.SPLASH) {
            SplashScreen(onTimeout = {
                navController.navigate(Routes.HOME) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            })
        }

        // --- 2. Landing / Home Screen ---
        composable(Routes.HOME) {
            HomeScreen(
                viewModel = viewModel,
                onAddClick = { navController.navigate("add_edit?noteId=-1") },
                onNoteClick = { noteId -> navController.navigate("view/$noteId") }
            )
        }

        // --- 3. Add / Edit Screen ---
        composable(
            route = Routes.ADD_EDIT,
            arguments = listOf(navArgument("noteId") { defaultValue = -1 })
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getInt("noteId") ?: -1
            AddEditNoteScreen(
                viewModel = viewModel,
                noteId = noteId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // --- 4. View Entry Screen ---
        composable(
            route = Routes.VIEW,
            arguments = listOf(navArgument("noteId") { type = NavType.IntType })
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getInt("noteId") ?: -1
            ViewNoteScreen(
                viewModel = viewModel,
                noteId = noteId,
                onNavigateBack = { navController.popBackStack() },
                onEditClick = { navController.navigate("add_edit?noteId=$noteId") },
                onDeleteClick = { navController.popBackStack() }
            )
        }
    }
}