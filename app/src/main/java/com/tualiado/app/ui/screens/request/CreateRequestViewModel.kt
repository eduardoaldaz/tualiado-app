package com.tualiado.app.ui.screens.request

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

enum class UrgencyLevel(val label: String, val emoji: String) {
    LOW("Baja", "🟢"),
    NORMAL("Normal", "🔵"),
    URGENT("Urgente", "🟡"),
    EMERGENCY("Emergencia", "🔴"),
}

enum class ScheduleType(val label: String) {
    ASAP("Lo antes posible"),
    SCHEDULED("Programar fecha"),
}

@HiltViewModel
class CreateRequestViewModel @Inject constructor() : ViewModel() {

    var category      by mutableStateOf("")
        private set
    var title         by mutableStateOf("")
        private set
    var description   by mutableStateOf("")
        private set
    var address       by mutableStateOf("")
        private set
    var urgency       by mutableStateOf(UrgencyLevel.NORMAL)
        private set
    var schedule      by mutableStateOf(ScheduleType.ASAP)
        private set

    fun onCategoryChanged(v: String)    { category = v }
    fun onTitleChanged(v: String)       { if (v.length <= 100) title = v }
    fun onDescriptionChanged(v: String) { if (v.length <= 1000) description = v }
    fun onAddressChanged(v: String)     { address = v }
    fun onUrgencySelected(u: UrgencyLevel)  { urgency = u }
    fun onScheduleSelected(s: ScheduleType) { schedule = s }

    fun initFromProfessional(professionalId: String) {
        // In real app: load professional's categories from repo
        // For now set a default
    }

    val canSubmit get() = title.trim().length >= 5 && description.trim().length >= 10 && address.isNotBlank()
}
