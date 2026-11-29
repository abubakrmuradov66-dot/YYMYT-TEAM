package com.example.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * High-performance Audio & Voice Announcer Service for Taekwondo WT Club (YMYT CLUB).
 * Features:
 * - Confident, deep, authoritative male coach voice (TTS with automatic male voice picker & deep resonance pitch).
 * - Modern Olympic sports acoustic sound synthesis (Harmonic ring bell, stadium gong, crisp countdown, victory fanfare).
 */
object TaekwondoAudioService {
    private const val TAG = "TaekwondoAudioService"
    private const val SAMPLE_RATE = 44100

    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private val mainHandler = Handler(Looper.getMainLooper())
    private val audioScope = CoroutineScope(Dispatchers.Default)

    var isSoundEffectsEnabled: Boolean = true
    var isVoiceAnnouncementsEnabled: Boolean = true

    // Voice tone customization (Default: Deep, resonant masculine coach voice)
    var coachPitch: Float = 0.88f // Deep masculine authoritative timbre
    var coachSpeechRate: Float = 0.98f // Clear, crisp, energetic tempo

    private var bestRussianMaleVoice: Voice? = null
    private var bestKoreanMaleVoice: Voice? = null

    fun initialize(context: Context) {
        if (tts == null) {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    isTtsReady = true
                    configureVoices()
                    Log.i(TAG, "TTS initialized successfully with male coach voice profile")
                } else {
                    Log.e(TAG, "Failed to initialize TextToSpeech (status: $status)")
                }
            }
        }
    }

    private fun configureVoices() {
        val currentTts = tts ?: return
        try {
            val voices = currentTts.voices
            if (voices != null && voices.isNotEmpty()) {
                // Find highest quality male Russian voice
                bestRussianMaleVoice = voices.firstOrNull { voice ->
                    val isRu = voice.locale.language == "ru"
                    val isMale = voice.name.contains("male", ignoreCase = true) ||
                            voice.name.contains("ru-ru-x-ruf", ignoreCase = true) ||
                            voice.name.contains("ru-ru-x-rud", ignoreCase = true) ||
                            voice.name.contains("ru-ru-x-dfc", ignoreCase = true)
                    isRu && isMale && !voice.isNetworkConnectionRequired
                } ?: voices.firstOrNull { it.locale.language == "ru" && !it.isNetworkConnectionRequired }
                  ?: voices.firstOrNull { it.locale.language == "ru" }

                // Find highest quality male Korean voice
                bestKoreanMaleVoice = voices.firstOrNull { voice ->
                    val isKo = voice.locale.language == "ko"
                    val isMale = voice.name.contains("male", ignoreCase = true) ||
                            voice.name.contains("ko-kr-x-ism", ignoreCase = true) ||
                            voice.name.contains("ko-kr-x-koc", ignoreCase = true) ||
                            voice.name.contains("ko-kr-x-kod", ignoreCase = true)
                    isKo && isMale
                } ?: voices.firstOrNull { it.locale.language == "ko" }
            }

            currentTts.setPitch(coachPitch)
            currentTts.setSpeechRate(coachSpeechRate)
        } catch (e: Throwable) {
            Log.w(TAG, "Voice configuration exception: ${e.message}")
        }
    }

    /**
     * Speaks the Korean homework praise requested by user:
     * "오늘 모든 과제를 완료했습니다! 정말 잘했어요! 수고하셨습니다!"
     * followed by Russian voice: "Вы молодцы! Сегодня вы выполнили все задания!"
     */
    fun speakHomeworkPraise() {
        if (!isVoiceAnnouncementsEnabled) return

        // 1. Play celebration fanfare chime
        playCelebrationChime()

        // 2. Speak Korean praise in commanding, warm male voice, then Russian coach voice
        mainHandler.postDelayed({
            speakKorean(
                text = "오늘 모든 과제를 완료했습니다! 정말 잘했어요! 수고하셨습니다!",
                onComplete = {
                    mainHandler.postDelayed({
                        speakRussian("Отличная работа! Сегодня все задания выполнены на отлично! Молодцы!")
                    }, 400L)
                }
            )
        }, 700L)
    }

    fun speakKorean(text: String, onComplete: (() -> Unit)? = null) {
        if (!isVoiceAnnouncementsEnabled || tts == null || !isTtsReady) {
            onComplete?.invoke()
            return
        }

        try {
            val currentTts = tts ?: return
            currentTts.setPitch(coachPitch)
            currentTts.setSpeechRate(coachSpeechRate)

            if (bestKoreanMaleVoice != null) {
                try {
                    currentTts.voice = bestKoreanMaleVoice
                } catch (_: Exception) {
                    currentTts.language = Locale.KOREAN
                }
            } else {
                currentTts.language = Locale.KOREAN
            }

            val utteranceId = "korean_${System.currentTimeMillis()}"

            if (onComplete != null) {
                currentTts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(id: String?) {
                        if (id == utteranceId) {
                            mainHandler.post { onComplete() }
                        }
                    }
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        mainHandler.post { onComplete() }
                    }
                })
            }

            currentTts.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        } catch (e: Throwable) {
            Log.e(TAG, "Error speaking Korean text", e)
            onComplete?.invoke()
        }
    }

    fun speakRussian(text: String, onComplete: (() -> Unit)? = null) {
        if (!isVoiceAnnouncementsEnabled || tts == null || !isTtsReady) {
            onComplete?.invoke()
            return
        }

        try {
            val currentTts = tts ?: return
            currentTts.setPitch(coachPitch)
            currentTts.setSpeechRate(coachSpeechRate)

            if (bestRussianMaleVoice != null) {
                try {
                    currentTts.voice = bestRussianMaleVoice
                } catch (_: Exception) {
                    currentTts.language = Locale("ru", "RU")
                }
            } else {
                currentTts.language = Locale("ru", "RU")
            }

            val utteranceId = "russian_${System.currentTimeMillis()}"

            if (onComplete != null) {
                currentTts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(id: String?) {
                        if (id == utteranceId) {
                            mainHandler.post { onComplete() }
                        }
                    }
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        mainHandler.post { onComplete() }
                    }
                })
            }

            currentTts.speak(text, TextToSpeech.QUEUE_ADD, null, utteranceId)
        } catch (e: Throwable) {
            Log.e(TAG, "Error speaking Russian text", e)
            onComplete?.invoke()
        }
    }

    // =========================================================================
    // MODERN PROCEDURAL ACOUSTIC SOUND SYNTHESIZER (Olympic Sports & Martial Arts)
    // =========================================================================

    /**
     * Plays a high-impact Olympic Boxing / Taekwondo ring bell (rich metallic resonance with sub-bass).
     */
    fun playRoundStart() {
        if (!isSoundEffectsEnabled) return
        audioScope.launch {
            synthesizeRingBell()
        }
        mainHandler.postDelayed({
            speakKorean("시작!") // Sijak! (Commanding start)
        }, 400L)
    }

    /**
     * Modern crisp stadium countdown tick (1-2-3 sec warning).
     */
    fun playCountdownTick() {
        if (!isSoundEffectsEnabled) return
        audioScope.launch {
            synthesizeWoodBlockTick()
        }
    }

    /**
     * Powerful end-of-round double gong buzzer.
     */
    fun playRoundEnd() {
        if (!isSoundEffectsEnabled) return
        audioScope.launch {
            synthesizeDoubleGong()
        }
        mainHandler.postDelayed({
            speakKorean("그만!") // Geuman! (Stop command)
        }, 450L)
    }

    /**
     * Modern electronic point chime for Blue Corner (Chung).
     */
    fun playPointChung() {
        if (!isSoundEffectsEnabled) return
        audioScope.launch {
            synthesizeChimeChord(baseFreq = 587.33f, secondFreq = 880.0f) // D5 + A5 clean high chime
        }
    }

    /**
     * Modern electronic point chime for Red Corner (Hong).
     */
    fun playPointHong() {
        if (!isSoundEffectsEnabled) return
        audioScope.launch {
            synthesizeChimeChord(baseFreq = 659.25f, secondFreq = 987.77f) // E5 + B5 sharp punch chime
        }
    }

    /**
     * Low warning Gamjeom penalty strike.
     */
    fun playPenaltyGamjeom() {
        if (!isSoundEffectsEnabled) return
        audioScope.launch {
            synthesizePenaltyAlert()
        }
        mainHandler.postDelayed({
            speakKorean("감점!") // Gamjeom!
        }, 300L)
    }

    /**
     * Harmonic Victory / Celebration Fanfare (Chords of E Major).
     */
    fun playCelebrationChime() {
        if (!isSoundEffectsEnabled) return
        audioScope.launch {
            synthesizeVictoryFanfare()
        }
    }

    /**
     * Alias for celebration chime
     */
    fun playVictoryChime() {
        playCelebrationChime()
    }

    /**
     * Alias for round start ring bell
     */
    fun playRingBell() {
        playRoundStart()
    }

    /**
     * Ultra-short soft tactile click for UI buttons.
     */
    fun playClickSound() {
        if (!isSoundEffectsEnabled) return
        audioScope.launch {
            synthesizeTactilePop()
        }
    }

    /**
     * Crisp martial arts strike / punch click sound.
     */
    fun playPunchSound() {
        if (!isSoundEffectsEnabled) return
        audioScope.launch {
            synthesizeTactilePop()
        }
    }

    fun playStrikeSound() {
        playPunchSound()
    }

    // --- PCM Audio Synthesis Implementations ---

    private fun playPcmBuffer(samples: ShortArray) {
        try {
            val minBufferSize = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val bufferSize = maxOf(samples.size * 2, minBufferSize)

            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val audioFormat = AudioFormat.Builder()
                .setSampleRate(SAMPLE_RATE)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .build()

            val track = AudioTrack(
                audioAttributes,
                audioFormat,
                bufferSize,
                AudioTrack.MODE_STATIC,
                AudioManager.AUDIO_SESSION_ID_GENERATE
            )

            track.write(samples, 0, samples.size)
            track.play()

            // Release track after playback completes
            val durationMs = (samples.size * 1000L) / SAMPLE_RATE + 100L
            mainHandler.postDelayed({
                try {
                    track.stop()
                    track.release()
                } catch (_: Exception) {}
            }, durationMs)
        } catch (e: Throwable) {
            Log.w(TAG, "playPcmBuffer failed: ${e.message}")
        }
    }

    /**
     * Synthesizes a real Olympic Boxing / WT Ring Bell (Harmonics at 440Hz, 880Hz, 1320Hz, 2200Hz).
     */
    private fun synthesizeRingBell() {
        val duration = 0.8f
        val numSamples = (SAMPLE_RATE * duration).toInt()
        val samples = ShortArray(numSamples)

        val f0 = 440.0 // Fundamental frequency (A4)
        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-4.5 * t) // Natural acoustic decay envelope

            val val1 = sin(2.0 * PI * f0 * t) * 0.45
            val val2 = sin(2.0 * PI * (f0 * 2.02) * t) * 0.30
            val val3 = sin(2.0 * PI * (f0 * 3.1) * t) * 0.15
            val val4 = sin(2.0 * PI * (f0 * 5.4) * t) * 0.10
            val strike = if (t < 0.008) (1.0 - exp(-t * 800.0)) else 1.0

            val sample = (val1 + val2 + val3 + val4) * env * strike
            samples[i] = (sample.coerceIn(-1.0, 1.0) * 32767).toInt().toShort()
        }
        playPcmBuffer(samples)
    }

    /**
     * Synthesizes a double ring gong for round finish.
     */
    private fun synthesizeDoubleGong() {
        val duration = 1.0f
        val numSamples = (SAMPLE_RATE * duration).toInt()
        val samples = ShortArray(numSamples)

        val f0 = 523.25 // C5
        val strike2Time = 0.22 // Second strike at 220ms

        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            var sample = 0.0

            // First strike
            if (t >= 0.0) {
                val env1 = exp(-6.0 * t)
                val s1 = sin(2.0 * PI * f0 * t) * 0.5 + sin(2.0 * PI * f0 * 2.05 * t) * 0.35 + sin(2.0 * PI * f0 * 3.2 * t) * 0.15
                sample += s1 * env1
            }

            // Second heavier strike
            if (t >= strike2Time) {
                val t2 = t - strike2Time
                val env2 = exp(-4.0 * t2)
                val s2 = sin(2.0 * PI * (f0 * 1.189) * t2) * 0.6 + sin(2.0 * PI * (f0 * 2.38) * t2) * 0.3
                sample += s2 * env2
            }

            samples[i] = (sample.coerceIn(-1.0, 1.0) * 32767).toInt().toShort()
        }
        playPcmBuffer(samples)
    }

    /**
     * Modern acoustic wooden stadium click.
     */
    private fun synthesizeWoodBlockTick() {
        val duration = 0.08f
        val numSamples = (SAMPLE_RATE * duration).toInt()
        val samples = ShortArray(numSamples)

        val f0 = 950.0
        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-45.0 * t)
            val sample = (sin(2.0 * PI * f0 * t) * 0.7 + sin(2.0 * PI * 1850.0 * t) * 0.3) * env
            samples[i] = (sample.coerceIn(-1.0, 1.0) * 32767).toInt().toShort()
        }
        playPcmBuffer(samples)
    }

    /**
     * High-energy scoring chime chord.
     */
    private fun synthesizeChimeChord(baseFreq: Float, secondFreq: Float) {
        val duration = 0.28f
        val numSamples = (SAMPLE_RATE * duration).toInt()
        val samples = ShortArray(numSamples)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-12.0 * t)
            val sample = (sin(2.0 * PI * baseFreq * t) * 0.55 + sin(2.0 * PI * secondFreq * t) * 0.45) * env
            samples[i] = (sample.coerceIn(-1.0, 1.0) * 32767).toInt().toShort()
        }
        playPcmBuffer(samples)
    }

    /**
     * Low warning Gamjeom penalty strike.
     */
    private fun synthesizePenaltyAlert() {
        val duration = 0.45f
        val numSamples = (SAMPLE_RATE * duration).toInt()
        val samples = ShortArray(numSamples)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val currentFreq = 240.0 - (120.0 * (t / duration)) // Downward frequency glide
            val env = exp(-7.0 * t)
            val sample = (sin(2.0 * PI * currentFreq * t) * 0.7 + sin(2.0 * PI * currentFreq * 2.0 * t) * 0.3) * env
            samples[i] = (sample.coerceIn(-1.0, 1.0) * 32767).toInt().toShort()
        }
        playPcmBuffer(samples)
    }

    /**
     * 4-note victory arpeggio (E5 -> G#5 -> B5 -> E6).
     */
    private fun synthesizeVictoryFanfare() {
        val duration = 1.1f
        val numSamples = (SAMPLE_RATE * duration).toInt()
        val samples = ShortArray(numSamples)

        val notes = listOf(
            0.0 to 659.25,   // E5
            0.15 to 830.61,  // G#5
            0.30 to 987.77,  // B5
            0.45 to 1318.51  // E6 (Held longer)
        )

        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            var sample = 0.0

            for ((startTime, freq) in notes) {
                if (t >= startTime) {
                    val dt = t - startTime
                    val decayRate = if (freq > 1200.0) 3.5 else 8.0
                    val env = exp(-decayRate * dt)
                    val tone = sin(2.0 * PI * freq * dt) * 0.45 + sin(2.0 * PI * freq * 2.0 * dt) * 0.2
                    sample += tone * env
                }
            }

            samples[i] = (sample.coerceIn(-1.0, 1.0) * 32767).toInt().toShort()
        }
        playPcmBuffer(samples)
    }

    /**
     * Tactile UI click.
     */
    private fun synthesizeTactilePop() {
        val duration = 0.025f
        val numSamples = (SAMPLE_RATE * duration).toInt()
        val samples = ShortArray(numSamples)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-180.0 * t)
            val sample = sin(2.0 * PI * 650.0 * t) * env
            samples[i] = (sample.coerceIn(-1.0, 1.0) * 32767).toInt().toShort()
        }
        playPcmBuffer(samples)
    }

    /**
     * Synthesizes an authentic, aerodynamic Martial Arts "Whoosh" (swoosh / swish through the air).
     * Uses dynamic swept resonant bandpass filtering on shaped noise with air-displacement sub-bass body.
     */
    fun synthesizeWhoosh(durationSeconds: Float = 0.65f, intensity: Float = 0.95f) {
        val numSamples = (SAMPLE_RATE * durationSeconds).toInt()
        val samples = ShortArray(numSamples)

        // Resonant filter state variables
        var b0 = 0.0
        var b1 = 0.0
        var b2 = 0.0
        var b3 = 0.0
        var b4 = 0.0
        var b5 = 0.0
        var b6 = 0.0

        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = t / durationSeconds

            // 1. Organic Hann-like aerodynamic volume envelope
            val env = sin(PI * progress).let { s -> s * s * s } // Smooth curve peaking at midpoint

            // 2. Frequency sweep: sweeps from 250Hz -> 1500Hz -> 300Hz (aerodynamic crest)
            val centerFreq = 260.0 + 1300.0 * sin(PI * progress)
            val q = 2.4 // Resonance sharpness

            // 3. Shaped noise generator with low-pass dampening
            val white = (Math.random() * 2.0 - 1.0)
            // 7-pole cascaded smoothing for silky air texture without harsh hiss
            val alpha = (2.0 * PI * centerFreq / SAMPLE_RATE).coerceIn(0.01, 0.45)
            b0 += alpha * (white - b0)
            b1 += alpha * (b0 - b1)
            b2 += alpha * (b1 - b2)
            b3 += alpha * (b2 - b3)
            b4 += alpha * (b3 - b4)
            b5 += alpha * (b4 - b5)
            b6 += alpha * (b5 - b6)

            // Bandpass extraction (difference of lowpass stages)
            val noiseBand = (b2 - b5) * 4.2

            // 4. Low-end air displacement body (deep martial arts whoosh body)
            val subPitch = 65.0 + 95.0 * sin(PI * progress)
            val subBody = sin(2.0 * PI * subPitch * t) * 0.28 * env

            // 5. Combine and apply limiter
            val combined = (noiseBand * 0.72 + subBody) * env * intensity
            val clamped = combined.coerceIn(-0.95, 0.95)
            samples[i] = (clamped * 32767).toInt().toShort()
        }
        playPcmBuffer(samples)
    }

    /**
     * Plays a crisp martial arts whoosh sound effect.
     */
    fun playWhooshSound() {
        if (!isSoundEffectsEnabled) return
        audioScope.launch {
            synthesizeWhoosh(durationSeconds = 0.60f, intensity = 0.95f)
        }
    }

    /**
     * Intro animation sound: plays clean aerodynamic martial arts whoosh sequence.
     */
    fun playEpicIntroSound() {
        if (!isSoundEffectsEnabled) return
        audioScope.launch {
            try {
                // Primary deep crisp Whoosh on logo zoom & reveal
                synthesizeWhoosh(durationSeconds = 0.72f, intensity = 1.0f)
            } catch (e: Throwable) {
                Log.e(TAG, "Error playing intro whoosh sound", e)
            }
        }
    }

    /**
     * Whistle sound for referee / reflex test / interval timer.
     */
    fun playWhistle() {
        if (!isSoundEffectsEnabled) return
        audioScope.launch {
            synthesizeWhistle(duration = 0.35, pitch = 2850.0)
        }
    }

    /**
     * Double whistle burst (quick start / referee attention).
     */
    fun playDoubleWhistle() {
        if (!isSoundEffectsEnabled) return
        audioScope.launch {
            synthesizeWhistle(duration = 0.18, pitch = 2900.0)
            kotlinx.coroutines.delay(80)
            synthesizeWhistle(duration = 0.28, pitch = 3000.0)
        }
    }

    /**
     * Long authoritative stop whistle (end of round / break command).
     */
    fun playStopWhistle() {
        if (!isSoundEffectsEnabled) return
        audioScope.launch {
            synthesizeWhistle(duration = 0.75, pitch = 2750.0)
        }
    }

    /**
     * High pitch beep for interval work start / reaction cue.
     */
    fun playHighBeep() {
        if (!isSoundEffectsEnabled) return
        audioScope.launch {
            synthesizeBeep(freq = 1200f, durationMs = 180)
        }
    }

    /**
     * Low pitch beep for interval countdown warning.
     */
    fun playLowBeep() {
        if (!isSoundEffectsEnabled) return
        audioScope.launch {
            synthesizeBeep(freq = 600f, durationMs = 120)
        }
    }

    /**
     * Speaks number in Korean (1..10)
     */
    fun countKoreanNumber(num: Int) {
        val koreanWord = when (num) {
            1 -> "하나" // Hana
            2 -> "둘"   // Dul
            3 -> "셋"   // Set
            4 -> "넷"   // Net
            5 -> "다섯" // Daseot
            6 -> "여섯" // Yeoseot
            7 -> "일곱" // Ilgop
            8 -> "여덟" // Yeodeol
            9 -> "아홉" // Ahop
            10 -> "열"  // Yeol
            else -> num.toString()
        }
        speakKorean(koreanWord)
    }

    private fun synthesizeWhistle(duration: Double = 0.35, pitch: Double = 2850.0) {
        try {
            val totalSamples = (SAMPLE_RATE * duration).toInt()
            val samples = ShortArray(totalSamples)
            for (i in 0 until totalSamples) {
                val t = i.toDouble() / SAMPLE_RATE
                // Dual frequency oscillating whistle
                val f1 = pitch + 150.0 * sin(2.0 * PI * 35.0 * t)
                val f2 = (pitch + 150.0) + 150.0 * cos(2.0 * PI * 35.0 * t)
                val attack = (duration * 0.1).coerceAtMost(0.04)
                val release = (duration * 0.2).coerceAtMost(0.08)
                val env = when {
                    t < attack -> t / attack
                    t > duration - release -> (duration - t) / release
                    else -> 1.0
                }
                val noise = (Math.random() * 2.0 - 1.0) * 0.15
                val s = (sin(2.0 * PI * f1 * t) * 0.5 + sin(2.0 * PI * f2 * t) * 0.4 + noise) * env
                samples[i] = ((s * 0.8).coerceIn(-0.95, 0.95) * 32767).toInt().toShort()
            }
            playPcmBuffer(samples)
        } catch (_: Exception) {}
    }

    private fun synthesizeBeep(freq: Float, durationMs: Int) {
        try {
            val duration = durationMs / 1000.0
            val totalSamples = (SAMPLE_RATE * duration).toInt()
            val samples = ShortArray(totalSamples)
            for (i in 0 until totalSamples) {
                val t = i.toDouble() / SAMPLE_RATE
                val env = when {
                    t < 0.01 -> t / 0.01
                    t > duration - 0.02 -> (duration - t) / 0.02
                    else -> 1.0
                }
                val s = sin(2.0 * PI * freq * t) * env
                samples[i] = ((s * 0.85).coerceIn(-0.95, 0.95) * 32767).toInt().toShort()
            }
            playPcmBuffer(samples)
        } catch (_: Exception) {}
    }

    fun stopSpeaking() {
        try {
            tts?.stop()
        } catch (e: Throwable) {
            Log.e(TAG, "TTS stop error", e)
        }
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
            tts = null
            isTtsReady = false
        } catch (e: Throwable) {
            Log.e(TAG, "TTS shutdown error", e)
        }
    }
}
