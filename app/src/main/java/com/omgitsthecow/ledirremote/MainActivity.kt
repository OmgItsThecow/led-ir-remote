package com.omgitsthecow.ledirremote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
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

enum class IrProfile(val label: String, val address: Int, val addressHigh: Int) {
    NEC_00EF("0x00EF", 0x00, 0xEF),
    NEC_00FF("0x00FF", 0x00, 0xFF),
    NEC_00FF_ALT("0x00FF Alt", 0x00, 0xFF),
    MUSIC_A("Music A", 0x00, 0xFF),
    MUSIC_B("Music B", 0x00, 0xFF),
    MUSIC_C("Music C", 0x00, 0xFF),
    NEC_807F("0x807F", 0x80, 0x7F),
    NEC_01FE("0x01FE", 0x01, 0xFE),
    NEC_02FD("0x02FD", 0x02, 0xFD),
    NEC_04FB("0x04FB", 0x04, 0xFB),
    NEC_08F7("0x08F7", 0x08, 0xF7),
    NEC_10EF("0x10EF", 0x10, 0xEF),
    NEC_18E7("0x18E7", 0x18, 0xE7),
    NEC_20DF("0x20DF", 0x20, 0xDF),
    NEC_22DD("0x22DD", 0x22, 0xDD),
    NEC_30CF("0x30CF", 0x30, 0xCF),
    NEC_40BF("0x40BF", 0x40, 0xBF),
    NEC_50AF("0x50AF", 0x50, 0xAF),
    NEC_609F("0x609F", 0x60, 0x9F),
    NEC_708F("0x708F", 0x70, 0x8F),
    NEC_906F("0x906F", 0x90, 0x6F),
    NEC_A05F("0xA05F", 0xA0, 0x5F),
    NEC_B04F("0xB04F", 0xB0, 0x4F),
    NEC_C03F("0xC03F", 0xC0, 0x3F),
    NEC_E01F("0xE01F", 0xE0, 0x1F),
    NEC_F00F("0xF00F", 0xF0, 0x0F)
}

private val altCommandMap = mapOf(
    0x00 to 0x1B, // BRI+
    0x01 to 0x1C, // BRI-
    0x02 to 0x41, // OFF
    0x03 to 0x40, // ON
    0x04 to 0x58, // R
    0x05 to 0x59, // G
    0x06 to 0x45, // B
    0x07 to 0x44, // W
    0x08 to 0x54,
    0x09 to 0x55,
    0x0A to 0x49,
    0x0B to 0x48, // FLASH
    0x0C to 0x50,
    0x0D to 0x51,
    0x0E to 0x4D,
    0x0F to 0x4C, // STROBE
    0x10 to 0x1C,
    0x11 to 0x1D,
    0x12 to 0x1E,
    0x13 to 0x1F, // FADE
    0x14 to 0x18,
    0x15 to 0x19,
    0x16 to 0x1A,
    0x17 to 0x1B  // SMOOTH
)

