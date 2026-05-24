package com.tualiado.app.ui.screens.onboarding

import androidx.annotation.DrawableRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tualiado.app.R
import com.tualiado.app.data.preferences.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingPage(
    @DrawableRes val illustration: Int,
    val title: String,
    val body: String,
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val prefs: UserPreferences,
) : ViewModel() {

    val pages = listOf(
        OnboardingPage(
            illustration = R.drawable.ic_ob_experts,
            title        = "Encuentra profesionales\ncerca de ti",
            body         = "Plomeros, electricistas, albañiles y más. Todos verificados, en Machala y El Oro.",
        ),
        OnboardingPage(
            illustration = R.drawable.ic_ob_verified,
            title        = "Verificados\ny calificados",
            body         = "Cada profesional pasa por verificación de identidad y es calificado por clientes reales.",
        ),
        OnboardingPage(
            illustration = R.drawable.ic_ob_schedule,
            title        = "Solicita y coordina\nfácilmente",
            body         = "Describe tu problema, recibe propuestas y coordina todo desde tu teléfono en minutos.",
        ),
    )

    fun completeOnboarding(onDone: () -> Unit) {
        viewModelScope.launch {
            prefs.setOnboardingDone()
            onDone()
        }
    }
}
