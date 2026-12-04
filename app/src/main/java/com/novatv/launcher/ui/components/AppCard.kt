package com.novatv.launcher.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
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
        targetValue = if (isFocused) 1.025f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "cardScale"
    )

    Surface(
        onClick = onClick,
        onLongClick = onLongClick,
        onLongClickLabel = if (isFavorite) "Favorilerden çıkar" else "Favorilere ekle",
        modifier = modifier
            .width(154.dp)
            .height(132.dp)
            .onFocusChanged { state -> if (state.isFocused) onFocus() }
            .scale(scale),
        shape = ClickableSurfaceDefaults.shape(shape = RoundedCornerShape(16.dp)),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = CardDark,
            focusedContainerColor = CardFocused
        ),
        border = ClickableSurfaceDefaults.border(
            focusedBorder = Border(
                border = BorderStroke(2.dp, AccentBlue),
                shape = RoundedCornerShape(16.dp)
            )
        ),
        interactionSource = interactionSource
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 9.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (app.icon != null) {
                    Image(
                        bitmap = app.icon,
                        contentDescription = null,
                        modifier = Modifier.size(46.dp),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Box(
                        modifier = Modifier.size(46.dp).padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = app.name.firstOrNull()?.uppercase() ?: "?",
                            style = MaterialTheme.typography.headlineSmall,
                            color = AccentBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Box(modifier = Modifier.padding(top = 9.dp)) {
                    Text(
                        text = app.name,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isFocused) TextPrimary else TextSecondary,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (isFavorite) {
                Surface(
                    modifier = Modifier.align(Alignment.TopEnd).padding(7.dp),
                    shape = RoundedCornerShape(50),
                    colors = ClickableSurfaceDefaults.colors(
                        containerColor = CardFocused,
                        focusedContainerColor = CardFocused
                    )
                ) {
                    Text(
                        text = "★",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        color = AccentBlue,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}