@Composable
fun LedRemoteScreen(transmitter: IrTransmitter) {
    val haptic = LocalHapticFeedback.current
    var selectedProfile by remember { mutableStateOf<IrProfile?>(IrProfile.NEC_00EF) }
    var selectedDbProfile by remember { mutableStateOf<DbLedProfile?>(null) }
    var statusText by remember {
        mutableStateOf(
            if (transmitter.hasIrEmitter) "Ready (38 kHz NEC)"
            else "No IR blaster detected on this device"
        )
    }

    val activeAddress = selectedDbProfile?.address ?: selectedProfile?.address ?: 0x00
    val activeAddressHigh = selectedDbProfile?.addressHigh ?: selectedProfile?.addressHigh ?: 0xFF
    val activeLabel = selectedDbProfile?.label ?: selectedProfile?.label ?: "0x00EF"

    val context = androidx.compose.ui.platform.LocalContext.current
    val dbProfiles = remember { LedDatabase.load(context) }
    var searchQuery by remember { mutableStateOf("") }
    val filteredDbProfiles = remember(searchQuery, dbProfiles) {
        if (searchQuery.isBlank()) dbProfiles
        else dbProfiles.filter { it.label.contains(searchQuery, ignoreCase = true) }
    }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        AppUpdater.checkAndInstallUpdate(context) { msg ->
            statusText = msg
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "LED IR Remote",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = statusText,
            fontSize = 13.sp,
            color = if (transmitter.hasIrEmitter) Color(0xFF81C784) else Color(0xFFFFB74D)
        )

        Spacer(modifier = Modifier.height(10.dp))

        androidx.compose.material3.OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search ${dbProfiles.size} profiles (LED, TV, Fan...)", fontSize = 12.sp) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (searchQuery.isBlank()) {
                for (profile in IrProfile.entries) {
                    val isSelected = selectedDbProfile == null && profile == selectedProfile
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) Color(0xFF3949AB) else Color(0xFF252A33))
                            .clickable {
                                selectedDbProfile = null
                                selectedProfile = profile
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = profile.label,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
            for (dbProfile in filteredDbProfiles) {
                val isSelected = selectedDbProfile == dbProfile
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) Color(0xFF00897B) else Color(0xFF252A33))
                        .clickable {
                            selectedDbProfile = dbProfile
                            selectedProfile = null
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = dbProfile.label,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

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
                                val cmd = if (selectedDbProfile != null) {
                                    selectedDbProfile!!.commands[button.command] ?: button.command
                                } else {
                                    when (selectedProfile) {
                                        IrProfile.NEC_00FF_ALT -> altCommandMap[button.command] ?: button.command
                                        IrProfile.MUSIC_A -> (button.command + 0x18) and 0xFF
                                        IrProfile.MUSIC_B -> (0x1F - button.command) and 0xFF
                                        IrProfile.MUSIC_C -> (button.command xor 0x1F) and 0xFF
                                        else -> button.command
                                    }
                                }
                                val sent = transmitter.sendNecCommand(
                                    command = cmd,
                                    address = activeAddress,
                                    addressHigh = activeAddressHigh
                                )
                                val cmdHex = "0x%02X".format(cmd)
                                val name = button.label.ifBlank { "Color" }
                                statusText = if (sent) {
                                    "Sent $name ($cmdHex) [$activeLabel]"
                                } else {
                                    "No IR blaster — $name ($cmdHex) not sent"
                                }
                            }
                        )
                    }
                }
            }
        }

        var testCode by remember { mutableStateOf(0x00) }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF1E2229))
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF2B313B))
                    .clickable { testCode = (testCode - 1) and 0xFF }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("-", color = Color.White, fontWeight = FontWeight.Bold)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF3949AB))
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val sent = transmitter.sendNecCommand(
                            command = testCode,
                            address = selectedProfile.address,
                            addressHigh = selectedProfile.addressHigh
                        )
                        val hex = "0x%02X".format(testCode)
                        statusText = if (sent) "Test $hex [${selectedProfile.label}]" else "No IR blaster"
                    }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Test 0x%02X".format(testCode),
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF2B313B))
                    .clickable { testCode = (testCode + 1) and 0xFF }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("+", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        var isScanning by remember { mutableStateOf(false) }
        var scanDelayMs by remember { mutableStateOf(1000f) }
        var markedCodes by remember { mutableStateOf(listOf<Int>()) }

        androidx.compose.runtime.LaunchedEffect(isScanning, selectedProfile) {
            while (isScanning) {
                transmitter.sendNecCommand(
                    command = testCode,
                    address = selectedProfile.address,
                    addressHigh = selectedProfile.addressHigh
                )
                statusText = "Scanning 0x%02X [${selectedProfile.label}]".format(testCode)
                kotlinx.coroutines.delay(scanDelayMs.toLong())
                if (isScanning) {
                    testCode = (testCode + 1) and 0xFF
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF1E2229))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isScanning) Color(0xFFD32F2F) else Color(0xFF2E7D32))
                        .clickable { isScanning = !isScanning }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isScanning) "Pause Scan" else "Auto Scan",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Text(
                    text = "${scanDelayMs.toInt()} ms",
                    color = Color(0xFFB0BEC5),
                    fontSize = 12.sp
                )
            }

            androidx.compose.material3.Slider(
                value = scanDelayMs,
                onValueChange = { scanDelayMs = it },
                valueRange = 250f..2500f
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF57C00))
                    .clickable {
                        if (!markedCodes.contains(testCode)) {
                            markedCodes = markedCodes + testCode
                        }
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    .padding(vertical = 22.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "MARK! (0x%02X)".format(testCode),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }
        }

        if (markedCodes.isNotEmpty()) {
            val markedSummary = "Profile: $activeLabel (addr=0x%02X%02X)\nCodes: ".format(
                activeAddress,
                activeAddressHigh
            ) + markedCodes.joinToString(", ") { "0x%02X".format(it) }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Marked: " + markedCodes.joinToString(", ") { "0x%02X".format(it) },
                    color = Color(0xFFFFD54F),
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF00897B))
                        .clickable {
                            val sendIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(android.content.Intent.EXTRA_TEXT, markedSummary)
                            }
                            context.startActivity(android.content.Intent.createChooser(sendIntent, "Save / Share Marked Codes"))
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Save/Share", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
