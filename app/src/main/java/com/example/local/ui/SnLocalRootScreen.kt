package com.example.local.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.local.SnLocalUiState
import com.example.local.system.LocalRootState
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.RealmeAmber
import com.example.ui.theme.TextSecondary

@Composable
fun SnLocalRootScreen(
    state: SnLocalUiState,
    glowEnabled: Boolean,
    onPassiveRefresh: () -> Unit,
    onVerifyRoot: () -> Unit
) {
    val report = state.rootReport
    val rootColor = when (report?.rootState) {
        LocalRootState.ROOT_ACTIVE -> EmeraldMint
        LocalRootState.SU_FOUND_UNVERIFIED -> RealmeAmber
        LocalRootState.ROOT_DENIED -> ErrorRed
        else -> ErrorRed
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = CyberCyan)
                    Text(
                        text = "Root Manager",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
                IconButton(onClick = onPassiveRefresh) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Re-scan locally", tint = ElectricBlueBright)
                }
            }
        }

        item {
            GlowCard(glowEnabled = glowEnabled, accent = rootColor) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    RootStatusLine(
                        label = "Root Status",
                        value = report?.rootState?.label ?: "NOT CHECKED",
                        color = rootColor
                    )
                    RootStatusLine(
                        label = "SU Binary Status",
                        value = if (report?.suBinaryFound == true) "FOUND" else "NOT FOUND",
                        color = if (report?.suBinaryFound == true) RealmeAmber else ErrorRed
                    )
                    RootStatusLine(
                        label = "Magisk Status",
                        value = if (report?.magiskInstalled == true) "INSTALLED" else "NOT INSTALLED",
                        color = if (report?.magiskInstalled == true) EmeraldMint else TextSecondary
                    )
                    RootStatusLine(
                        label = "Build Tags",
                        value = if (report?.testKeysBuild == true) "test-keys" else "release-keys",
                        color = if (report?.testKeysBuild == true) RealmeAmber else EmeraldMint
                    )

                    Button(
                        onClick = onVerifyRoot,
                        enabled = !state.isVerifyingRoot,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("local_verify_root_button")
                    ) {
                        if (state.isVerifyingRoot) {
                            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Verifying...", color = Color.White)
                        } else {
                            Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Verify Root (su -c id)", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Surface(
                        color = ObsidianBg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ObsidianCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Verification Output",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan
                            )
                            Text(
                                text = report?.verificationOutput ?: "Tap Verify Root to perform an authentic local check.",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                color = if (report?.rootState == LocalRootState.ROOT_ACTIVE) EmeraldMint else Color.White
                            )
                            if (report?.checkedAtMs != null) {
                                Text(
                                    text = "Checked: ${formatTimestamp(report.checkedAtMs)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            GlowCard(glowEnabled = false) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Honest Root Policy",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = "• This app NEVER simulates root access.\n" +
                            "• This app CANNOT root your phone automatically.\n" +
                            "• It only checks existing su/Magisk binaries and reports ROOT NOT AVAILABLE if your device is unrooted.\n" +
                            "• Verification runs a fixed, safe `su -c id` command only when you tap Verify Root.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun RootStatusLine(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        LocalPillBadge(text = value, color = color)
    }
}
