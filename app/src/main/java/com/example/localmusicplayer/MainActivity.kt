package com.example.localmusicplayer

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import android.net.Uri
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.localmusicplayer.presentation.ui.CollectionDetailScreen
import com.example.localmusicplayer.presentation.ui.LibraryScreen
import com.example.localmusicplayer.presentation.ui.PlaylistDetailScreen
import com.example.localmusicplayer.presentation.ui.components.GlassmorphicPlayer
import com.example.localmusicplayer.presentation.ui.components.MiniPlayer
import com.example.localmusicplayer.presentation.ui.theme.LocalMusicPlayerTheme
import com.example.localmusicplayer.presentation.viewmodel.PlaybackViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: PlaybackViewModel by viewModels()

    private val requestPermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // Handle permission results
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        checkPermissions()

        setContent {
            LocalMusicPlayerTheme {
                val uiState by viewModel.uiState.collectAsState()
                val progress = if (uiState.duration > 0) {
                    uiState.currentPosition.toFloat() / uiState.duration.toFloat()
                } else {
                    0f
                }

                val bottomSheetState = rememberStandardBottomSheetState(
                    initialValue = SheetValue.Hidden,
                    skipHiddenState = false
                )
                val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = bottomSheetState)
                val coroutineScope = rememberCoroutineScope()

                BottomSheetScaffold(
                    scaffoldState = scaffoldState,
                    sheetContent = {
                        Box(modifier = Modifier.fillMaxHeight(0.95f)) {
                            GlassmorphicPlayer(
                                track = uiState.currentTrack,
                                isPlaying = uiState.isPlaying,
                                progress = progress,
                                onPlayPauseClick = { viewModel.togglePlayPause() },
                                onSeek = { seekProgress ->
                                    val seekPosition = (seekProgress * uiState.duration).toLong()
                                    viewModel.seekTo(seekPosition)
                                }
                            )
                        }
                    },
                    sheetPeekHeight = 0.dp,
                    sheetContainerColor = Color.Transparent,
                    containerColor = MaterialTheme.colorScheme.background
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                        val navController = rememberNavController()

                        NavHost(navController = navController, startDestination = "library") {
                            composable("library") {
                                LibraryScreen(
                                    tracks = uiState.tracks,
                                    playlists = uiState.playlists,
                                    onTrackClick = { track ->
                                        viewModel.playTrack(track)
                                        coroutineScope.launch { scaffoldState.bottomSheetState.expand() }
                                    },
                                    onToggleFavorite = { track ->
                                        viewModel.toggleFavorite(track)
                                    },
                                    onAddToPlaylist = { track, playlist ->
                                        viewModel.addTrackToPlaylist(playlist.id, track.id)
                                    },
                                    onCreatePlaylist = { name ->
                                        viewModel.createPlaylist(name)
                                    },
                                    onPlaylistClick = { playlist ->
                                        navController.navigate("playlist/${playlist.id}/${playlist.name}")
                                    },
                                    onAlbumClick = { album ->
                                        navController.navigate("album/${Uri.encode(album)}")
                                    },
                                    onArtistClick = { artist ->
                                        navController.navigate("artist/${Uri.encode(artist)}")
                                    }
                                )
                            }
                            composable(
                                route = "album/{albumName}",
                                arguments = listOf(navArgument("albumName") { type = NavType.StringType })
                            ) { backStackEntry ->
                                val albumName = Uri.decode(backStackEntry.arguments?.getString("albumName") ?: "")
                                val filteredTracks = uiState.tracks.filter { it.album == albumName }
                                CollectionDetailScreen(
                                    title = albumName,
                                    tracks = filteredTracks,
                                    onBack = { navController.popBackStack() },
                                    onTrackClick = { track ->
                                        viewModel.playTrack(track)
                                        coroutineScope.launch { scaffoldState.bottomSheetState.expand() }
                                    },
                                    onToggleFavorite = { track ->
                                        viewModel.toggleFavorite(track)
                                    }
                                )
                            }
                            composable(
                                route = "artist/{artistName}",
                                arguments = listOf(navArgument("artistName") { type = NavType.StringType })
                            ) { backStackEntry ->
                                val artistName = Uri.decode(backStackEntry.arguments?.getString("artistName") ?: "")
                                val filteredTracks = uiState.tracks.filter { it.artist == artistName }
                                CollectionDetailScreen(
                                    title = artistName,
                                    tracks = filteredTracks,
                                    onBack = { navController.popBackStack() },
                                    onTrackClick = { track ->
                                        viewModel.playTrack(track)
                                        coroutineScope.launch { scaffoldState.bottomSheetState.expand() }
                                    },
                                    onToggleFavorite = { track ->
                                        viewModel.toggleFavorite(track)
                                    }
                                )
                            }
                            composable(
                                route = "playlist/{playlistId}/{playlistName}",
                                arguments = listOf(
                                    navArgument("playlistId") { type = NavType.LongType },
                                    navArgument("playlistName") { type = NavType.StringType }
                                )
                            ) { backStackEntry ->
                                val playlistName = backStackEntry.arguments?.getString("playlistName") ?: ""
                                PlaylistDetailScreen(
                                    playlistName = playlistName,
                                    onBack = { navController.popBackStack() },
                                    onTrackClick = { track ->
                                        viewModel.playTrack(track)
                                        coroutineScope.launch { scaffoldState.bottomSheetState.expand() }
                                    },
                                    onToggleFavorite = { track ->
                                        viewModel.toggleFavorite(track)
                                    }
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = uiState.currentTrack != null && bottomSheetState.targetValue == SheetValue.Hidden,
                            enter = fadeIn(),
                            exit = fadeOut(),
                            modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
                        ) {
                            MiniPlayer(
                                track = uiState.currentTrack,
                                isPlaying = uiState.isPlaying,
                                progress = progress,
                                onPlayPauseClick = { viewModel.togglePlayPause() },
                                modifier = Modifier.clickable {
                                    coroutineScope.launch { scaffoldState.bottomSheetState.expand() }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun checkPermissions() {
        val permissions = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.READ_MEDIA_AUDIO)
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }

        val permissionsToRequest = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (permissionsToRequest.isNotEmpty()) {
            requestPermissionsLauncher.launch(permissionsToRequest.toTypedArray())
        }
    }
}
