package com.musicapp.android.ui.screen.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.musicapp.android.R
import com.musicapp.core.domain.model.PlaybackSource
import com.musicapp.core.domain.model.Song
import com.musicapp.feature.library.LibraryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    onSongSelected: (List<String>, Int) -> Unit,
    onMetadataEdit: (String) -> Unit,
    onNavigateToPlaylists: () -> Unit,
    onNavigateToSync: () -> Unit,
    viewModel: LibraryViewModel = hiltViewModel()
) {
    val songs by viewModel.allSongs.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    var query by remember { mutableStateOf("") }

    val displayList = if (query.isBlank()) songs else searchResults

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.library_title)) },
                actions = {
                    IconButton(onClick = { viewModel.scanLibrary() }) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                    }
                    IconButton(onClick = onNavigateToPlaylists) {
                        Icon(Icons.Default.MoreVert, contentDescription = null)
                    }
                    IconButton(onClick = onNavigateToSync) {
                        Icon(Icons.Default.MoreVert, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            TextField(
                value = query,
                onValueChange = { q ->
                    query = q
                    viewModel.search(q)
                },
                placeholder = { Text(stringResource(R.string.search_hint)) },
                modifier = Modifier.fillMaxWidth().padding(8.dp)
            )
            LazyColumn {
                itemsIndexed(displayList) { index, song ->
                    SongRow(
                        song = song,
                        onClick = { onSongSelected(displayList.map { it.id }, index) },
                        onEdit = { onMetadataEdit(song.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun SongRow(song: Song, onClick: () -> Unit, onEdit: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = song.title)
            Text(text = song.artist)
        }
        IconButton(onClick = onEdit) {
            Icon(Icons.Default.Edit, contentDescription = null)
        }
    }
}
