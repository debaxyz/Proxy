package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.auth.RemainingTime
import com.example.data.model.ServerEntity
import com.example.domain.ConnectionState
import com.example.service.TrafficStats
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.CyanVariant
import com.example.ui.theme.IndigoLight
import com.example.ui.theme.Navy600
import com.example.ui.theme.Navy700
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.ProtocolHttp
import com.example.ui.theme.ProtocolShadowsocks
import com.example.ui.theme.ProtocolSocks
import com.example.ui.theme.ProtocolTrojan
import com.example.ui.theme.ProtocolVless
import com.example.ui.theme.ProtocolVmess
import com.example.ui.theme.ProtocolWireguard
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NexusTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.SemiBold
            )
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("top_bar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Navigate Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@Composable
fun ConnectionButton(
    connectionState: ConnectionState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (connectionState == ConnectionState.CONNECTED) 1.08f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val (glowColor, buttonBg) = when (connectionState) {
        ConnectionState.CONNECTED -> StatusGreen to Brush.linearGradient(listOf(StatusGreen, CyanVariant))
        ConnectionState.CONNECTING -> StatusAmber to Brush.linearGradient(listOf(StatusAmber, IndigoLight))
        ConnectionState.STOPPING -> StatusAmber to Brush.linearGradient(listOf(StatusAmber, Slate500))
        ConnectionState.ERROR -> StatusRed to Brush.linearGradient(listOf(StatusRed, Slate700))
        ConnectionState.DISCONNECTED -> CyanPrimary to Brush.linearGradient(listOf(Navy700, Navy600))
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(190.dp)
            .scale(pulseScale)
    ) {
        // Outer glowing halo
        if (connectionState == ConnectionState.CONNECTED || connectionState == ConnectionState.CONNECTING) {
            Box(
                modifier = Modifier
                    .size(180.dp)
                    .clip(CircleShape)
                    .background(glowColor.copy(alpha = 0.18f))
            )
        }

        // Inner Power Button
        Surface(
            shape = CircleShape,
            color = Color.Transparent,
            modifier = Modifier
                .size(140.dp)
                .shadow(
                    elevation = if (connectionState == ConnectionState.CONNECTED) 16.dp else 6.dp,
                    shape = CircleShape,
                    ambientColor = glowColor,
                    spotColor = glowColor
                )
                .border(
                    width = 2.dp,
                    color = if (connectionState.isConnected) glowColor else Slate600.copy(alpha = 0.5f),
                    shape = CircleShape
                )
                .clip(CircleShape)
                .background(buttonBg)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick
                )
                .testTag("power_connect_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (connectionState.isBusy) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(54.dp)
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PowerSettingsNew,
                            contentDescription = "Connect or Disconnect VPN",
                            tint = if (connectionState == ConnectionState.CONNECTED) Color.White else CyanPrimary,
                            modifier = Modifier.size(52.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = when (connectionState) {
                                ConnectionState.CONNECTED -> "CONNECTED"
                                ConnectionState.CONNECTING -> "STARTING"
                                ConnectionState.STOPPING -> "STOPPING"
                                ConnectionState.ERROR -> "RETRY"
                                ConnectionState.DISCONNECTED -> "CONNECT"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.9f),
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatusBadge(state: ConnectionState) {
    val (bgColor, textColor, icon) = when (state) {
        ConnectionState.CONNECTED -> Triple(StatusGreen.copy(alpha = 0.15f), StatusGreen, Icons.Default.CheckCircle)
        ConnectionState.CONNECTING -> Triple(StatusAmber.copy(alpha = 0.15f), StatusAmber, Icons.Default.HourglassTop)
        ConnectionState.STOPPING -> Triple(StatusAmber.copy(alpha = 0.15f), StatusAmber, Icons.Default.HourglassTop)
        ConnectionState.ERROR -> Triple(StatusRed.copy(alpha = 0.15f), StatusRed, Icons.Default.Error)
        ConnectionState.DISCONNECTED -> Triple(Slate600.copy(alpha = 0.15f), Slate400, Icons.Default.Bolt)
    }

    Surface(
        shape = RoundedCornerShape(100.dp),
        color = bgColor,
        modifier = Modifier.border(1.dp, textColor.copy(alpha = 0.3f), RoundedCornerShape(100.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = when (state) {
                    ConnectionState.CONNECTED -> "SECURE & ENCRYPTED"
                    ConnectionState.CONNECTING -> "CONNECTING..."
                    ConnectionState.STOPPING -> "DISCONNECTING..."
                    ConnectionState.ERROR -> "CONNECTION FAILED"
                    ConnectionState.DISCONNECTED -> "DISCONNECTED"
                },
                color = textColor,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ProtocolTag(protocol: String) {
    val upper = protocol.uppercase()
    val bgColor: Color
    val textColor: Color
    when (upper) {
        "VLESS" -> {
            bgColor = ProtocolVless.copy(alpha = 0.18f)
            textColor = ProtocolVless
        }
        "VMESS" -> {
            bgColor = ProtocolVmess.copy(alpha = 0.18f)
            textColor = ProtocolVmess
        }
        "TROJAN" -> {
            bgColor = ProtocolTrojan.copy(alpha = 0.18f)
            textColor = ProtocolTrojan
        }
        "SHADOWSOCKS", "SS" -> {
            bgColor = ProtocolShadowsocks.copy(alpha = 0.18f)
            textColor = ProtocolShadowsocks
        }
        "WIREGUARD" -> {
            bgColor = ProtocolWireguard.copy(alpha = 0.18f)
            textColor = ProtocolWireguard
        }
        "SOCKS", "SOCKS5" -> {
            bgColor = ProtocolSocks.copy(alpha = 0.18f)
            textColor = ProtocolSocks
        }
        "HTTP" -> {
            bgColor = ProtocolHttp.copy(alpha = 0.18f)
            textColor = ProtocolHttp
        }
        else -> {
            bgColor = Slate600.copy(alpha = 0.18f)
            textColor = Slate400
        }
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .border(0.5.dp, textColor.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = upper,
            color = textColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp
        )
    }
}

@Composable
fun PingBadge(ping: Int) {
    val (color, label) = when {
        ping <= 0 -> Slate500 to "---"
        ping < 80 -> StatusGreen to "${ping}ms"
        ping < 180 -> StatusAmber to "${ping}ms"
        else -> StatusRed to "${ping}ms"
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Default.SignalCellularAlt,
            contentDescription = "Server Latency",
            tint = color,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun ServerCard(
    server: ServerEntity,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onFavoriteToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDuplicate: () -> Unit,
    onTestPing: () -> Unit
) {
    val borderColor = if (isSelected) CyanPrimary else Slate600.copy(alpha = 0.3f)
    val cardBg = if (isSelected) Navy700 else Navy800

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cardBg,
        modifier = Modifier
            .fillMaxWidth()
            .border(if (isSelected) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onSelect)
            .testTag("server_card_${server.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            // Radio Indicator
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .border(2.dp, if (isSelected) CyanPrimary else Slate500, CircleShape)
            ) {
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(CyanPrimary)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = server.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Slate50,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProtocolTag(protocol = server.protocol)
                    Text(
                        text = "${server.address}:${server.port}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate400,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    PingBadge(ping = server.lastPing)
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = onFavoriteToggle,
                modifier = Modifier.testTag("favorite_btn_${server.id}")
            ) {
                Icon(
                    imageVector = if (server.favorite) Icons.Default.Star else Icons.Outlined.StarBorder,
                    contentDescription = "Favorite Server",
                    tint = if (server.favorite) StatusAmber else Slate500
                )
            }
        }
    }
}

@Composable
fun CountdownBadge(remainingTime: RemainingTime) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (remainingTime.isExpired) StatusRed.copy(alpha = 0.15f) else CyanPrimary.copy(alpha = 0.12f),
        modifier = Modifier.border(
            width = 1.dp,
            color = if (remainingTime.isExpired) StatusRed.copy(alpha = 0.4f) else CyanPrimary.copy(alpha = 0.3f),
            shape = RoundedCornerShape(12.dp)
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.HourglassTop,
                contentDescription = null,
                tint = if (remainingTime.isExpired) StatusRed else CyanPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = if (remainingTime.isExpired) "ACTIVATION EXPIRED" else "ACTIVE SUBSCRIPTION",
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate400,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
                Text(
                    text = remainingTime.toFormattedString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (remainingTime.isExpired) StatusRed else Slate50,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
