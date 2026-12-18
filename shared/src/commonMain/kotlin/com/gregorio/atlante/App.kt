package com.gregorio.atlante

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gregorio.atlante.core.domain.AppEvent
import com.gregorio.atlante.core.domain.AppLogger
import kotlinx.serialization.Serializable
import org.koin.compose.koinInject

@Serializable
internal data object ScaffoldingRoute

@Serializable
internal data object NavigationCheckRoute

@Composable
fun App(showDesignSystemGallery: Boolean = false) {
    if (showDesignSystemGallery) {
        DesignSystemGalleryRoot()
        return
    }
    TemporaryShellTheme {
        val navController = rememberNavController()
        val logger = koinInject<AppLogger>()
        NavHost(navController, startDestination = ScaffoldingRoute) {
            composable<ScaffoldingRoute> {
                ScaffoldingRoot(
                    onOpenNavigationCheck = {
                        navController.navigate(NavigationCheckRoute) {
                            launchSingleTop = true
                        }
                        logger.log(AppEvent.NAVIGATION_OPENED)
                    }
                )
            }
            composable<NavigationCheckRoute> {
                NavigationCheckRoot(
                    onBack = {
                        if (navController.popBackStack()) {
                            logger.log(AppEvent.NAVIGATION_RETURNED)
                        }
                    }
                )
            }
        }
    }
}

@Composable
internal fun TemporaryShellTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = lightColorScheme(), content = content)
}
