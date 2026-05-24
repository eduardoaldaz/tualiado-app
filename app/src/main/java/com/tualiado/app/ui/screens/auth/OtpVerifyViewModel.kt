package com.tualiado.app.ui.screens.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthProvider
import com.tualiado.app.data.preferences.UserPreferences
import com.tualiado.app.data.remote.ApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class OtpUiState {
    object Idle      : OtpUiState()
    object Verifying : OtpUiState()
    object Success   : OtpUiState()
    data class Error(val message: String) : OtpUiState()
}

@HiltViewModel
class OtpVerifyViewModel @Inject constructor(
    private val prefs: UserPreferences,
    private val apiService: ApiService,
) : ViewModel() {

    private val _uiState = MutableStateFlow<OtpUiState>(OtpUiState.Idle)
    val uiState: StateFlow<OtpUiState> = _uiState

    var code by mutableStateOf("")
        private set

    var verificationId by mutableStateOf("")
        private set

    private val _timerSeconds = MutableStateFlow(30)
    val timerSeconds: StateFlow<Int> = _timerSeconds

    private val _canResend = MutableStateFlow(false)
    val canResend: StateFlow<Boolean> = _canResend

    private var timerJob: Job? = null

    init { startTimer() }

    fun initVerificationId(id: String) {
        if (verificationId.isEmpty()) verificationId = id
    }

    fun updateVerificationId(newId: String) {
        verificationId = newId
    }

    fun onCodeChanged(newCode: String) {
        if (newCode.length <= 6 && newCode.all { it.isDigit() }) {
            code = newCode
        }
    }

    fun clearError() {
        if (_uiState.value is OtpUiState.Error) _uiState.value = OtpUiState.Idle
    }

    fun verify() {
        if (code.length != 6) return
        _uiState.value = OtpUiState.Verifying
        val credential = PhoneAuthProvider.getCredential(verificationId, code)
        FirebaseAuth.getInstance().signInWithCredential(credential)
            .addOnSuccessListener { result ->
                viewModelScope.launch {
                    val uid   = result.user?.uid ?: ""
                    val token = result.user?.getIdToken(false)?.result?.token ?: ""
                    prefs.saveSession(token = token, userId = uid, role = "")
                    // Sync with backend — get/create user profile
                    runCatching {
                        val response = apiService.register()
                        if (response.isSuccessful) {
                            val body = response.body()
                            body?.name?.takeIf { it.isNotBlank() }?.let { prefs.saveUserName(it) }
                            body?.role?.takeIf { it.isNotBlank() }?.let { prefs.saveSession(token, uid, it) }
                        }
                    }
                    _uiState.value = OtpUiState.Success
                }
            }
            .addOnFailureListener { e ->
                _uiState.value = OtpUiState.Error(
                    when {
                        e.message?.contains("invalid", ignoreCase = true) == true ->
                            "Código incorrecto. Revisa el SMS e intenta de nuevo."
                        e.message?.contains("expired", ignoreCase = true) == true ->
                            "El código expiró. Solicita uno nuevo."
                        else -> "Algo salió mal. Intenta de nuevo."
                    }
                )
            }
    }

    fun resend(onResend: () -> Unit) {
        if (!_canResend.value) return
        code = ""
        _uiState.value = OtpUiState.Idle
        _canResend.value = false
        startTimer()
        onResend()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            for (i in 30 downTo 0) {
                _timerSeconds.value = i
                if (i == 0) { _canResend.value = true; break }
                delay(1000L)
            }
        }
    }
}
