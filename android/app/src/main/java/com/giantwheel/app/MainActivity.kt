package com.giantwheel.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.giantwheel.app.core.storage.TokenStorage
import com.giantwheel.app.core.ui.theme.GiantWheelTheme
import com.giantwheel.app.data.remote.api.AuthApi
import com.giantwheel.app.navigation.NavGraph
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var authApi: AuthApi

    @Inject
    lateinit var tokenStorage: TokenStorage

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            GiantWheelTheme {
                NavGraph(authApi, tokenStorage)
            }
        }
    }
}
