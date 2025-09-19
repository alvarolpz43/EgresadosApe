package com.example.egresadosape.navHost

import androidx.navigation.NavHostController


class AppNavHost(private val navController: NavHostController){
    fun navigateToSugerencias() {
        navController.navigate(SugerenciasScreens.SUGERENCIAS) {
            popUpTo(SugerenciasScreens.LOGIN) { inclusive = false }
            launchSingleTop = true
        }
    }

    fun navigateToLogin() {
        navController.navigate(SugerenciasScreens.LOGIN) {
            popUpTo(SugerenciasScreens.SUGERENCIAS) { inclusive = false }
            launchSingleTop = true
        }
    }

}

