package com.example.localmusicplayer.domain.usecase

import com.example.localmusicplayer.domain.repository.AudioRepository
import javax.inject.Inject

class ToggleFavoriteUseCase @Inject constructor(
    private val repository: AudioRepository
) {
    suspend operator fun invoke(trackId: Long, isFavorite: Boolean) {
        repository.toggleFavorite(trackId, isFavorite)
    }
}
