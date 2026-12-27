package com.defaultnotes.app

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowInsetsControllerCompat
import com.defaultnotes.app.data.AndroidNoteStorage
import com.defaultnotes.app.data.AndroidPlatformActions
import com.defaultnotes.app.model.DeepLinkBus

class MainActivity : ComponentActivity() {
    private val storage by lazy { AndroidNoteStorage(applicationContext) }
    private lateinit var actions: AndroidPlatformActions
    private val openDocumentLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (::actions.isInitialized) actions.onDocumentPicked(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        actions = AndroidPlatformActions(
            applicationContext,
            launchDocumentPicker = { openDocumentLauncher.launch(arrayOf("*/*")) },
        )
        enableEdgeToEdge()
        setContent {
            App(
                storage = storage,
                actions = actions,
                onDarkThemeChanged = { isDark -> applySystemBars(isDark) },
                initialDeepLink = intent?.data?.toString(),
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.data?.toString()?.let { DeepLinkBus.emit(it) }
    }

    private fun applySystemBars(isDark: Boolean) {
        enableEdgeToEdge(
            statusBarStyle = if (isDark) {
                SystemBarStyle.dark(Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            },
            navigationBarStyle = if (isDark) {
                SystemBarStyle.dark(Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            },
        )
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = !isDark
            isAppearanceLightNavigationBars = !isDark
        }
    }
}
