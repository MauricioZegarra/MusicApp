package com.musicapp.android.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.musicapp.android.ui.screen.library.LibraryScreen
import com.musicapp.android.ui.screen.metadata.MetadataEditorScreen
import com.musicapp.android.ui.screen.player.PlayerScreen
import com.musicapp.android.ui.screen.playlist.PlaylistDetailScreen
import com.musicapp.android.ui.screen.playlist.PlaylistsScreen
import com.musicapp.android.ui.screen.sync.SyncScreen

@Composable
fun MusicNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Screen.Library.route) {
        composable(Screen.Library.route) {
            LibraryScreen(
                onSongSelected = { _, _ -> navController.navigate(Screen.Player.route) },
                onMetadataEdit = { songId -> navController.navigate(Screen.MetadataEditor().createRoute(songId)) },
                onNavigateToPlaylists = { navController.navigate(Screen.Playlists.route) },
                onNavigateToSync = { navController.navigate(Screen.Sync.route) }
            )
        }
        composable(Screen.Player.route) {
            PlayerScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Playlists.route) {
            PlaylistsScreen(
                onPlaylistSelected = { id -> navController.navigate(Screen.PlaylistDetail().createRoute(id)) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.PlaylistDetail().route,
            arguments = listOf(navArgument("playlistId") { type = NavType.StringType })
        ) { backStackEntry ->
            val playlistId = backStackEntry.arguments?.getString("playlistId").orEmpty()
            PlaylistDetailScreen(
                playlistId = playlistId,
                onSongSelected = { navController.navigate(Screen.Player.route) },
                onMetadataEdit = { songId -> navController.navigate(Screen.MetadataEditor().createRoute(songId)) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.MetadataEditor().route,
            arguments = listOf(navArgument("songId") { type = NavType.StringType })
        ) { backStackEntry ->
            val songId = backStackEntry.arguments?.getString("songId").orEmpty()
            MetadataEditorScreen(songId = songId, onBack = { navController.popBackStack() })
        }
        composable(Screen.Sync.route) {
            SyncScreen(onBack = { navController.popBackStack() })
        }
    }
}
