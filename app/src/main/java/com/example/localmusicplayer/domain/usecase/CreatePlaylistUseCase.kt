package com.example.localmusicplayer.domain.usecase

import com.example.localmusicplayer.data.source.local.dao.PlaylistDao
import com.example.localmusicplayer.data.source.local.entity.PlaylistEntity
import javax.inject.Inject

class CreatePlaylistUseCase @Inject constructor(
    private val playlistDao: PlaylistDao
) {
    suspend operator fun invoke(name: String) {
        playlistDao.insertPlaylist(PlaylistEntity(name = name))
    }
}
