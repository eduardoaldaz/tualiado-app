package com.tualiado.app.ui.screens.splash

import android.app.Activity
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.tualiado.app.ui.components.TaMonogram
import com.tualiado.app.ui.navigation.Screen
import com.tualiado.app.ui.theme.*

@Composable
fun SplashScreen(
    navController: NavController,
    viewModel: SplashViewModel = hiltViewModel(),
) {
    val destination by viewModel.destination.collectAsState()
    val view = LocalView.current

    // Ocultar barra de estado → fullscreen durante el splash
    DisposableEffect(Unit) {
        val window = (view.context as Activity).window
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, view)
        controller.hide(WindowInsetsCompat.Type.statusBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        onDispose {
            controller.show(WindowInsetsCompat.Type.statusBars())
        }
    }

    // Fade in del contenido
    var visible by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue   = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 700),
        label         = "splash_fade",
    )
    LaunchedEffect(Unit) { visible = true }

    // Navegar cuando el ViewModel decide el destino
    LaunchedEffect(destination) {
        when (destination) {
            SplashDestination.Onboarding -> navController.navigate(Screen.Onboarding.route) {
                popUpTo(Screen.Splash.route) { inclusive = true }
            }
            SplashDestination.PhoneAuth  -> navController.navigate(Screen.PhoneAuth.route) {
                popUpTo(Screen.Splash.route) { inclusive = true }
            }
            SplashDestination.Home       -> navController.navigate(Screen.Home.route) {
                popUpTo(Screen.Splash.route) { inclusive = true }
            }
            SplashDestination.ProfessionalHome -> navController.navigate(Screen.ProfessionalHome.route) {
                popUpTo(Screen.Splash.route) { inclusive = true }
            }
            SplashDestination.Loading    -> Unit
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(TealPrimary),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier            = Modifier.alpha(alpha),
        ) {
            // Monograma "Ta" en caja semi-transparente blanca
            TaMonogram(size = 88.dp, cornerRadius = 20.dp, onDark = true)

            Spacer(Modifier.height(20.dp))

            // "Tualiado" blanco
            Text(
                text  = "Tualiado",
                style = TextStyle(
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 32.sp,
                    color      = SurfaceWhite,
                ),
            )

            Spacer(Modifier.height(8.dp))

            // Tagline
            Text(
                text  = "Tu aliado, siempre cerca.",
                style = TextStyle(
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize   = 15.sp,
                    color      = SurfaceWhite.copy(alpha = 0.80f),
                ),
            )
        }
    }
}
