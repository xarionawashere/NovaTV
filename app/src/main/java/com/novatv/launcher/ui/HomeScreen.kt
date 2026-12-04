package com.novatv.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import android.util.Log
import androidx.tv.foundation.lazy.list.TvLazyColumn
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.novatv.launcher.data.AppRepository
import com.novatv.launcher.data.orderAppsByPackagePriority
import com.novatv.launcher.data.TvApp
import com.novatv.launcher.ui.components.AppRow
import com.novatv.launcher.ui.components.TopBar
import com.novatv.launcher.ui.theme.AccentBlue
import com.novatv.launcher.ui.theme.BackgroundDark
import com.novatv.launcher.ui.theme.CardDark
import com.novatv.launcher.ui.theme.CardFocused
import com.novatv.launcher.ui.theme.TextPrimary
import com.novatv.launcher.ui.theme.TextSecondary
import com.novatv.launcher.util.UiSoundEffects
import com.novatv.launcher.util.launchApp

private val quickAccessPackages = listOf(
    "com.google.android.youtube.tv",
    "com.google.android.youtube",
    "com.netflix.ninja",
    "com.amazon.amazonvideo.livingroom",
    "com.disney.disneyplus",
    "com.spotify.tv.android",
    "com.android.vending"
)

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun HomeScreen(refreshTrigger: Int = 0) {
    val context = LocalContext.current
    val preferences = remember(context) {
        context.getSharedPreferences("nova_preferences", Context.MODE_PRIVATE)
    }
    var soundsEnabled by remember(preferences) {
        mutableStateOf(preferences.getBoolean("navigation_sounds_enabled", true))
    }
    val uiSounds = remember(context.applicationContext) {
        UiSoundEffects(context.applicationContext)
    }
    DisposableEffect(uiSounds) {
        onDispose { uiSounds.release() }
    }

    var apps by remember { mutableStateOf<List<TvApp>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var loadFailed by remember { mutableStateOf(false) }
    var retryTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(refreshTrigger, retryTrigger) {
        isLoading = true
        loadFailed = false
        val result = runCatching { AppRepository.loadInstalledApps(context) }
        result.exceptionOrNull()?.let { Log.e("NovaTV", "Uygulama kataloğu yüklenemedi", it) }
        apps = result.getOrElse { emptyList() }
        loadFailed = result.isFailure
        isLoading = false
    }

    val quickAccess = remember(apps) {
        orderAppsByPackagePriority(apps, quickAccessPackages)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF111722), BackgroundDark)
                )
            )
    ) {
        TopBar(
            soundsEnabled = soundsEnabled,
            onToggleSounds = {
                val nextValue = !soundsEnabled
                soundsEnabled = nextValue
                preferences.edit()
                    .putBoolean("navigation_sounds_enabled", nextValue)
                    .apply()
                // Give quiet confirmation only when the user turns sound feedback on.
                if (nextValue) uiSounds.playActivation(enabled = true)
            },
            onFocusableControlFocused = {
                uiSounds.onFocusEntered(enabled = soundsEnabled)
            }
        )

        TvLazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            item(key = "intro") {
                IntroPanel(appCount = apps.size, isLoading = isLoading)
            }

            if (isLoading) {
                item(key = "loading") {
                    StatusMessage(text = "Uygulamalar taranıyor…")
                }
            } else if (loadFailed || apps.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        message = if (loadFailed) {
                            "Uygulamalar yüklenemedi. Yeniden taramayı deneyin."
                        } else {
                            "Başlatılabilir uygulama bulunamadı."
                        },
                        onRetry = { retryTrigger++ }
                    )
                }
            } else {
                if (quickAccess.isNotEmpty()) {
                    item(key = "quick-access") {
                        AppRow(
                            title = "Hızlı Erişim",
                            apps = quickAccess,
                            onAppClick = { app ->
                                uiSounds.playActivation(enabled = soundsEnabled)
                                context.launchApp(app.packageName)
                            },
                            onAppFocus = {
                                uiSounds.onFocusEntered(enabled = soundsEnabled)
                            }
                        )
                    }
                }

                item(key = "all-apps") {
                    AppRow(
                        title = "Tüm Uygulamalar · ${apps.size}",
                        apps = apps,
                        onAppClick = { app ->
                            uiSounds.playActivation(enabled = soundsEnabled)
                            context.launchApp(app.packageName)
                        },
                        onAppFocus = {
                            uiSounds.onFocusEntered(enabled = soundsEnabled)
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun IntroPanel(appCount: Int, isLoading: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 48.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFF182A3D), Color(0xFF151820), Color(0xFF14141B))
                )
            )
            .heightIn(min = 108.dp)
            .padding(horizontal = 24.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "SİNEMATİK · SADE · HIZLI",
            style = MaterialTheme.typography.labelMedium,
            color = AccentBlue,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = "Ekran senin.",
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = if (isLoading) "Uygulamalar hazırlanıyor…" else "$appCount uygulama hazır · Kumandayla keşfet",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun StatusMessage(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(horizontal = 48.dp, vertical = 8.dp),
        style = MaterialTheme.typography.bodyLarge,
        color = TextSecondary
    )
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun EmptyState(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 48.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary
        )
        Surface(
            onClick = onRetry,
            modifier = Modifier
                .height(48.dp)
                .fillMaxWidth(0.32f),
            shape = ClickableSurfaceDefaults.shape(shape = RoundedCornerShape(10.dp)),
            colors = ClickableSurfaceDefaults.colors(
                containerColor = CardDark,
                focusedContainerColor = CardFocused
            )
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text(
                    text = "Yeniden tara",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
            }
        }
    }
}
