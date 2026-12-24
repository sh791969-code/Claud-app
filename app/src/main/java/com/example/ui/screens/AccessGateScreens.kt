package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PowerOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppAccessMode
import com.example.data.model.AppConfigDoc
import com.example.data.model.KeyApprovalStatus
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.CoralRose
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.InfinixGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.RealmeAmber
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextSecondary
import com.example.util.DeviceKeyManager

@Composable
fun AppLockedScreen(
    appConfig: AppConfigDoc,
    userEmail: String,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val mode = appConfig.resolvedMode()
    val isMaintenance = mode == AppAccessMode.MAINTENANCE
    val accent = if (isMaintenance) SolarGold else ErrorRed
    val secondaryAccent = if (isMaintenance) AuroraPurple else NeonPink
    val tgHandle = appConfig.resolvedTelegram()

    val pulse by rememberInfiniteTransition(label = "lock_pulse").animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "pulse_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        if (isMaintenance) Color(0xFF281908) else Color(0xFF2D0A16),
                        Color(0xFF0E132B),
                        ObsidianBg
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .alpha(pulse)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(accent, secondaryAccent)))
                    .padding(3.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(ObsidianBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isMaintenance) Icons.Filled.SystemUpdate else Icons.Filled.PowerOff,
                        contentDescription = mode.label,
                        tint = accent,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isMaintenance) Icons.Filled.Build else Icons.Filled.Lock,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isMaintenance) "UPDATE IN PROGRESS • v${appConfig.minVersion}" else "APP DISABLED BY ADMIN",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (isMaintenance) {
                    "অ্যাপ আপডেটের কাজ চলছে"
                } else {
                    "অ্যাপটি বর্তমানে বন্ধ আছে"
                },
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isMaintenance) {
                    "App Update & Maintenance Underway"
                } else {
                    "App Currently Turned Off by Admin"
                },
                style = MaterialTheme.typography.titleSmall,
                color = secondaryAccent,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ObsidianSurface,
                border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(accent, secondaryAccent))),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isMaintenance) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = SolarGold,
                            trackColor = ObsidianSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    Text(
                        text = appConfig.statusMessage.ifBlank {
                            if (isMaintenance) {
                                "অ্যাপের নতুন আপডেট ও সিকিউরিটি ইমপ্রুভমেন্টের কাজ চলছে। অনুগ্রহ করে অপেক্ষা করুন।"
                            } else {
                                "অ্যাডমিন সাময়িকভাবে অ্যাপটি বন্ধ রেখেছেন। বিস্তারিত জানতে Leader-এর সাথে যোগাযোগ করুন।"
                            }
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = {
                            DeviceKeyManager.openTelegramInbox(
                                context = context,
                                telegramUsername = tgHandle,
                                prefilledMessage = "Assalamu Alaikum Leader, checking CloudPhone status ($userEmail)."
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SkyAzure,
                            contentColor = ObsidianBg
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Contact Leader (@$tgHandle)",
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = onSignOut,
                        border = BorderStroke(1.dp, TextSecondary.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Switch Account ($userEmail)", color = TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
fun KeyApprovalLockScreen(
    deviceKey: String,
    keyStatus: KeyApprovalStatus,
    userName: String,
    userEmail: String,
    deviceModel: String,
    telegramUsername: String,
    onRefreshStatus: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val tgHandle = telegramUsername.trim().removePrefix("@").ifBlank { "shakib_Ahmed_007" }
    val isRevoked = keyStatus == KeyApprovalStatus.REVOKED
    val statusAccent = if (isRevoked) ErrorRed else RealmeAmber

    var copiedKey by remember { mutableStateOf(false) }
    var copiedFullMsg by remember { mutableStateOf(false) }

    val approvalMessage = remember(deviceKey, userName, userEmail, deviceModel) {
        DeviceKeyManager.buildApprovalRequestMessage(
            deviceKey = deviceKey,
            userName = userName,
            userEmail = userEmail,
            deviceModel = deviceModel
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1E0B38), Color(0xFF0A1B38), ObsidianBg)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(18.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(78.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(AuroraPurple, NeonPink, CyberCyan)))
                    .padding(3.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(ObsidianBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isRevoked) Icons.Filled.Lock else Icons.Filled.VpnKey,
                        contentDescription = "Device Access Key",
                        tint = statusAccent,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = CircleShape,
                color = statusAccent.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, statusAccent.copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isRevoked) Icons.Filled.Lock else Icons.Filled.HourglassTop,
                        contentDescription = null,
                        tint = statusAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isRevoked) "ACCESS BLOCKED BY ADMIN" else "PENDING LEADER APPROVAL",
                        style = MaterialTheme.typography.labelMedium,
                        color = statusAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (isRevoked) {
                    "আপনার Key টি ব্লক করা হয়েছে"
                } else {
                    "Leader-এর কাছে মেসেজ করে Key Approve করে অ্যাপে ঢুকুন"
                },
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Copy your unique Device Key below and send it to Leader on Telegram. Once approved, the app unlocks automatically.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Unique Device Key Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ObsidianSurface,
                border = BorderStroke(
                    1.5.dp,
                    Brush.linearGradient(listOf(CyberCyan, AuroraPurple, NeonPink))
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("device_key_card")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "YOUR UNIQUE DEVICE KEY",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianBg,
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = deviceKey,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = InfinixGreen,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp, horizontal = 10.dp)
                                .testTag("device_key_text")
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "$userName • $deviceModel",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                clipboard.setText(AnnotatedString(deviceKey))
                                copiedKey = true
                                copiedFullMsg = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyberCyan,
                                contentColor = ObsidianBg
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("copy_device_key_button")
                        ) {
                            Icon(
                                imageVector = if (copiedKey) Icons.Filled.Check else Icons.Filled.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (copiedKey) "Key Copied!" else "Copy Key", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(approvalMessage))
                                copiedFullMsg = true
                                copiedKey = false
                            },
                            border = BorderStroke(1.dp, AuroraPurple),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(
                                imageVector = if (copiedFullMsg) Icons.Filled.Check else Icons.Filled.ContentCopy,
                                contentDescription = null,
                                tint = AuroraPurple,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (copiedFullMsg) "Copied Info!" else "Copy All",
                                color = AuroraPurple,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Clickable Leader Telegram Username Card -> drops right into Leader's Telegram inbox
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = InfinixGreen.copy(alpha = 0.14f),
                        border = BorderStroke(1.5.dp, InfinixGreen.copy(alpha = 0.75f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                clipboard.setText(AnnotatedString(approvalMessage))
                                DeviceKeyManager.openTelegramInbox(
                                    context = context,
                                    telegramUsername = tgHandle,
                                    prefilledMessage = approvalMessage
                                )
                            }
                            .testTag("leader_telegram_inbox_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Open Leader Telegram Inbox",
                                tint = InfinixGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Message Leader on Telegram",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "@$tgHandle (Tap to open Inbox with Key)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InfinixGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onRefreshStatus,
                            border = BorderStroke(1.dp, SkyAzure.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("check_key_status_button")
                        ) {
                            Icon(
                                Icons.Filled.Refresh,
                                contentDescription = null,
                                tint = SkyAzure,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Check Status", color = SkyAzure, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = onSignOut,
                            border = BorderStroke(1.dp, CoralRose.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Logout,
                                contentDescription = null,
                                tint = CoralRose,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sign Out", color = CoralRose, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
