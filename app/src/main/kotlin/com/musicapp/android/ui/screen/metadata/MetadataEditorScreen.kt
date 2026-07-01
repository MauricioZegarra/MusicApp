package com.musicapp.android.ui.screen.metadata

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.musicapp.android.R
import com.musicapp.feature.metadata.MetadataViewModel
import com.musicapp.feature.metadata.TrackNumberParser

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MetadataEditorScreen(
    songId: String,
    onBack: () -> Unit,
    viewModel: MetadataViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(songId) { viewModel.loadSong(songId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.metadata_editor_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.save() }) {
                        Icon(Icons.Default.Check, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        state?.let { s ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                TextField(
                    value = s.displayTitle,
                    onValueChange = { viewModel.updateTitle(it) },
                    label = { Text(stringResource(R.string.metadata_title)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                TextField(
                    value = s.artist,
                    onValueChange = { viewModel.updateArtist(it) },
                    label = { Text(stringResource(R.string.metadata_artist)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                TextField(
                    value = s.album,
                    onValueChange = { viewModel.updateAlbum(it) },
                    label = { Text(stringResource(R.string.metadata_album)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                TextField(
                    value = s.trackNumber?.toString() ?: "",
                    onValueChange = { viewModel.updateTrackNumber(TrackNumberParser.parse(it)) },
                    label = { Text(stringResource(R.string.metadata_track)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
