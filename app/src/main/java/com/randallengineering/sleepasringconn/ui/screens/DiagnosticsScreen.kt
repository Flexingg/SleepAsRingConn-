package com.randallengineering.sleepasringconn.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.randallengineering.sleepasringconn.ble.BleConnectionManager
import com.randallengineering.sleepasringconn.protocol.RingProtocol
import com.randallengineering.sleepasringconn.ui.components.ExpressiveBounceEntrance
import com.randallengineering.sleepasringconn.ui.components.ExpressiveHeroCard
import com.randallengineering.sleepasringconn.ui.components.ExpressiveShapeIconBadge
import com.randallengineering.sleepasringconn.ui.components.ExpressiveTonalCard
import com.randallengineering.sleepasringconn.ui.theme.HeartRateRed
import com.randallengineering.sleepasringconn.ui.theme.LocalSemanticColors
import com.randallengineering.sleepasringconn.ui.theme.StepsGreen

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DiagnosticsScreen(
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val sem = LocalSemanticColors.current
    val recentLogs by BleConnectionManager.recentLogs.collectAsState()
    val isConnected by BleConnectionManager.isConnected.collectAsState()
    val connectionState by BleConnectionManager.connectionState.collectAsState()
    val stateColor = if (isConnected) sem.steps else sem.heartRate

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (onBack != null) {
                    FilledTonalIconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
                Column {
                    Text(
                        text = "BLE Protocol Console",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Raw Protocol Frames & Packet Inspector",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            FilledTonalIconButton(
                onClick = {
                    val allLogs = recentLogs.joinToString("\n")
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("BLE Console Logs", allLogs))
                    Toast.makeText(context, "Copied ${recentLogs.size} log entries", Toast.LENGTH_SHORT).show()
                }
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy Logs")
            }
        }

        // 2. Status Hero Card
        ExpressiveBounceEntrance(delayMillis = 30) {
            ExpressiveHeroCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ExpressiveShapeIconBadge(
                            icon = Icons.Rounded.Terminal,
                            contentDescription = "GATT Channel State",
                            tint = stateColor,
                            containerColor = stateColor.copy(alpha = 0.18f),
                            polygon = MaterialShapes.Cookie6Sided,
                            size = 46.dp,
                            iconSize = 22.dp
                        )

                        Column {
                            Text(
                                text = "GATT Channel State",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = connectionState,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(Modifier.width(8.dp))

                    Surface(
                        shape = CircleShape,
                        color = stateColor.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = if (isConnected) "Active MTU 512" else "Disconnected",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = stateColor
                        )
                    }
                }
            }
        }

        // 3. Command Action Pills
        ExpressiveBounceEntrance(delayMillis = 70) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    modifier = Modifier.weight(1f),
                    onClick = { BleConnectionManager.sendCommand(RingProtocol.CMD_STATUS_0) },
                    enabled = isConnected,
                    shape = RoundedCornerShape(18.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                ) {
                    Text("01 00 (Status)", fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                FilledTonalButton(
                    modifier = Modifier.weight(1f),
                    onClick = { BleConnectionManager.sendCommand(RingProtocol.CMD_STATUS_QUERY) },
                    enabled = isConnected,
                    shape = RoundedCornerShape(18.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                ) {
                    Text("D0 00 (Telemetry)", fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                FilledTonalButton(
                    modifier = Modifier.weight(1f),
                    onClick = { BleConnectionManager.syncHistory(force = true) },
                    enabled = isConnected,
                    shape = RoundedCornerShape(18.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                ) {
                    Text("Drain 0x00 & 0x03", fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // 4. Monospace Terminal View
        ExpressiveTonalCard(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            containerColor = Color(0xFF13141F)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isConnected) StepsGreen else HeartRateRed)
                        )
                        Text(
                            text = "Real-Time BLE Packet Stream",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFD6DAE8),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "${recentLogs.size} packets",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF9399B2)
                    )
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    reverseLayout = true
                ) {
                    items(recentLogs.reversed()) { logEntry ->
                        Text(
                            text = logEntry,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = when {
                                logEntry.contains("Live HR") || logEntry.contains("Live SpO2") -> Color(0xFF89DCEB)
                                logEntry.contains("Auth Challenge") || logEntry.contains("SM3") -> Color(0xFFF9E2AF)
                                logEntry.contains("0x4C") || logEntry.contains("epochs") -> Color(0xFFA6E3A1)
                                logEntry.contains("Disconnect") || logEntry.contains("error") || logEntry.contains("failed") -> Color(0xFFF38BA8)
                                logEntry.contains("Connected") || logEntry.contains("ACK") -> Color(0xFFCBA6F7)
                                else -> Color(0xFFCDD6F4)
                            },
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}
