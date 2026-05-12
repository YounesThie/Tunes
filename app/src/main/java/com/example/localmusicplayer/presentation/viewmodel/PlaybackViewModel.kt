package com.example.localmusicplayer.presentation.viewmodel

import android.content.ComponentName
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.localmusicplayer.data.service.PlaybackService
import com.example.localmusicplayer.domain.model.AudioTrack
import com.example.localmusicplayer.data.source.local.entity.PlaylistEntity
import com.example.localmusicplayer.domain.usecase.AddTrackToPlaylistUseCase
import com.example.localmusicplayer.domain.usecase.CreatePlaylistUseCase
import com.example.localmusicplayer.domain.usecase.GetLocalAudioTracksUseCase
import com.example.localmusicplayer.domain.usecase.GetPlaylistsUseCase
import com.example.localmusicplayer.domain.usecase.ToggleFavoriteUseCase
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaybackViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getLocalAudioTracksUseCase: GetLocalAudioTracksUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val getPlaylistsUseCase: GetPlaylistsUseCase,
    private val createPlaylistUseCase: CreatePlaylistUseCase,
    private val addTrackToPlaylistUseCase: AddTrackToPlaylistUseCase
) : ViewModel() {

    private var controllerFuture: ListenableFuture<MediaController>? = null
    var mediaController: MediaController? = null
        private set

    private val _uiState = MutableStateFlow(PlaybackUiState())
    val uiState: StateFlow<PlaybackUiState> = _uiState.asStateFlow()

    init {
        initializeController()
        loadTracks()
    }

    private fun initializeController() {
        val sessionToken = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        controllerFuture = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture?.addListener(
            {
                mediaController = controllerFuture?.get()
                setupControllerListener()
                updateProgress()
            },
            MoreExecutors.directExecutor()
        )
    }

    private fun setupControllerListener() {
        mediaController?.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _uiState.value = _uiState.value.copy(isPlaying = isPlaying)
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val currentTrack = _uiState.value.tracks.find { it.uri.toString() == mediaItem?.mediaId }
                _uiState.value = _uiState.value.copy(currentTrack = currentTrack)
            }
        })
    }

    private fun loadTracks() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            getLocalAudioTracksUseCase().collect { tracks ->
                _uiState.value = _uiState.value.copy(
                    tracks = tracks,
                    isLoading = false
                )
                if (tracks.isNotEmpty() && _uiState.value.currentTrack == null) {
                    _uiState.value = _uiState.value.copy(currentTrack = tracks.first())
                }
            }
        }
        viewModelScope.launch {
            getPlaylistsUseCase().collect { playlists ->
                _uiState.value = _uiState.value.copy(playlists = playlists)
            }
        }
    }

    private fun updateProgress() {
        viewModelScope.launch {
            while (true) {
                mediaController?.let { controller ->
                    if (controller.isPlaying) {
                        _uiState.value = _uiState.value.copy(
                            currentPosition = controller.currentPosition,
                            duration = controller.duration.coerceAtLeast(0)
                        )
                    }
                }
                delay(1000)
            }
        }
    }

    fun playTrack(track: AudioTrack) {
        mediaController?.let { controller ->
            val index = _uiState.value.tracks.indexOf(track)
            if (index != -1) {
                if (controller.mediaItemCount == 0) {
                     val mediaItems = _uiState.value.tracks.map { t ->
                        MediaItem.Builder()
                            .setMediaId(t.uri.toString())
                            .setUri(t.uri)
                            .build()
                     }
                     controller.setMediaItems(mediaItems)
                }
                controller.seekTo(index, 0)
                controller.prepare()
                controller.play()
            }
        }
    }

    fun togglePlayPause() {
        mediaController?.let { controller ->
            if (controller.isPlaying) {
                controller.pause()
            } else {
                if (controller.mediaItemCount == 0 && _uiState.value.tracks.isNotEmpty()) {
                    playTrack(_uiState.value.currentTrack ?: _uiState.value.tracks.first())
                } else {
                    controller.play()
                }
            }
        }
    }

    fun seekTo(positionMs: Long) {
        mediaController?.seekTo(positionMs)
        _uiState.value = _uiState.value.copy(currentPosition = positionMs)
    }

    fun toggleFavorite(track: AudioTrack) {
        viewModelScope.launch {
            toggleFavoriteUseCase(track.id, !track.isFavorite)
        }
    }

    fun createPlaylist(name: String) {
        viewModelScope.launch {
            createPlaylistUseCase(name)
        }
    }

    fun addTrackToPlaylist(playlistId: Long, trackId: Long) {
        viewModelScope.launch {
            addTrackToPlaylistUseCase(playlistId, trackId)
        }
    }

    override fun onCleared() {
        super.onCleared()
        controllerFuture?.let { MediaController.releaseFuture(it) }
    }
}

data class PlaybackUiState(
    val tracks: List<AudioTrack> = emptyList(),
    val playlists: List<PlaylistEntity> = emptyList(),
    val currentTrack: AudioTrack? = null,
    val isPlaying: Boolean = false,
    val currentPosition: Long = 0,
    val duration: Long = 0,
    val isLoading: Boolean = false
)
