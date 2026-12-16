package com.shivapanchakshara.odia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shivapanchakshara.odia.data.StotramPlayer
import com.shivapanchakshara.odia.ui.AppRoot
import com.shivapanchakshara.odia.ui.StotramViewModel
import com.shivapanchakshara.odia.ui.theme.ShivaStotramTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as OdiaStotramApp
        val viewModelFactory = StotramViewModel.factory(
            repository = app.stotramRepository,
            prefs = app.stotramPrefs,
            playerFactory = { audio ->
                StotramPlayer(context = applicationContext, audio = audio)
            },
        )

        setContent {
            ShivaStotramTheme {
                val viewModel: StotramViewModel = viewModel(factory = viewModelFactory)
                AppRoot(viewModel)
            }
        }
    }
}
