
package com.kakakaka.audiopro

import android.media.AudioManager
import android.content.Context
import android.os.Bundle
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.text.style.TextOverflow
import kotlin.math.*
import kotlinx.coroutines.launch

private val Bg = Color(0xFF09090D)
private val Panel = Color(0xFF17171F)
private val Red = Color(0xFFFF2442)
private val White = Color(0xFFF5F5F7)
private val Grey = Color(0xFF858591)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = android.graphics.Color.rgb(9, 9, 13)
        window.navigationBarColor = android.graphics.Color.rgb(9, 9, 13)

        setContent {
            MaterialTheme {
                AudioApp()
            }
        }
    }
}

@Composable
fun AudioApp() {
    val context = LocalContext.current

    val engine = remember {
        AudioEngine(context)
    }

    val audioManager = remember {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }

    var selectedTab by remember {
        mutableStateOf("STUDIO")
    }

    var bass by remember { mutableFloatStateOf(65f) }
    var treble by remember { mutableFloatStateOf(50f) }
    var volume by remember { mutableFloatStateOf(70f) }

    var eq by remember {
        mutableStateOf(List(10) { 0f })
    }

    var tracks by remember {
        mutableStateOf(listOf<Uri>())
    }

    var playing by remember {
        mutableStateOf(false)
    }

    var effects by remember {
        mutableStateOf(
            mapOf(
                "BASS BOOST" to true,
                "3D VIRTUALIZER" to false
            )
        )
    }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            tracks = tracks + uris

            uris.forEach { uri ->
                engine.playTrack(uri)
            }

            playing = true
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            engine.release()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Bg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(18.dp)
        ) {

            // HEADER

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "KAKAKAKA",
                        color = White,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        "AUDIO PRO",
                        color = Red,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("● ONLINE", color = Red, fontSize = 11.sp)
                    Text("VERSION 1.0", color = Grey, fontSize = 9.sp)
                }
            }

            Spacer(Modifier.height(25.dp))

            // NAVIGATION

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf("STUDIO", "EFFECTS", "PLAYER").forEach { tab ->

                    Button(
                        onClick = { selectedTab = tab },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(5.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor =
                                if (selectedTab == tab) Red else Panel
                        )
                    ) {
                        Text(
                            tab,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            when (selectedTab) {

                // STUDIO

                "STUDIO" -> {

                    SectionTitle("PRO EQUALIZER")

                    PanelBox {

                        Text(
                            "10 BAND FREQUENCY CONTROL",
                            color = Grey,
                            fontSize = 11.sp
                        )

                        Spacer(Modifier.height(12.dp))

                        val frequencies = listOf(
                            "31 Hz", "62 Hz", "125 Hz",
                            "250 Hz", "500 Hz", "1 kHz",
                            "2 kHz", "4 kHz", "8 kHz", "16 kHz"
                        )

                        frequencies.forEachIndexed { index, frequency ->

                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement =
                                        Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        frequency,
                                        color = White,
                                        fontSize = 11.sp
                                    )

                                    Text(
                                        "${eq[index].roundToInt()} dB",
                                        color = Red,
                                        fontSize = 11.sp
                                    )
                                }

                                Slider(
                                    value = eq[index],
                                    onValueChange = {
                                        eq = eq.toMutableList().also {
                                            it[index] = it
                                        }

                                        engine.setEqualizerBand(
                                            index.toShort(),
                                            (it * 100).roundToInt()
                                        )
                                    },
                                    valueRange = -12f..12f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = Red,
                                        activeTrackColor = Red,
                                        inactiveTrackColor = Grey
                                    )
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(22.dp))

                    SectionTitle("MASTER CONTROLS")

                    PanelBox {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.SpaceEvenly
                        ) {

                            RotaryKnob(
                                "BASS",
                                bass
                            ) {
                                bass = it
                                if (effects["BASS BOOST"] == true) {
                                    engine.setBass((it * 10).roundToInt())
                                }
                            }

                            RotaryKnob(
                                "TREBLE",
                                treble
                            ) {
                                treble = it
                                engine.setEqualizerBand(
                                    8,
                                    ((it - 50f) * 30).roundToInt()
                                )
                            }

                            RotaryKnob(
                                "VOLUME",
                                volume
                            ) {
                                volume = it

                                val maxVolume =
                                    audioManager.getStreamMaxVolume(
                                        AudioManager.STREAM_MUSIC
                                    )

                                audioManager.setStreamVolume(
                                    AudioManager.STREAM_MUSIC,
                                    (maxVolume * it / 100f).roundToInt(),
                                    0
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    PanelBox {
                        Text(
                            "AUDIO STATUS",
                            color = Red,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "Output: Android audio system",
                            color = White,
                            fontSize = 12.sp
                        )

                        Text(
                            "Bluetooth and speaker output depend on Android routing.",
                            color = Grey,
                            fontSize = 11.sp
                        )
                    }
                }

                // EFFECTS

                "EFFECTS" -> {

                    SectionTitle("AUDIO PROCESSOR")

                    PanelBox {

                        Text(
                            "REAL-TIME EFFECTS",
                            color = White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(15.dp))

                        effects.forEach { (name, enabled) ->

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement =
                                    Arrangement.SpaceBetween,
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        name,
                                        color = White,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        if (enabled) "ENABLED" else "DISABLED",
                                        color = if (enabled) Red else Grey,
                                        fontSize = 9.sp
                                    )
                                }

                                Switch(
                                    checked = enabled,
                                    onCheckedChange = { checked ->

                                        effects = effects.toMutableMap().also {
                                            it[name] = checked
                                        }

                                        when (name) {
                                            "BASS BOOST" -> {
                                                engine.setBass(
                                                    if (checked) {
                                                        (bass * 10).roundToInt()
                                                    } else 0
                                                )
                                            }

                                            "3D VIRTUALIZER" -> {
                                                engine.setVirtualizer(
                                                    if (checked) 800 else 0
                                                )
                                            }
                                        }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = White,
                                        checkedTrackColor = Red
                                    )
                                )
                            }

                            HorizontalDivider(
                                color = Color(0xFF303039),
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(15.dp))

                    PanelBox {
                        Text(
                            "EFFECT INFORMATION",
                            color = Red,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "Effects use Android audio sessions. " +
                            "Their availability and behavior depend on the device.",
                            color = Grey,
                            fontSize = 12.sp
                        )
                    }
                }

                // PLAYER

                "PLAYER" -> {

                    SectionTitle("MUSIC PLAYER")

                    PanelBox {

                        Text(
                            "YOUR PLAYLIST",
                            color = White,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Black
                        )

                        Text(
                            "${tracks.size} TRACKS ADDED",
                            color = Red,
                            fontSize = 11.sp
                        )

                        Spacer(Modifier.height(16.dp))

                        Button(
                            onClick = {
                                picker.launch(arrayOf("audio/*"))
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Red
                            ),
                            shape = RoundedCornerShape(13.dp)
                        ) {
                            Text(
                                "＋ ADD MUSIC",
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(Modifier.height(15.dp))

                        if (tracks.isEmpty()) {
                            Text(
                                "Your playlist is empty.\nAdd your first music files.",
                                color = Grey,
                                fontSize = 13.sp
                            )
                        }

                        tracks.forEachIndexed { index, uri ->

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .background(
                                            Color(0xFF30202A),
                                            RoundedCornerShape(10.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("♫", color = Red, fontSize = 22.sp)
                                }

                                Spacer(Modifier.width(10.dp))

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        uri.lastPathSegment
                                            ?: "Audio ${index + 1}",
                                        color = White,
                                        fontSize = 11.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Text(
                                        "TRACK ${index + 1}",
                                        color = Grey,
                                        fontSize = 9.sp
                                    )
                                }

                                Text("●", color = Red)
                            }

                            HorizontalDivider(color = Color(0xFF303039))
                        }

                        Spacer(Modifier.height(15.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.SpaceEvenly
                        ) {

                            Button(
                                onClick = {
                                    engine.pauseAll()
                                    playing = false
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Panel
                                )
                            ) {
                                Text("PAUSE")
                            }

                            Button(
                                onClick = {
                                    engine.resumeAll()
                                    playing = true
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Red
                                )
                            ) {
                                Text("RESUME")
                  
