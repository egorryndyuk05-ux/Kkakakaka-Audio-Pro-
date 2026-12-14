
package com.kakakaka.audiopro

import android.content.Context
import android.media.MediaPlayer
import android.media.audiofx.Equalizer
import android.media.audiofx.BassBoost
import android.media.audiofx.Virtualizer
import android.media.audiofx.PresetReverb
import android.net.Uri

class AudioEngine(private val context: Context) {

    private val players = mutableListOf<MediaPlayer>()

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var reverb: PresetReverb? = null

    fun initialize(audioSessionId: Int) {
        releaseEffects()

        try {
            equalizer = Equalizer(0, audioSessionId).apply {
                enabled = true
            }

            bassBoost = BassBoost(0, audioSessionId).apply {
                enabled = true
            }

            virtualizer = Virtualizer(0, audioSessionId).apply {
                enabled = true
            }

            reverb = PresetReverb(0, audioSessionId).apply {
                enabled = true
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setBass(value: Int) {
        try {
            bassBoost?.setStrength(value.coerceIn(0, 1000).toShort())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setVirtualizer(value: Int) {
        try {
            virtualizer?.setStrength(value.coerceIn(0, 1000).toShort())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setEqualizerBand(band: Short, value: Int) {
        try {
            equalizer?.let {
                val range = it.bandLevelRange
                val level = value.coerceIn(
                    range[0].toInt(),
                    range[1].toInt()
                )
                it.setBandLevel(band, level.toShort())
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playTrack(uri: Uri) {
        try {
            val player = MediaPlayer()

            player.setDataSource(context, uri)

            player.setOnPreparedListener {
                initialize(it.audioSessionId)
                it.start()
            }

            player.setOnCompletionListener {
                players.remove(it)
                it.release()
            }

            player.setOnErrorListener { mp, _, _ ->
                players.remove(mp)
                mp.release()
                true
            }

            players.add(player)
            player.prepareAsync()

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun pauseAll() {
        players.forEach {
            if (it.isPlaying) it.pause()
        }
    }

    fun resumeAll() {
        players.forEach {
            if (!it.isPlaying) it.start()
        }
    }

    fun stopAll() {
        players.forEach {
            try {
                it.stop()
                it.release()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        players.clear()
    }

    private fun releaseEffects() {
        equalizer?.release()
        bassBoost?.release()
        virtualizer?.release()
        reverb?.release()

        equalizer = null
        bassBoost = null
        virtualizer = null
        reverb = null
    }

    fun release() {
        stopAll()
        releaseEffects()
    }
}
