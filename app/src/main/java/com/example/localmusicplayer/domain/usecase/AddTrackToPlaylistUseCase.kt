package com.example.localmusicplayer.domain.usecase

import com.example.localmusicplayer.data.source.local.dao.PlaylistDao
import com.example.localmusicplayer.data.source.local.entity.PlaylistTrackCrossReference
import javax.inject.Inject

class AddTrackToPlaylistUseCase @Inject constructor(
    private val playlistDao: PlaylistDao
) {
    suspend operator fun invoke(playlistId: Long, trackId: Long) {
        playlistDao.addTrackToPlaylist(PlaylistTrackCrossReference(playlistId, trackId))
    }
}
