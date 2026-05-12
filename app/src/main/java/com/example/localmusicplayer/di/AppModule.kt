package com.example.localmusicplayer.di

import android.content.Context
import androidx.room.Room
import com.example.localmusicplayer.data.repository.AudioRepositoryImpl
import com.example.localmusicplayer.data.source.local.MusicDatabase
import com.example.localmusicplayer.data.source.local.dao.FavoriteDao
import com.example.localmusicplayer.data.source.local.dao.PlaylistDao
import com.example.localmusicplayer.domain.repository.AudioRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideMusicDatabase(@ApplicationContext context: Context): MusicDatabase {
        return Room.databaseBuilder(
            context,
            MusicDatabase::class.java,
            MusicDatabase.DATABASE_NAME
        ).build()
    }

    @Provides
    @Singleton
    fun provideFavoriteDao(db: MusicDatabase): FavoriteDao {
        return db.favoriteDao
    }

    @Provides
    @Singleton
    fun providePlaylistDao(db: MusicDatabase): PlaylistDao {
        return db.playlistDao
    }

    @Provides
    @Singleton
    fun provideAudioRepository(
        @ApplicationContext context: Context,
        favoriteDao: FavoriteDao,
        playlistDao: PlaylistDao
    ): AudioRepository {
        return AudioRepositoryImpl(context, favoriteDao, playlistDao)
    }
}
