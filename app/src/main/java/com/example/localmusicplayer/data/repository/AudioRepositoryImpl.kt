package com.example.localmusicplayer.data.repository

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import com.example.localmusicplayer.data.source.local.dao.FavoriteDao
import com.example.localmusicplayer.data.source.local.dao.PlaylistDao
import com.example.localmusicplayer.data.source.local.entity.FavoriteEntity
import com.example.localmusicplayer.domain.model.AudioTrack
import com.example.localmusicplayer.domain.repository.AudioRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class AudioRepositoryImpl @Inject constructor(
    private val context: Context,
    private val favoriteDao: FavoriteDao,
    private val playlistDao: PlaylistDao
) : AudioRepository {

    override fun getLocalAudioTracks(): Flow<List<AudioTrack>> {
        val mediaStoreFlow = flow {
            val tracks = mutableListOf<AudioTrack>()
            val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DATE_ADDED
        )

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"

        context.contentResolver.query(
            collection,
            projection,
            selection,
            null,
            sortOrder
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val dateAddedColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val title = cursor.getString(titleColumn) ?: "Unknown Title"
                val artist = cursor.getString(artistColumn) ?: "Unknown Artist"
                val album = cursor.getString(albumColumn) ?: "Unknown Album"
                val duration = cursor.getLong(durationColumn)
                val albumId = cursor.getLong(albumIdColumn)
                val dateAdded = cursor.getLong(dateAddedColumn)

                val contentUri: Uri = ContentUris.withAppendedId(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    id
                )

                val albumArtUri = Uri.parse("content://media/external/audio/albumart")
                val artUri = ContentUris.withAppendedId(albumArtUri, albumId)

                tracks.add(
                    AudioTrack(
                        id = id,
                        title = title,
                        artist = artist,
                        album = album,
                        duration = duration,
                        uri = contentUri,
                        albumArtUri = artUri,
                        dateAdded = dateAdded
                    )
                )
            }
        }

        emit(tracks.toList())
        }

        return mediaStoreFlow.combine(favoriteDao.getAllFavorites()) { tracks, favorites ->
            val favoriteIds = favorites.map { it.trackId }.toSet()
            tracks.map { track ->
                track.copy(isFavorite = favoriteIds.contains(track.id))
            }
        }.flowOn(Dispatchers.IO)
    }

    override suspend fun toggleFavorite(trackId: Long, isFavorite: Boolean) {
        if (isFavorite) {
            favoriteDao.addFavorite(FavoriteEntity(trackId))
        } else {
            favoriteDao.removeFavorite(trackId)
        }
    }
}
