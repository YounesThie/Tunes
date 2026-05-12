package com.example.localmusicplayer.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.localmusicplayer.domain.model.AudioTrack
import com.example.localmusicplayer.domain.usecase.GetPlaylistTracksUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaylistViewModel @Inject constructor(
    private val getPlaylistTracksUseCase: GetPlaylistTracksUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val playlistId: Long = checkNotNull(savedStateHandle["playlistId"])

    private val _playlistTracks = MutableStateFlow<List<AudioTrack>>(emptyList())
    val playlistTracks: StateFlow<List<AudioTrack>> = _playlistTracks.asStateFlow()

    init {
        viewModelScope.launch {
            getPlaylistTracksUseCase(playlistId).collect { tracks ->
                _playlistTracks.value = tracks
            }
        }
    }
}
