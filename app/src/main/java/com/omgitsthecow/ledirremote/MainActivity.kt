package com.omgitsthecow.ledirremote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class RemoteButton(
    val label: String,
    val command: Int,
    val color: Color,
    val textColor: Color = Color.White
)

private val remoteRows: List<List<RemoteButton>> = listOf(
    listOf(
        RemoteButton("BRI +", 0x00, Color(0xFF3A3F4B)),
        RemoteButton("BRI -", 0x01, Color(0xFF3A3F4B)),
        RemoteButton("OFF", 0x02, Color(0xFF2B2D35)),
        RemoteButton("ON", 0x03, Color(0xFFD32F2F))
    ),
    listOf(
        RemoteButton("R", 0x04, Color(0xFFE53935)),
        RemoteButton("G", 0x05, Color(0xFF43A047)),
        RemoteButton("B", 0x06, Color(0xFF1E88E5)),
        RemoteButton("W", 0x07, Color(0xFFF5F5F5), Color.Black)
    ),
    listOf(
        RemoteButton("", 0x08, Color(0xFFFF5722)),
        RemoteButton("", 0x09, Color(0xFF66BB6A)),
        RemoteButton("", 0x0A, Color(0xFF42A5F5)),
        RemoteButton("FLASH", 0x0B, Color(0xFF455A64))
    ),
    listOf(
        RemoteButton("", 0x0C, Color(0xFFFF9800)),
        RemoteButton("", 0x0D, Color(0xFF26A69A)),
        RemoteButton("", 0x0E, Color(0xFF5C6BC0)),
        RemoteButton("STROBE", 0x0F, Color(0xFF455A64))
    ),
    listOf(
        RemoteButton("", 0x10, Color(0xFFFFC107), Color.Black),
        RemoteButton("", 0x11, Color(0xFF00ACC1)),
        RemoteButton("", 0x12, Color(0xFF8E24AA)),
        RemoteButton("FADE", 0x13, Color(0xFF455A64))
    ),
    listOf(
        RemoteButton("", 0x14, Color(0xFFFFEB3B), Color.Black),
        RemoteButton("", 0x15, Color(0xFF29B6F6)),
        RemoteButton("", 0x16, Color(0xFFEC407A)),
        RemoteButton("SMOOTH", 0x17, Color(0xFF455A64))
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val transmitter = IrTransmitter(this)

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF121417)
                ) {
                    LedRemoteScreen(transmitter = transmitter)
                }
            }
        }
    }
}

@Composable
fun LedRemoteScreen(transmitter: IrTransmitter) {
    val haptic = LocalHapticFeedback.current
    var statusText by remember {
        mutableStateOf(
            if (transmitter.hasIrEmitter) "Ready (38 kHz NEC)"
            else "No IR blaster detected on this device"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "LED IR Remote",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = statusText,
            fontSize = 13.sp,
            color = if (transmitter.hasIrEmitter) Color(0xFF81C784) else Color(0xFFFFB74D)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF1E2229))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            for (row in remoteRows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    for (button in row) {
                        RemoteKey(
                            button = button,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                val sent = transmitter.sendNecCommand(button.command)
                                val cmdHex = "0x%02X".format(button.command)
                                val name = button.label.ifBlank { "Color" }
                                statusText = if (sent) {
                                    "Sent $name ($cmdHex)"
                                } else {
                                    "No IR blaster — $name ($cmdHex) not sent"
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RemoteKey(
    button: RemoteButton,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(button.color)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (button.label.isNotEmpty()) {
            Text(
                text = button.label,
                color = button.textColor,
                fontSize = if (button.label.length > 4) 11.sp else 14.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }
    }
}
