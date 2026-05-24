package com.tualiado.app.ui.screens.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

enum class UserRole { CLIENT, PROFESSIONAL, BOTH }

@HiltViewModel
class RoleSelectionViewModel @Inject constructor() : ViewModel() {
    var selectedRole by mutableStateOf<UserRole?>(null)
        private set

    fun selectRole(role: UserRole) { selectedRole = role }
}
