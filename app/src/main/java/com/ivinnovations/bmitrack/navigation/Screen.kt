package com.ivinnovations.bmitrack.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPassword : Screen("forgot_password")
    object Onboarding : Screen("onboarding")
    object Dashboard : Screen("dashboard")
    object History : Screen("history")
    object Profiles : Screen("profiles")
    object AddEditProfile : Screen("add_edit_profile?profileId={profileId}") {
        fun createRoute(profileId: String? = null) = "add_edit_profile?profileId=${profileId ?: ""}"
    }
    object Settings : Screen("settings")
}
