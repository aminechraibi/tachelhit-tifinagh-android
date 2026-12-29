package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.navigation.TachelhitAppScaffold
import com.example.ui.theme.TachelhitTheme
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private lateinit var appContainer: AppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        appContainer = AppContainer(applicationContext)

        setContent {
            val viewModel: MainViewModel = viewModel(factory = MainViewModel.Factory(appContainer))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            TachelhitTheme(
                themeMode = uiState.settings.themeMode,
                language = uiState.settings.appLanguage
            ) {
                TachelhitAppScaffold(viewModel = viewModel)
            }
        }
    }

    override fun onDestroy() {
        if (::appContainer.isInitialized) {
            appContainer.release()
        }
        super.onDestroy()
    }
}
