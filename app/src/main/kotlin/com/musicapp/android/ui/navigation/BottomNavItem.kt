package com.musicapp.android.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Sync
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val labelRes: Int
) {
    data object Library : BottomNavItem(Screen.Library.route, Icons.Default.LibraryMusic, com.musicapp.android.R.string.library_title)
    data object Playlists : BottomNavItem(Screen.Playlists.route, Icons.Default.PlaylistPlay, com.musicapp.android.R.string.playlists_title)
    data object Sync : BottomNavItem(Screen.Sync.route, Icons.Default.Sync, com.musicapp.android.R.string.sync_title)
}
