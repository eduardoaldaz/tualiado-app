package com.tualiado.app.ui.screens.profile

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class CedulaUploadViewModel @Inject constructor() : ViewModel() {

    var cedula by mutableStateOf("")
        private set

    var fotoFrontal by mutableStateOf<Uri?>(null)
        private set

    var fotoTrasera by mutableStateOf<Uri?>(null)
        private set

    var selfieUri by mutableStateOf<Uri?>(null)
        private set

    val isCedulaValid: Boolean get() {
        if (cedula.length != 10 || !cedula.all { it.isDigit() }) return false
        val digits = cedula.map { it.digitToInt() }
        val provincia = cedula.take(2).toInt()
        if (provincia < 1 || provincia > 24) return false
        val coefs = listOf(2, 1, 2, 1, 2, 1, 2, 1, 2)
        val suma = coefs.zip(digits.take(9)).sumOf { (c, d) ->
            val r = c * d; if (r >= 10) r - 9 else r
        }
        val verificador = if (suma % 10 == 0) 0 else 10 - (suma % 10)
        return verificador == digits[9]
    }

    val canSubmit get() = isCedulaValid && fotoFrontal != null && fotoTrasera != null && selfieUri != null

    fun onCedulaChanged(v: String) {
        if (v.length <= 10 && v.all { it.isDigit() }) cedula = v
    }

    fun onFotoFrontalSelected(uri: Uri) { fotoFrontal = uri }
    fun onFotoTraseraSelected(uri: Uri) { fotoTrasera = uri }
    fun onSelfieSelected(uri: Uri)      { selfieUri = uri }
}
