package com.wacner.zoosim.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.wacner.zoosim.presentation.animal.AnimalDetailScreen
import com.wacner.zoosim.presentation.area.AreaDetailScreen
import com.wacner.zoosim.presentation.auth.AuthScreen
import com.wacner.zoosim.presentation.farm.FarmScreen
import com.wacner.zoosim.presentation.metrics.MetricsScreen
import com.wacner.zoosim.presentation.splash.SplashScreen
import com.wacner.zoosim.presentation.treatment.TreatmentScreen
import com.wacner.zoosim.presentation.wizard.WizardScreen

object Routes {
    const val SPLASH = "splash"
    const val AUTH = "auth"
    const val WIZARD = "wizard"
    const val FARM = "farm"
    const val AREA = "area/{areaId}"
    const val ANIMAL = "animal/{animalId}"
    const val TREATMENT = "treatment/{animalId}"
    const val METRICS = "metrics"

    fun area(areaId: Long) = "area/$areaId"
    fun animal(animalId: Long) = "animal/$animalId"
    fun treatment(animalId: Long) = "treatment/$animalId"
}

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onGoToAuth = {
                    navController.navigate(Routes.AUTH) { popUpTo(Routes.SPLASH) { inclusive = true } }
                },
                onGoToWizard = {
                    navController.navigate(Routes.WIZARD) { popUpTo(Routes.SPLASH) { inclusive = true } }
                },
                onGoToFarm = {
                    navController.navigate(Routes.FARM) { popUpTo(Routes.SPLASH) { inclusive = true } }
                }
            )
        }
        composable(Routes.AUTH) {
            AuthScreen(
                onRegistered = {
                    navController.navigate(Routes.WIZARD) { popUpTo(Routes.AUTH) { inclusive = true } }
                },
                onLoggedIn = {
                    navController.navigate(Routes.FARM) { popUpTo(Routes.AUTH) { inclusive = true } }
                }
            )
        }
        composable(Routes.WIZARD) {
            WizardScreen(
                onFinished = { experimentId ->
                    navController.navigate(Routes.FARM) { popUpTo(Routes.WIZARD) { inclusive = true } }
                }
            )
        }
        composable(Routes.FARM) {
            FarmScreen(
                onOpenArea = { areaId -> navController.navigate(Routes.area(areaId)) },
                onOpenMetrics = { navController.navigate(Routes.METRICS) }
            )
        }
        composable(
            Routes.AREA,
            arguments = listOf(navArgument("areaId") { type = NavType.LongType })
        ) {
            AreaDetailScreen(
                onOpenAnimal = { animalId -> navController.navigate(Routes.animal(animalId)) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            Routes.ANIMAL,
            arguments = listOf(navArgument("animalId") { type = NavType.LongType })
        ) {
            AnimalDetailScreen(
                onOpenTreatment = { animalId -> navController.navigate(Routes.treatment(animalId)) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            Routes.TREATMENT,
            arguments = listOf(navArgument("animalId") { type = NavType.LongType })
        ) {
            TreatmentScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.METRICS) {
            MetricsScreen(onBack = { navController.popBackStack() })
        }
    }
}
