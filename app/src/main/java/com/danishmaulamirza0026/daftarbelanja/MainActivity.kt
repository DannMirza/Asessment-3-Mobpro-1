package com.danishmaulamirza0026.daftarbelanja

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.danishmaulamirza0026.daftarbelanja.navigation.SetupNavGraph
import com.danishmaulamirza0026.daftarbelanja.ui.theme.DaftarBelanjaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DaftarBelanjaTheme {
                SetupNavGraph()
            }
        }
    }
}

