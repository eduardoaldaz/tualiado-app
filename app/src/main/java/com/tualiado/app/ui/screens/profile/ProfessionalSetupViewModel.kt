package com.tualiado.app.ui.screens.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

data class ServiceCategory(val id: String, val label: String, val emoji: String)

val ALL_CATEGORIES = listOf(
    ServiceCategory("plumbing",       "Plomería",         "🔧"),
    ServiceCategory("electricity",    "Electricidad",     "⚡"),
    ServiceCategory("masonry",        "Albañilería",      "🧱"),
    ServiceCategory("painting",       "Pintura",          "🖌️"),
    ServiceCategory("carpentry",      "Carpintería",      "🪚"),
    ServiceCategory("cleaning",       "Limpieza",         "🧹"),
    ServiceCategory("locksmith",      "Cerrajería",       "🔑"),
    ServiceCategory("ac",             "A/C y Refrigeración", "❄️"),
    ServiceCategory("gardening",      "Jardinería",       "🌿"),
    ServiceCategory("moving",         "Mudanzas",         "📦"),
    ServiceCategory("appliances",     "Electrodomésticos","🔌"),
    ServiceCategory("security",       "Seguridad",        "🛡️"),
)

@HiltViewModel
class ProfessionalSetupViewModel @Inject constructor() : ViewModel() {

    var selectedCategories by mutableStateOf(setOf<String>())
        private set
    var bio by mutableStateOf("")
        private set
    var experienceYears by mutableStateOf("")
        private set

    fun toggleCategory(id: String) {
        selectedCategories = if (id in selectedCategories)
            selectedCategories - id else selectedCategories + id
    }

    fun onBioChanged(v: String) { if (v.length <= 500) bio = v }

    fun onExperienceChanged(v: String) {
        if (v.isEmpty() || (v.all { it.isDigit() } && v.toIntOrNull() ?: 0 <= 60))
            experienceYears = v
    }

    val canCreate get() = selectedCategories.isNotEmpty() && bio.trim().length >= 20
}
