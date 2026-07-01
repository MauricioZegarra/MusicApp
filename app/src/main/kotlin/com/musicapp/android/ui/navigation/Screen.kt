package com.musicapp.android.ui.navigation

sealed class Screen(val route: String) {
    data object Library : Screen("library")
    data object Playlists : Screen("playlists")
    data object Player : Screen("player")
    data object Sync : Screen("sync")
    data class PlaylistDetail(val playlistId: String = "{playlistId}") : Screen("playlist/{playlistId}") {
        fun createRoute(id: String) = "playlist/$id"
    }
    data class MetadataEditor(val songId: String = "{songId}") : Screen("metadata/{songId}") {
        fun createRoute(id: String) = "metadata/$id"
    }
    data class FolderDetail(val folderPath: String = "{folderPath}") : Screen("folder/{folderPath}") {
        fun createRoute(path: String) = "folder/${path.encodeForRoute()}"
    }
}

fun String.encodeForRoute(): String = java.net.URLEncoder.encode(this, "UTF-8")
fun String.decodeFromRoute(): String = java.net.URLDecoder.decode(this, "UTF-8")
