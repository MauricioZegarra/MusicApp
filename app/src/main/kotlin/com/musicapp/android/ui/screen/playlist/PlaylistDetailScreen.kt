package com.musicapp.android.ui.screen.playlist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.musicapp.android.R
import com.musicapp.feature.playlist.PlaylistViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistDetailScreen(
    playlistId: String,
    onSongSelected: () -> Unit,
    onMetadataEdit: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: PlaylistViewModel = hiltViewModel()
) {
    val localPlaylists by viewModel.localPlaylists.collectAsState()
    val syncedPlaylists by viewModel.synchronizedPlaylists.collectAsState()
    val gainMap by viewModel.gainMap.collectAsState()
    val playlist = (localPlaylists + syncedPlaylists).find { it.id == playlistId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(playlist?.name ?: stringResource(R.string.playlist_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    TextButton(onClick = { viewModel.normalizePlaylist(playlistId) }) {
                        Text(stringResource(R.string.normalize_button))
                    }
                }
            )
        }
    ) { padding ->
        playlist ?: return@Scaffold
        Column(modifier = Modifier.padding(padding)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.auto_normalize_label),
                    modifier = Modifier.weight(1f)
                )
                Checkbox(
                    checked = playlist.normalizationEnabled,
                    onCheckedChange = { enabled ->
                        viewModel.setNormalizationEnabled(playlistId, enabled)
                    }
                )
            }
            LazyColumn {
                itemsIndexed(playlist.songIds) { index, songId ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSongSelected() }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = songId)
                            if (gainMap.containsKey(songId)) {
                                Text(text = "gain: ${"%.2f".format(gainMap[songId])}")
                            }
                        }
                        IconButton(onClick = { onMetadataEdit(songId) }) {
                            Icon(Icons.Default.Edit, contentDescription = null)
                        }
                    }
                }
            }
        }
    }
}
