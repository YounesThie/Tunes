package com.example.localmusicplayer.domain.usecase

import com.example.localmusicplayer.data.source.local.dao.PlaylistDao
import com.example.localmusicplayer.domain.model.AudioTrack
import com.example.localmusicplayer.domain.repository.AudioRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class GetPlaylistTracksUseCase @Inject constructor(
    private val playlistDao: PlaylistDao,
    private val audioRepository: AudioRepository
) {
    operator fun invoke(playlistId: Long): Flow<List<AudioTrack>> {
        return combine(
            playlistDao.getTracksForPlaylist(playlistId),
            audioRepository.getLocalAudioTracks()
        ) { trackIds, allTracks ->
            val trackMap = allTracks.associateBy { it.id }
            trackIds.mapNotNull { id -> trackMap[id] }
        }
    }
}
