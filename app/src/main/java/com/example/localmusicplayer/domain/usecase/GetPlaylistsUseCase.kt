package com.example.localmusicplayer.domain.usecase

import com.example.localmusicplayer.data.source.local.dao.PlaylistDao
import com.example.localmusicplayer.data.source.local.entity.PlaylistEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPlaylistsUseCase @Inject constructor(
    private val playlistDao: PlaylistDao
) {
    operator fun invoke(): Flow<List<PlaylistEntity>> {
        return playlistDao.getAllPlaylists()
    }
}
