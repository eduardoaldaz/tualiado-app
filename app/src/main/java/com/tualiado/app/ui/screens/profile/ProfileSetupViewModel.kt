package com.tualiado.app.ui.screens.profile

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.tualiado.app.data.preferences.UserPreferences
import com.tualiado.app.data.remote.ApiService
import com.tualiado.app.data.remote.UpdateProfileRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class ProfileSetupViewModel @Inject constructor(
    private val prefs: UserPreferences,
    private val apiService: ApiService,
) : ViewModel() {

    var name     by mutableStateOf("")
        private set
    var email    by mutableStateOf("")
        private set
    var photoUri by mutableStateOf<Uri?>(null)
        private set

    private val _saving = MutableStateFlow(false)
    val saving: StateFlow<Boolean> = _saving

    val isNameValid  get() = name.trim().length >= 2
    val isEmailValid get() = email.isBlank() || android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    val canContinue  get() = isNameValid && isEmailValid && photoUri != null

    fun onNameChanged(v: String)  { name  = v }
    fun onEmailChanged(v: String) { email = v }
    fun onPhotoSelected(uri: Uri) { photoUri = uri }

    fun saveProfile(onSuccess: () -> Unit) {
        if (!canContinue || _saving.value) return
        _saving.value = true
        viewModelScope.launch {
            try {
                val trimmedName = name.trim()
                // Update Firebase displayName
                FirebaseAuth.getInstance().currentUser?.let { user ->
                    val req = UserProfileChangeRequest.Builder()
                        .setDisplayName(trimmedName)
                        .build()
                    user.updateProfile(req).await()
                }
                // Save locally
                prefs.saveUserName(trimmedName)
                // Sync with backend (best effort)
                runCatching {
                    apiService.updateMe(UpdateProfileRequest(
                        name  = trimmedName,
                        email = email.trim().takeIf { it.isNotBlank() },
                    ))
                }
            } finally {
                _saving.value = false
                onSuccess()
            }
        }
    }
}
