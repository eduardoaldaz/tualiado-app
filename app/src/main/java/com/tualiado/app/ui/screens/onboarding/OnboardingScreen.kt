package com.tualiado.app.ui.screens.onboarding

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.tualiado.app.ui.navigation.Screen
import com.tualiado.app.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    navController: NavController,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val pages      = viewModel.pages
    val pagerState = rememberPagerState { pages.size }
    val scope      = rememberCoroutineScope()

    fun goToAuth() {
        viewModel.completeOnboarding {
            navController.navigate(Screen.PhoneAuth.route) {
                popUpTo(Screen.Onboarding.route) { inclusive = true }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        // Fondo teal superior
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.58f)
                .background(Brush.verticalGradient(listOf(TealDark, TealPrimary))),
        )

        Column(modifier = Modifier.fillMaxSize()) {

            // Ilustración con pager
            HorizontalPager(
                state    = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.52f),
            ) { index ->
                Box(
                    contentAlignment = Alignment.Center,
                    modifier         = Modifier.fillMaxSize(),
                ) {
                    Image(
                        painter           = painterResource(pages[index].illustration),
                        contentDescription = null,
                        modifier          = Modifier.size(200.dp),
                    )
                }
            }

            // Card blanca inferior
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(SurfaceWhite),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {

                    // Dots indicadores
                    DotsIndicator(count = pages.size, current = pagerState.currentPage)

                    Spacer(Modifier.height(24.dp))

                    Text(
                        text      = pages[pagerState.currentPage].title,
                        style     = MaterialTheme.typography.displaySmall,
                        color     = CarbonText,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text      = pages[pagerState.currentPage].body,
                        style     = MaterialTheme.typography.bodyMedium,
                        color     = TextSecondary,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(Modifier.weight(1f))

                    val isLast = pagerState.currentPage == pages.lastIndex

                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically,
                    ) {
                        if (!isLast) {
                            TextButton(onClick = { goToAuth() }) {
                                Text(
                                    "Saltar",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextSecondary,
                                )
                            }
                        } else {
                            Spacer(Modifier.width(72.dp))
                        }

                        Button(
                            onClick = {
                                if (isLast) goToAuth()
                                else scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TealPrimary,
                                contentColor   = SurfaceWhite,
                            ),
                            shape  = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 32.dp, vertical = 14.dp),
                        ) {
                            Text(
                                if (isLast) "Empezar" else "Siguiente",
                                style = MaterialTheme.typography.labelLarge,
                                color = SurfaceWhite,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DotsIndicator(count: Int, current: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment     = Alignment.CenterVertically,
    ) {
        repeat(count) { index ->
            val isActive = index == current
            val width by animateDpAsState(
                targetValue   = if (isActive) 24.dp else 8.dp,
                animationSpec = tween(300),
                label         = "dot_width",
            )
            Box(
                modifier = Modifier
                    .height(8.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(if (isActive) TealPrimary else DividerGray),
            )
        }
    }
}
