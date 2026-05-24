package com.tualiado.app.ui.screens.auth

import com.google.firebase.auth.PhoneAuthProvider

object PhoneAuthTokenHolder {
    var resendToken: PhoneAuthProvider.ForceResendingToken? = null
}
