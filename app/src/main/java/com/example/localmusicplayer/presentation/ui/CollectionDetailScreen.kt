package com.example.localmusicplayer.presentation.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.localmusicplayer.domain.model.AudioTrack

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionDetailScreen(
    title: String,
    tracks: List<AudioTrack>,
    onBack: () -> Unit,
    onTrackClick: (AudioTrack) -> Unit,
    onToggleFavorite: (AudioTrack) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            TrackList(
                tracks = tracks,
                onTrackClick = onTrackClick,
                onToggleFavorite = onToggleFavorite,
                emptyMessage = "No tracks found."
            )
        }
    }
}
