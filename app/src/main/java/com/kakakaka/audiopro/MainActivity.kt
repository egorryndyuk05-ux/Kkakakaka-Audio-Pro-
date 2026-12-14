
package com.kakakaka.audiopro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlin.math.roundToInt

private val Bg = Color(0xFF09090D)
private val Panel = Color(0xFF17171E)
private val Red = Color(0xFFFF243D)
private val White = Color(0xFFF5F5F7)
private val Grey = Color(0xFF888894)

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
    var bass by remember { mutableFloatStateOf(65f) }
    var treble by remember { mutableFloatStateOf(55f) }
    var volume by remember { mutableFloatStateOf(75f) }

    var eq by remember {
        mutableStateOf(List(10) { 0f })
    }

    var selectedTab by remember { mutableStateOf("EQUALIZER") }

    var effects by remember {
        mutableStateOf(
            mapOf(
                "BASS BOOST" to true,
                "3D SURROUND" to false,
                "REVERB" to false,
                "VIRTUALIZER" to false,
                "COMPRESSOR" to false
            )
        )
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "KAKAKAKA",
                        color = White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        "AUDIO PRO",
                        color = Red,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text("●  AUDIO ENGINE",
                    color = Red,
                    fontSize = 11.sp)
            }

            Spacer(Modifier.height(25.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("EQUALIZER", "EFFECTS", "PLAYER").forEach { tab ->
                    Button(
                        onClick = { selectedTab = tab },
                        colors = ButtonDefaults.buttonColors(
                            containerColor =
                                if (selectedTab == tab) Red else Panel
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(tab, fontSize = 10.sp)
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            when (selectedTab) {
                "EQUALIZER" -> {
                    SectionTitle("PRO EQUALIZER")

                    PanelBox {
                        Text(
                            "10 BAND EQUALIZER",
                            color = Grey,
                            fontSize = 12.sp
                        )

                        Spacer(Modifier.height(15.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            listOf(
                                "31", "62", "125", "250", "500",
                                "1K", "2K", "4K", "8K", "16K"
                            ).forEachIndexed { index, label ->
                                Column(
                                    horizontalAlignment =
                                        Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        "${eq[index].roundToInt()}",
                                        color = White,
                                        fontSize = 9.sp
                                    )

                                    Slider(
                                        value = eq[index],
                                        onValueChange = { value ->
                                            eq = eq.toMutableList().also {
                                                it[index] = value
                                            }
                                        },
                                        valueRange = -12f..12f,
                                        modifier = Modifier
                                            .height(155.dp)
                                            .width(28.dp)
                                            .offset(y = 5.dp)
                                            .then(
                                                Modifier
                                            ),
                                        colors = SliderDefaults.colors(
                                            thumbColor = Red,
                                            activeTrackColor = Red,
                                            inactiveTrackColor = Grey
                                        )
                                    )

                                    Text(
                                        label,
                                        color = Grey,
                                        fontSize = 8.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(15.dp))

                    SectionTitle("SOUND CONTROL")

                    PanelBox {
                        KnobControl("BASS BOOST", bass) {
                            bass = it
                        }

                        KnobControl("TREBLE", treble) {
                            treble = it
                        }

                        KnobControl("MASTER LEVEL", volume) {
                            volume = it
                        }
                    }
                }

                "EFFECTS" -> {
                    SectionTitle("AUDIO EFFECTS")

                    effects.forEach { (name, enabled) ->
                        PanelBox {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement =
                                    Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    name,
                                    color = White,
                                    fontWeight = FontWeight.Bold
                                )

                                Switch(
                                    checked = enabled,
                                    onCheckedChange = {
                                        effects = effects.toMutableMap()
                                            .also { map ->
                                                map[name] = it
                                            }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = White,
                                        checkedTrackColor = Red
                                    )
                                )
                            }
                        }
                        Spacer(Modifier.height(9.dp))
                    }
                }

                "PLAYER" -> {
                    SectionTitle("MUSIC PLAYER")

                    PanelBox {
                        Text(
                            "YOUR MUSIC",
                            color = White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            "Музыкальный плеер будет подключён следующим этапом.",
                            color = Grey
                        )

                        Spacer(Modifier.height(12.dp))

                        Button(
                            onClick = {},
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Red
                            )
                        ) {
                            Text("ADD MUSIC")
                        }
                    }
                }
            }

            Spacer(Modifier.height(25.dp))

            Text(
                "KKAKAKAKA AUDIO PRO • V1.0",
                color = Grey,
                fontSize = 10.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        title,
        color = Red,
        fontWeight = FontWeight.Black,
        fontSize = 16.sp,
        modifier = Modifier.padding(bottom = 12.dp)
    )
}

@Composable
fun PanelBox(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel, RoundedCornerShape(18.dp))
            .border(1.dp, Color(0xFF303039), RoundedCornerShape(18.dp))
            .padding(16.dp),
        content = content
    )
}

@Composable
fun KnobControl(
    name: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 9.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(name, color = White, fontSize = 12.sp)
            Text("${value.roundToInt()}%", color = Red)
        }

        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..100f,
            colors = SliderDefaults.colors(
                thumbColor = Red,
                activeTrackColor = Red,
                inactiveTrackColor = Grey
            )
        )
    }
}
