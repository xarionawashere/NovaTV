package com.novatv.launcher.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.novatv.launcher.data.TvApp
import com.novatv.launcher.ui.theme.AccentBlue
import com.novatv.launcher.ui.theme.CardDark
import com.novatv.launcher.ui.theme.CardFocused
import com.novatv.launcher.ui.theme.TextPrimary
import com.novatv.launcher.ui.theme.TextSecondary

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun AppCard(
    app: TvApp,
    onClick: () -> Unit,
    onFocus: () -> Unit = {},
    onLongClick: () -> Unit = {},
    isFavorite: Boolean = false,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember(app.packageName) { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.045f else 1f,
        animationSpec = tween(durationMillis = 140),
        label = "cardScale"
    )

    Surface(
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = modifier
            .width(166.dp)
            .height(146.dp)
            .onFocusChanged { state -> if (state.isFocused) onFocus() }
            .scale(scale),
        shape = ClickableSurfaceDefaults.shape(shape = RoundedCornerShape(22.dp)),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = CardDark,
            focusedContainerColor = Color(0xFF24243A)
        ),
        border = ClickableSurfaceDefaults.border(
            border = Border(border = BorderStroke(1.dp, Color(0xFF30334A)), shape = RoundedCornerShape(22.dp)),
            focusedBorder = Border(
                border = BorderStroke(2.dp, AccentBlue),
                shape = RoundedCornerShape(22.dp)
            )
        ),
        interactionSource = interactionSource
    ) {
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    if (isFocused) listOf(Color(0xFF263B52), Color(0xFF24243A))
                    else listOf(Color(0xFF202638), Color(0xFF151923))
                )
            ).padding(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier.size(68.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF293C55), Color(0xFF172334))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (app.icon != null) {
                        Image(
                            bitmap = app.icon,
                            contentDescription = null,
                            modifier = Modifier.size(50.dp),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Text(
                            text = app.name.firstOrNull()?.uppercase() ?: "?",
                            style = MaterialTheme.typography.headlineMedium,
                            color = AccentBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = app.name,
                    modifier = Modifier.padding(start = 3.dp, top = 10.dp, end = 3.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isFocused) TextPrimary else TextSecondary,
                    fontWeight = if (isFocused) FontWeight.SemiBold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isFavorite) {
                Box(
                    modifier = Modifier.align(Alignment.TopEnd)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF162A3B))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text("★", color = AccentBlue, style = MaterialTheme.typography.labelSmall)
                }
            }
            if (isFocused) {
                Box(
                    modifier = Modifier.align(Alignment.BottomCenter)
                        .width(28.dp).height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(AccentBlue)
                )
            }
        }
    }
}
