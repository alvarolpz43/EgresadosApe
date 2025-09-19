package com.example.egresadosape

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.egresadosape.login.AuthRepository
import com.example.egresadosape.navHost.EgreApeNavGraph
import com.example.egresadosape.navHost.SugerenciasScreens
import com.example.egresadosape.network.ApiClient
import com.example.egresadosape.network.ApiService
import com.example.egresadosape.sugerencias.SugerenciasRepository
import com.example.egresadosape.ui.theme.EgresadosApeTheme
import com.example.egresadosape.utils.TokenManager
import kotlinx.coroutines.Dispatchers
import retrofit2.Retrofit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val tokenManager = TokenManager(this)

        val startDestination = if (tokenManager.isTokenExpiredBlocking())
            SugerenciasScreens.LOGIN
        else
            SugerenciasScreens.SUGERENCIAS
        val retrofit: Retrofit = ApiClient.retrofit

        val authApi = retrofit.create(ApiService::class.java)

        val authRepository = AuthRepository(
            api = authApi,
            tokenManager = tokenManager,
            io = Dispatchers.IO
        )
        val sugerenciasRepo = SugerenciasRepository(
            api = authApi,
            tokenManager = tokenManager,
            io = Dispatchers.IO
        )

        setContent {
            EgresadosApeTheme {
                EgreApeNavGraph(
                    tokenManager = tokenManager,
                    authRepository = authRepository,
                    startDestination = startDestination,
                    sugerenciasRepository = sugerenciasRepo
                )
            }
        }
    }
}

