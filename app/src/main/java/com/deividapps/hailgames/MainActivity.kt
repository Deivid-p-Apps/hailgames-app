package com.deividapps.hailgames

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.deividapps.hailgames.data.ThemeMode
import com.deividapps.hailgames.ui.AppRoot
import com.deividapps.hailgames.ui.HailViewModel
import com.deividapps.hailgames.ui.theme.HailgamesTheme

/** Entrada fina: tema + tela raiz. Regra de negocio mora no ViewModel. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as HailgamesApp
        setContent {
            val viewModel: HailViewModel = viewModel(
                factory = HailViewModel.factory(app.repository, app.settings)
            )
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            HailgamesTheme(mode = themeMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppRoot(viewModel)
                }
            }
        }
    }
}
