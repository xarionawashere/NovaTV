package com.novatv.launcher.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyRow
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.novatv.launcher.data.TvApp
import com.novatv.launcher.ui.theme.TextPrimary

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun AppRow(
    title: String,
    apps: List<TvApp>,
    onAppClick: (TvApp) -> Unit,
    onAppFocus: () -> Unit = {},
    onAppLongClick: (TvApp) -> Unit = {},
    favoritePackages: Set<String> = emptySet(),
    modifier: Modifier = Modifier
) {
    if (apps.isEmpty()) return

    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary,
            modifier = Modifier.padding(start = 48.dp, bottom = 12.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 48.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(items = apps, key = { app -> app.packageName }) { app ->
                AppCard(
                    app = app,
                    onClick = { onAppClick(app) },
                    onFocus = onAppFocus,
                    onLongClick = { onAppLongClick(app) },
                    isFavorite = favoritePackages.contains(app.packageName)
                )
            }
        }
    }
}
