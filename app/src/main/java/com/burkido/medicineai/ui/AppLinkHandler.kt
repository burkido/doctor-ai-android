package com.burkido.medicineai.ui

import android.net.Uri
import androidx.navigation.NavController
import com.burkido.auth.presentation.register.navigation.navigateToRegister
import com.burkido.auth.presentation.setpassword.navigation.navigateToResetPassword
import com.burkido.auth.presentation.verification.navigation.navigateToVerification

class AppLinkHandler(private val navController: NavController) {

    companion object {
        const val VERIFICATION_PATH = "/doctor/verify/"
        const val DOCTOR_REGISTER_PATH = "/doctor/register/"
        const val PASSWORD_RESET_PATH = "/doctor/reset-password/"
    }

    fun handleAppLink(uri: Uri?) {
        uri ?: return

        val path = uri.path ?: return

        when {
            path.startsWith(VERIFICATION_PATH) -> {
                val token = uri.lastPathSegment
                navController.navigateToVerification(token = token)
            }

            path.startsWith(DOCTOR_REGISTER_PATH) -> {
                val pathSegments = uri.pathSegments
                if (pathSegments.size >= 4) {
                    val inviterId = pathSegments[2]
                    val inviteCode = pathSegments[3]
                    navController.navigateToRegister(inviterId = inviterId, inviteCode = inviteCode)
                }
            }

            path.startsWith(PASSWORD_RESET_PATH) -> {
                val token = uri.lastPathSegment
                navController.navigateToResetPassword(token = token)
            }
        }
    }
}