package com.example.localmusicplayer.data.source.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.localmusicplayer.data.source.local.dao.FavoriteDao
import com.example.localmusicplayer.data.source.local.dao.PlaylistDao
import com.example.localmusicplayer.data.source.local.entity.FavoriteEntity
import com.example.localmusicplayer.data.source.local.entity.PlaylistEntity
import com.example.localmusicplayer.data.source.local.entity.PlaylistTrackCrossReference

@Database(
    entities = [
        FavoriteEntity::class,
        PlaylistEntity::class,
        PlaylistTrackCrossReference::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MusicDatabase : RoomDatabase() {
    abstract val favoriteDao: FavoriteDao
    abstract val playlistDao: PlaylistDao

    companion object {
        const val DATABASE_NAME = "music_db"
    }
}
