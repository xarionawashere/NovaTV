package com.novatv.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Surface
import com.novatv.launcher.ui.HomeScreen
import com.novatv.launcher.ui.theme.NovaTVTheme

class MainActivity : ComponentActivity() {
    private var refreshTrigger by mutableIntStateOf(0)
    private var resumedOnce = false

    @OptIn(ExperimentalTvMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NovaTVTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    HomeScreen(refreshTrigger = refreshTrigger)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh the catalogue when the user returns from Settings or another app.
        if (resumedOnce) refreshTrigger++ else resumedOnce = true
    }
}
