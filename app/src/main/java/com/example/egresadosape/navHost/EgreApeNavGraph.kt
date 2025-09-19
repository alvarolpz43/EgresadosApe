package com.example.egresadosape.navHost

import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.egresadosape.utils.LoginViewModelFactory
import com.example.egresadosape.login.AuthRepository
import com.example.egresadosape.login.LoginScreen
import com.example.egresadosape.login.LoginViewModel
import com.example.egresadosape.sugerencias.SugerenciasRepository
import com.example.egresadosape.sugerencias.SugerenciasScreen
import com.example.egresadosape.sugerencias.SugerenciasViewModel
import com.example.egresadosape.sugerencias.SugerenciasViewModelFactory
import com.example.egresadosape.utils.TokenManager
import kotlinx.coroutines.CoroutineScope


@Composable
fun EgreApeNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    drawerState: DrawerState = rememberDrawerState(initialValue = DrawerValue.Closed),
    tokenManager: TokenManager,
    authRepository: AuthRepository,
    sugerenciasRepository: SugerenciasRepository,
    coroutineScope: CoroutineScope = rememberCoroutineScope(),
    startDestination: String = SugerenciasScreens.SUGERENCIAS,
    navActions: AppNavHost = remember(navController) {
        AppNavHost(navController)
    }
) {

    val loginViewModel: LoginViewModel = viewModel(
        factory = LoginViewModelFactory(tokenManager, authRepository)
    )
    val context = LocalContext.current
//    val currentNavBackStackEntry by navController.currenZtBackStackEntryAsState()
//    val currentRoute = currentNavBackStackEntry?.destination?.route ?: startDestination

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(SugerenciasScreens.LOGIN) {
            val loginViewModel: LoginViewModel = viewModel(
                factory = LoginViewModelFactory(tokenManager, authRepository)
            )

            LoginScreen(
                navController = navController,
                viewModel = loginViewModel,
                onLoginSuccess = {
                    navController.navigate(SugerenciasScreens.SUGERENCIAS) {
                        popUpTo(0)          // limpia toda la pila
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(SugerenciasScreens.SUGERENCIAS) { backStackEntry ->
            // 1) Tomamos el userId actual del token (suspend) y lo memorizamos
            val userIdState = androidx.compose.runtime.produceState<String?>(initialValue = null, tokenManager) {
                value = tokenManager.getUserId()
            }
            val userId = userIdState.value ?: "guest"

            // 2) Si el repo lo creas aquí, re-memóralo por usuario
            val repoPerUser = remember(userId) {
                sugerenciasRepository   // si ya viene armado desde actividad/DI, deja esto tal cual
            }

            // 3) Crea el VM escopado al backStackEntry y claveado por usuario
            val sugerenciasVm: SugerenciasViewModel = viewModel(
                viewModelStoreOwner = backStackEntry,
                key = "sugerencias_$userId",
                factory = SugerenciasViewModelFactory(repoPerUser)
            )

            // 4) Pinta la screen con ese VM
            SugerenciasScreen(
                navController = navController,
                viewModel = sugerenciasVm,
                tokenManager = tokenManager
            )
        }
    }


}