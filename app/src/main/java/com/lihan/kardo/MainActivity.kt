package com.lihan.kardo

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.lihan.kardo.core.designsystem.theme.KardoTheme
import com.lihan.kardo.core.domain.ThemeMode
import com.lihan.kardo.core.domain.ThemePreferencesRepository
import com.lihan.kardo.feature.barcode.presentation.navigation.BarcodeGraphRoute
import com.lihan.kardo.feature.barcode.presentation.navigation.BarcodePreviewRoute
import com.lihan.kardo.feature.barcode.presentation.navigation.KardoDeepLink
import com.lihan.kardo.feature.barcode.presentation.navigation.KardoHomeRoute
import com.lihan.kardo.feature.barcode.presentation.navigation.KardoListRoute
import com.lihan.kardo.feature.barcode.presentation.navigation.barcodeGraph
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val themePreferencesRepository: ThemePreferencesRepository by inject()
    private var pendingDeepLink by mutableStateOf<KardoDeepLink?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        pendingDeepLink = KardoDeepLink.parse(intent?.dataString)
        enableEdgeToEdge()
        setContent {
            val themeMode by themePreferencesRepository.observeThemeMode()
                .collectAsState(initial = ThemeMode.SYSTEM)
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
                onDispose {}
            }

            KardoTheme(darkTheme = darkTheme) {
                val navController = rememberNavController()

                LaunchedEffect(pendingDeepLink) {
                    when (val deepLink = pendingDeepLink) {
                        is KardoDeepLink.Barcode -> {
                            navController.navigate(
                                BarcodePreviewRoute(barcodeId = deepLink.barcodeId)
                            ) {
                                popUpTo<KardoHomeRoute> { inclusive = false }
                                launchSingleTop = true
                            }
                            pendingDeepLink = null
                        }

                        KardoDeepLink.List -> {
                            navController.navigate(KardoListRoute) {
                                popUpTo<KardoHomeRoute> { inclusive = false }
                                launchSingleTop = true
                            }
                            pendingDeepLink = null
                        }

                        null -> Unit
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = BarcodeGraphRoute,
                    modifier = Modifier.fillMaxSize()
                ) {
                    barcodeGraph(navController = navController)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingDeepLink = KardoDeepLink.parse(intent.dataString)
    }
}
