package com.digitalalibi.chronologer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.digitalalibi.chronologer.theme.ForensicBackground
import com.digitalalibi.chronologer.theme.TheDigitalAlibiTheme
import com.digitalalibi.chronologer.ui.navigation.AppNavGraph

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as DigitalAlibiApp
        val repository = app.repository

        setContent {
            TheDigitalAlibiTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ForensicBackground
                ) {
                    val navController = rememberNavController()
                    AppNavGraph(
                        navController = navController,
                        repository = repository
                    )
                }
            }
        }
    }
}
