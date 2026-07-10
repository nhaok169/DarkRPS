package com.darkrps

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.darkrps.navigation.AppNavGraph
import com.darkrps.ui.splash.MotionSplash
import com.darkrps.ui.theme.DarkRpsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as DarkRpsApp).container
        setContent {
            DarkRpsTheme {
                var showSplash by rememberSaveable { mutableStateOf(true) }

                Surface(modifier = Modifier.fillMaxSize()) {
                    Crossfade(targetState = showSplash, label = "splash") { splash ->
                        if (splash) {
                            MotionSplash(onFinished = { showSplash = false })
                        } else {
                            AppNavGraph(container = container)
                        }
                    }
                }
            }
        }
    }
}
