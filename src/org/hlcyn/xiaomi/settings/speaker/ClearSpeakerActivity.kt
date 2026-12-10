/*
 * Copyright (C) 2020 The LineageOS Project
 * Copyright (C) 2026 Halcyon Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.speaker

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
import org.hlcyn.settings.ui.HalcyonFooterInfo
import org.hlcyn.settings.ui.HalcyonMainSwitch
import org.hlcyn.settings.ui.HalcyonSettingsScaffold
import org.hlcyn.xiaomi.settings.R
import org.hlcyn.xiaomi.settings.ui.BaseSettingsActivity

private const val CLEAR_SPEAKER_DURATION_SECONDS = 30

class ClearSpeakerActivity : BaseSettingsActivity() {
    @Composable
    override fun Content() {
        ClearSpeakerScreen(onNavigateBack = { finish() })
    }
}

@Composable
fun ClearSpeakerScreen(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isPlaying by remember { mutableStateOf(false) }
    var remainingSeconds by remember { mutableIntStateOf(0) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    fun stopPlaying() {
        mediaPlayer?.run {
            try {
                if (this.isPlaying) stop()
                release()
            } catch (_: IllegalStateException) {}
        }
        mediaPlayer = null
        isPlaying = false
        remainingSeconds = 0
    }

    fun startPlaying() {
        stopPlaying()
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        audioManager?.let {
            val maxVol = it.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            it.setStreamVolume(AudioManager.STREAM_MUSIC, maxVol, 0)
        }
        try {
            val afd = context.resources.openRawResourceFd(R.raw.clear_speaker_sound)
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build(),
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                isLooping = true
                prepare()
                start()
            }
            mediaPlayer = player
            remainingSeconds = CLEAR_SPEAKER_DURATION_SECONDS
            isPlaying = true
        } catch (e: Exception) {
            Log.e("ClearSpeaker", "Failed to play clear speaker audio", e)
            stopPlaying()
        }
    }

    LaunchedEffect(isPlaying) {
        if (!isPlaying) return@LaunchedEffect
        for (remaining in CLEAR_SPEAKER_DURATION_SECONDS downTo 1) {
            remainingSeconds = remaining
            delay(1_000L)
        }
        stopPlaying()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                stopPlaying()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            stopPlaying()
        }
    }

    HalcyonSettingsScaffold(
        title = stringResource(R.string.clear_speaker_title),
        onNavigateBack = onNavigateBack,
    ) {
        HalcyonMainSwitch(
            title = stringResource(R.string.clear_speaker_enable_title),
            summary = stringResource(R.string.clear_speaker_summary),
            checked = isPlaying,
            onCheckedChange = { checked ->
                if (checked) startPlaying() else stopPlaying()
            },
        )

        if (isPlaying) {
            val progress = remainingSeconds.toFloat() / CLEAR_SPEAKER_DURATION_SECONDS
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.clear_speaker_progress, remainingSeconds),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        HalcyonFooterInfo(text = stringResource(R.string.clear_speaker_footer))
    }
}
