package com.example.localmusicplayer.domain.repository

import com.example.localmusicplayer.domain.model.AudioTrack
import kotlinx.coroutines.flow.Flow

interface AudioRepository {
    fun getLocalAudioTracks(): Flow<List<AudioTrack>>

    suspend fun toggleFavorite(trackId: Long, isFavorite: Boolean)
}
