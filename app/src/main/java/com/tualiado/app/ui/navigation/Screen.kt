package com.tualiado.app.ui.navigation

sealed class Screen(val route: String) {
    // Onboarding flow
    object Splash         : Screen("splash")
    object Onboarding     : Screen("onboarding")

    // Auth flow
    object PhoneAuth      : Screen("phone_auth")
    object OtpVerify      : Screen("otp_verify/{phoneNumber}/{verificationId}") {
        fun createRoute(phoneNumber: String, verificationId: String) =
            "otp_verify/$phoneNumber/${android.net.Uri.encode(verificationId)}"
    }

    // Profile setup flow
    object ProfileSetup   : Screen("profile_setup")
    object CedulaUpload   : Screen("cedula_upload")
    object RoleSelection  : Screen("role_selection")

    object ProfessionalSetup : Screen("professional_setup")

    // Main app
    object Home                : Screen("home")
    object Search              : Screen("search?query={query}") {
        fun createRoute(query: String = "") = "search?query=$query"
    }
    object ProfessionalProfile : Screen("professional/{professionalId}") {
        fun createRoute(id: String) = "professional/$id"
    }
    object CreateRequest : Screen("create_request?professionalId={professionalId}") {
        fun createRoute(professionalId: String = "") = "create_request?professionalId=$professionalId"
    }
    object RequestDetail : Screen("request_detail/{requestId}") {
        fun createRoute(requestId: String) = "request_detail/$requestId"
    }
    object ChatDetail : Screen("chat_detail/{conversationId}") {
        fun createRoute(conversationId: String) = "chat_detail/$conversationId"
    }
    object Notifications : Screen("notifications")
    object RateService : Screen("rate_service/{requestId}") {
        fun createRoute(requestId: String) = "rate_service/$requestId"
    }

    // Professional flow
    object ProfessionalHome : Screen("professional_home")
    object ProRequestDetail : Screen("pro_request_detail/{requestId}") {
        fun createRoute(requestId: String) = "pro_request_detail/$requestId"
    }

    // Shared
    object Help : Screen("help")
}
