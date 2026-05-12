package com.example.localmusicplayer.domain.usecase

import com.example.localmusicplayer.domain.model.AudioTrack
import com.example.localmusicplayer.domain.repository.AudioRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetLocalAudioTracksUseCase @Inject constructor(
    private val repository: AudioRepository
) {
    operator fun invoke(): Flow<List<AudioTrack>> {
        return repository.getLocalAudioTracks()
    }
}
