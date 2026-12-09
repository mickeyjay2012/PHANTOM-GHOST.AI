package com.phantomghost

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.phantomghost.auth.AuthRepository
import com.phantomghost.auth.AuthResult
import com.phantomghost.auth.UnconfiguredAuthRepository
import com.phantomghost.onboarding.*
import com.phantomghost.ui.theme.PhantomGhostTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { PhantomGhostTheme { PhantomGhostApp() } }
    }
}

@Composable
fun PhantomGhostApp(authRepository: AuthRepository = UnconfiguredAuthRepository()) {
    val navController = rememberNavController()
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var ghostName by remember { mutableStateOf("Ghost") }
    var preferredName by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var offlineEnabled by remember { mutableStateOf(true) }
    var voiceSetupSkipped by remember { mutableStateOf(true) }

    NavHost(navController = navController, startDestination = "welcome") {
        composable("welcome") {
            WelcomeScreen(onContinue = { navController.navigate("signup") })
        }
        composable("signup") {
            SignUpScreen(
                username = username,
                email = email,
                busy = busy,
                message = error,
                onUsernameChange = { username = it; error = null },
                onEmailChange = { email = it; error = null },
                onBack = { navController.popBackStack() },
                onCreateAccount = { password ->
                    busy = true
                    error = null
                    // Never persist passwords locally. Real registration requires a configured backend.
                    authRepository.requestEmailCode(username.trim(), email.trim(), password) { result ->
                        busy = false
                        when (result) {
                            is AuthResult.CodeSent -> {
                                error = null
                                navController.navigate("verify")
                            }
                            is AuthResult.Failure -> error = result.message
                        }
                    }
                }
            )
        }
        composable("verify") {
            VerifyEmailScreen(
                email = email,
                busy = busy,
                message = error,
                onBack = { navController.popBackStack() },
                onResend = {
                    busy = true
                    authRepository.resendEmailCode(email.trim()) { result ->
                        busy = false
                        error = when (result) {
                            is AuthResult.CodeSent -> "A new code was requested. Check your email."
                            is AuthResult.Failure -> result.message
                        }
                    }
                },
                onVerify = { code ->
                    busy = true
                    error = null
                    authRepository.verifyEmailCode(email.trim(), code) { result ->
                        busy = false
                        when (result) {
                            is AuthResult.CodeSent -> navController.navigate("assistant")
                            is AuthResult.Failure -> error = result.message
                        }
                    }
                }
            )
        }
        composable("assistant") {
            AssistantSetupScreen(
                ghostName = ghostName,
                preferredName = preferredName,
                offlineEnabled = offlineEnabled,
                voiceSetupSkipped = voiceSetupSkipped,
                onGhostNameChange = { ghostName = it },
                onPreferredNameChange = { preferredName = it },
                onOfflineChange = { offlineEnabled = it },
                onVoiceSetupSkippedChange = { voiceSetupSkipped = it },
                onFinish = { navController.navigate("chat") { popUpTo("welcome") { inclusive = true } } }
            )
        }
        composable("chat") { ChatScreen(ghostName = ghostName, preferredName = preferredName) }
    }
}
