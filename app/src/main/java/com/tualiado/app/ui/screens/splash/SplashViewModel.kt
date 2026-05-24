package com.tualiado.app.ui.screens.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.tualiado.app.data.preferences.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class SplashDestination {
    object Loading          : SplashDestination()
    object Onboarding       : SplashDestination()
    object PhoneAuth        : SplashDestination()
    object Home             : SplashDestination()
    object ProfessionalHome : SplashDestination()
}

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val prefs: UserPreferences,
) : ViewModel() {

    private val _destination = MutableStateFlow<SplashDestination>(SplashDestination.Loading)
    val destination: StateFlow<SplashDestination> = _destination

    init {
        viewModelScope.launch {
            // Mínimo 1.5 s para que el splash se vea completo
            delay(2_000)

            val onboardingDone  = prefs.onboardingDone.first()
            val firebaseUser    = FirebaseAuth.getInstance().currentUser
            val role            = prefs.userRole.first()

            _destination.value = when {
                !onboardingDone      -> SplashDestination.Onboarding
                firebaseUser == null -> SplashDestination.PhoneAuth
                role == "PROFESSIONAL" -> SplashDestination.ProfessionalHome
                else                 -> SplashDestination.Home
            }
        }
    }
}
