package com.novatv.launcher.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.novatv.launcher.ui.theme.AccentBlue
import com.novatv.launcher.ui.theme.CardDark
import com.novatv.launcher.ui.theme.CardFocused
import com.novatv.launcher.ui.theme.TextPrimary
import com.novatv.launcher.ui.theme.TextSecondary

private data class WallpaperPreset(val name: String, val color: Int)

private val wallpaperPresets = listOf(
    WallpaperPreset("Nova gece", 0xFF080B14.toInt()),
    WallpaperPreset("Okyanus", 0xFF102A43.toInt()),
    WallpaperPreset("Orman", 0xFF102E2A.toInt()),
    WallpaperPreset("Mürdüm", 0xFF2B1938.toInt()),
    WallpaperPreset("Grafit", 0xFF22252B.toInt()),
    WallpaperPreset("Kum", 0xFF3A3027.toInt())
)

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun SettingsPanel(
    backgroundColor: Int,
    wallpaperSelected: Boolean,
    soundsEnabled: Boolean,
    onSelectColor: (Int) -> Unit,
    onChooseWallpaper: () -> Unit,
    onClearWallpaper: () -> Unit,
    onToggleSounds: () -> Unit,
    onOpenBrowserSettings: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 48.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("KİŞİSELLEŞTİRME STÜDYOSU", color = AccentBlue, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Text("Nova'yı kendine göre tasarla.", color = TextPrimary, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Text("Görünüm, sistem tercihleri ve kullanım ayarları tek yerde.", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        }

        SettingsSection(title = "ARKA PLAN", subtitle = "Bir renk seç veya kendi fotoğrafını kullan.") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                wallpaperPresets.forEach { preset ->
                    Surface(
                        onClick = { onSelectColor(preset.color) },
                        modifier = Modifier.weight(1f).height(88.dp),
                        shape = ClickableSurfaceDefaults.shape(shape = RoundedCornerShape(14.dp)),
                        colors = ClickableSurfaceDefaults.colors(
                            containerColor = Color(preset.color),
                            focusedContainerColor = Color(preset.color)
                        ),
                        border = ClickableSurfaceDefaults.border(
                            border = Border(border = BorderStroke(1.dp, Color(0xFF48566C)), shape = RoundedCornerShape(14.dp)),
                            focusedBorder = Border(border = BorderStroke(3.dp, AccentBlue), shape = RoundedCornerShape(14.dp))
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(9.dp),
                            verticalArrangement = Arrangement.Bottom,
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(if (!wallpaperSelected && backgroundColor == preset.color) "✓  ${preset.name}" else preset.name,
                                color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                SettingsAction(
                    title = if (wallpaperSelected) "FOTOĞRAFI DEĞİŞTİR" else "FOTOĞRAF SEÇ",
                    description = "TV'deki bir görseli arka plan yap",
                    onClick = onChooseWallpaper,
                    modifier = Modifier.weight(1f),
                    emphasized = true
                )
                SettingsAction(
                    title = "RENK MODUNA DÖN",
                    description = "Seçili düz rengi kullan",
                    onClick = onClearWallpaper,
                    modifier = Modifier.weight(1f),
                    enabled = wallpaperSelected
                )
            }
            Text(
                if (wallpaperSelected) "Fotoğraf arka planı etkin. Kontrast için üzerine hafif koyu katman uygulanır."
                else "Düz renk modu etkin. Seçimin otomatik kaydedilir.",
                color = TextSecondary, style = MaterialTheme.typography.bodySmall
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Top) {
            SettingsSection(
                title = "SİSTEM TERCİHLERİ",
                subtitle = "Nova'nın dışındaki Android ayarları burada yönetilir.",
                modifier = Modifier.weight(1f)
            ) {
                SettingsAction(
                    title = "VARSAYILAN TARAYICI",
                    description = "Android'in uygulama ayarlarını aç; tarayıcı tercihini sistemden değiştir.",
                    onClick = onOpenBrowserSettings,
                    modifier = Modifier.fillMaxWidth(),
                    emphasized = true
                )
                Text("Not: Android, varsayılan tarayıcıyı uygulamanın kendi başına değiştirmesine izin vermez. Son seçimi sistem ekranında sen onaylarsın.",
                    color = TextSecondary, style = MaterialTheme.typography.bodySmall)
            }
            SettingsSection(
                title = "KULLANIM",
                subtitle = "TV kumandası ve geri bildirim.",
                modifier = Modifier.weight(1f)
            ) {
                SettingsAction(
                    title = if (soundsEnabled) "GEZİNME SESLERİ: AÇIK" else "GEZİNME SESLERİ: KAPALI",
                    description = "Odak ve seçim seslerini açıp kapat.",
                    onClick = onToggleSounds,
                    modifier = Modifier.fillMaxWidth(),
                    emphasized = soundsEnabled
                )
            }
        }
        Text("NOVA ORBIT  •  AYARLARIN BU CİHAZDA SAKLANIR", color = Color(0xFF71839D), style = MaterialTheme.typography.labelSmall)
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SettingsSection(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(20.dp)).background(Color(0xCC121A29)).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(title, color = TextPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(subtitle, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
        content()
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SettingsAction(
    title: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
    enabled: Boolean = true
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = ClickableSurfaceDefaults.shape(shape = RoundedCornerShape(14.dp)),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (emphasized) Color(0xFF173D40) else CardDark,
            focusedContainerColor = CardFocused
        ),
        border = ClickableSurfaceDefaults.border(
            border = Border(border = BorderStroke(1.dp, Color(0xFF303B50)), shape = RoundedCornerShape(14.dp)),
            focusedBorder = Border(border = BorderStroke(2.dp, AccentBlue), shape = RoundedCornerShape(14.dp))
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(9.dp).clip(RoundedCornerShape(50))
                    .background(if (emphasized) AccentBlue else Color(0xFF62748D))
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = TextPrimary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text(description, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
