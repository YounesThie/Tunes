package com.example.localmusicplayer.presentation.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import com.example.localmusicplayer.R
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.palette.graphics.Palette
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.localmusicplayer.domain.model.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun GlassmorphicPlayer(
    track: AudioTrack?,
    isPlaying: Boolean,
    progress: Float,
    onPlayPauseClick: () -> Unit,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var dominantColor by remember { mutableStateOf(Color.DarkGray) }
    var secondaryColor by remember { mutableStateOf(Color.Gray) }

    val animatedDominantColor by animateColorAsState(
        targetValue = dominantColor,
        animationSpec = tween(durationMillis = 1000), label = "dominantColor"
    )

    LaunchedEffect(track?.albumArtUri) {
        track?.albumArtUri?.let { uri ->
            val bitmap = loadBitmap(context, uri)
            bitmap?.let {
                val palette = Palette.from(it).generate()
                dominantColor = Color(palette.getDominantColor(android.graphics.Color.DKGRAY))
                secondaryColor = Color(palette.getMutedColor(android.graphics.Color.GRAY))
            } ?: run {
                dominantColor = Color.DarkGray
                secondaryColor = Color.Gray
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Blurred background image
        Image(
            painter = rememberAsyncImagePainter(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(track?.albumArtUri)
                    .crossfade(true)
                    .build()
            ),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .blur(radius = 100.dp, edgeTreatment = androidx.compose.ui.draw.BlurredEdgeTreatment.Unbounded)
                .background(animatedDominantColor.copy(alpha = 0.5f)),
            contentScale = ContentScale.Crop
        )

        // Glassmorphic Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Album Art
            val albumArtScale by animateFloatAsState(
                targetValue = if (isPlaying) 1.0f else 0.85f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow), label = "albumArtScale"
            )

            Image(
                painter = rememberAsyncImagePainter(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(track?.albumArtUri)
                        .crossfade(true)
                        .build()
                ),
                contentDescription = "Album Art",
                modifier = Modifier
                    .size(300.dp)
                    .graphicsLayer(
                        scaleX = albumArtScale,
                        scaleY = albumArtScale
                    )
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color.White.copy(alpha = 0.1f)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Track Info
            Text(
                text = track?.title ?: "No Track Selected",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Text(
                text = track?.artist ?: "Unknown Artist",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Progress Bar
            Slider(
                value = progress,
                onValueChange = onSeek,
                modifier = Modifier.fillMaxWidth(),
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = Color.White,
                    inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                )
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { /* TODO */ }) {
                    Icon(Icons.Filled.SkipPrevious, contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(48.dp))
                }

                // Play/Pause button with morphing effect
                val buttonShape by animateDpAsState(
                    targetValue = if (isPlaying) 24.dp else 40.dp,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium
                    ), label = "buttonShape"
                )

                @androidx.compose.animation.graphics.ExperimentalAnimationGraphicsApi
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(buttonShape))
                        .background(Color.White.copy(alpha = 0.2f))
                        .clickable { onPlayPauseClick() },
                    contentAlignment = Alignment.Center
                ) {
                    val playToPausePainter = androidx.compose.animation.graphics.res.rememberAnimatedVectorPainter(
                        androidx.compose.animation.graphics.res.animatedVectorResource(R.drawable.avd_play_to_pause),
                        atEnd = isPlaying
                    )
                    val pauseToPlayPainter = androidx.compose.animation.graphics.res.rememberAnimatedVectorPainter(
                        androidx.compose.animation.graphics.res.animatedVectorResource(R.drawable.avd_pause_to_play),
                        atEnd = !isPlaying
                    )
                    Icon(
                        painter = if (isPlaying) playToPausePainter else pauseToPlayPainter,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                }

                IconButton(onClick = { /* TODO */ }) {
                    Icon(Icons.Filled.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(48.dp))
                }
            }
        }
    }
}

suspend fun loadBitmap(context: Context, uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
    return@withContext try {
        MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
    } catch (e: Exception) {
        null
    }
}
