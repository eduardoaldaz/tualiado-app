package com.tualiado.app.ui.screens.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.PhoneAuthCredential
import com.tualiado.app.data.preferences.UserPreferences
import com.tualiado.app.data.remote.ApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

sealed class PhoneAuthUiState {
    object Idle         : PhoneAuthUiState()
    object Sending      : PhoneAuthUiState()
    object GoogleSigning : PhoneAuthUiState()
    object GoogleSuccess : PhoneAuthUiState()
    data class CodeSent(val verificationId: String, val phone: String) : PhoneAuthUiState()
    data class AutoVerified(val credential: PhoneAuthCredential)       : PhoneAuthUiState()
    data class Error(val message: String)                              : PhoneAuthUiState()
}

@HiltViewModel
class PhoneAuthViewModel @Inject constructor(
    private val prefs: UserPreferences,
    private val apiService: ApiService,
) : ViewModel() {

    var phone by mutableStateOf("")
        private set

    private val _uiState = MutableStateFlow<PhoneAuthUiState>(PhoneAuthUiState.Idle)
    val uiState: StateFlow<PhoneAuthUiState> = _uiState

    fun onPhoneChanged(value: String) {
        if (value.all { it.isDigit() } && value.length <= 10) phone = value
    }

    fun formattedPhone(): String {
        val digits = phone.trimStart('0')
        return "+593$digits"
    }

    fun setSending()                               { _uiState.value = PhoneAuthUiState.Sending }
    fun onCodeSent(vid: String)                    { _uiState.value = PhoneAuthUiState.CodeSent(vid, formattedPhone()) }
    fun onAutoVerified(cred: PhoneAuthCredential)  { _uiState.value = PhoneAuthUiState.AutoVerified(cred) }
    fun onError(msg: String)                       { _uiState.value = PhoneAuthUiState.Error(msg) }
    fun clearError()                               { _uiState.value = PhoneAuthUiState.Idle }
    fun setGoogleSigning()                         { _uiState.value = PhoneAuthUiState.GoogleSigning }

    val isPhoneValid get() = phone.length == 10 && phone.startsWith("09")

    fun onGoogleSignInSuccess(firebaseUser: FirebaseUser) {
        viewModelScope.launch {
            try {
                val uid   = firebaseUser.uid
                val token = firebaseUser.getIdToken(false).await().token ?: ""
                prefs.saveSession(token = token, userId = uid, role = "")
                runCatching {
                    val response = apiService.register()
                    if (response.isSuccessful) {
                        val body = response.body()
                        body?.name?.takeIf { it.isNotBlank() }?.let { prefs.saveUserName(it) }
                        body?.role?.takeIf { it.isNotBlank() }?.let { prefs.saveSession(token, uid, it) }
                    }
                }
            } finally {
                _uiState.value = PhoneAuthUiState.GoogleSuccess
            }
        }
    }
}
