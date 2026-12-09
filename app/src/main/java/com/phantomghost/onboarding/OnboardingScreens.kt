package com.phantomghost.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private val Night = Color(0xFF090B14)
private val Muted = Color(0xFFAAA6BA)
private val Cyan = Color(0xFF6EE7F9)

@Composable
fun WelcomeScreen(onContinue: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Night, Color(0xFF10112A), Color(0xFF24143D)))).padding(24.dp)) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Surface(Modifier.size(148.dp), shape = CircleShape, color = Color(0xFF6E56CF).copy(alpha = .2f)) {
                Box(contentAlignment = Alignment.Center) { Text("PG", style = MaterialTheme.typography.displayLarge, color = Color(0xFFA78BFA), fontWeight = FontWeight.Bold) }
            }
            Spacer(Modifier.height(30.dp))
            Text("PHANTOM GHOST", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text("A personal AI companion built around your voice, your choices, and your privacy.", textAlign = TextAlign.Center, color = Color(0xFFCBC7DA))
            Spacer(Modifier.height(40.dp))
            Button(onClick = onContinue, modifier = Modifier.fillMaxWidth().height(56.dp)) { Text("CREATE YOUR ACCOUNT") }
            Spacer(Modifier.height(12.dp))
            Text("Offline features depend on your device and downloaded models.", style = MaterialTheme.typography.bodySmall, color = Muted, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun SignUpScreen(
    username: String, email: String, busy: Boolean, message: String?,
    onUsernameChange: (String) -> Unit, onEmailChange: (String) -> Unit,
    onBack: () -> Unit, onCreateAccount: (String) -> Unit
) {
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    val checks = passwordChecks(password)
    val strong = checks.all { it.second }
    val emailValid = android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    val usernameValid = username.trim().length >= 3

    PageScaffold(title = "Create account", subtitle = "Your account will protect your personal assistant setup.", onBack = onBack) {
        OutlinedTextField(username, onUsernameChange, Modifier.fillMaxWidth(), label = { Text("Username") }, singleLine = true)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(email, onEmailChange, Modifier.fillMaxWidth(), label = { Text("Email address") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(password, { password = it }, Modifier.fillMaxWidth(), label = { Text("Password") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
        if (password.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Text(if (strong) "Strong password" else "Password checklist", color = if (strong) Cyan else Muted, style = MaterialTheme.typography.labelLarge)
            checks.forEach { (label, passed) ->
                Text("${if (passed) "✓" else "○"}  $label", color = if (passed) Cyan else Muted, style = MaterialTheme.typography.bodySmall)
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(confirm, { confirm = it }, Modifier.fillMaxWidth(), label = { Text("Confirm password") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
        if (confirm.isNotEmpty() && confirm != password) Text("Passwords do not match", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(16.dp))
        Text("Passwords are sent only to the authentication service and must never be stored in app preferences or logs.", color = Muted, style = MaterialTheme.typography.bodySmall)
        message?.let { Spacer(Modifier.height(12.dp)); Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { onCreateAccount(password); password = ""; confirm = "" },
            enabled = !busy && emailValid && usernameValid && strong && confirm == password,
            modifier = Modifier.fillMaxWidth().height(54.dp)
        ) { if (busy) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) else Text("SEND VERIFICATION CODE") }
    }
}

private fun passwordChecks(password: String): List<Pair<String, Boolean>> = listOf(
    "At least 12 characters" to (password.length >= 12),
    "An uppercase and a lowercase letter" to (password.any(Char::isUpperCase) && password.any(Char::isLowerCase)),
    "At least one number" to password.any(Char::isDigit),
    "At least one symbol" to password.any { !it.isLetterOrDigit() },
    "Avoid common passwords" to (password.lowercase() !in setOf("password123!", "qwerty123456!", "letmein123456!"))
)

@Composable
fun VerifyEmailScreen(email: String, busy: Boolean, message: String?, onBack: () -> Unit, onResend: () -> Unit, onVerify: (String) -> Unit) {
    var code by remember { mutableStateOf("") }
    PageScaffold(title = "Verify your email", subtitle = "Enter the six-digit code sent to $email", onBack = onBack) {
        OutlinedTextField(
            value = code,
            onValueChange = { value -> code = value.filter(Char::isDigit).take(6) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("6-digit verification code") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
        )
        Spacer(Modifier.height(10.dp))
        Text("Codes should expire quickly and can only be verified by the secure server.", color = Muted, style = MaterialTheme.typography.bodySmall)
        message?.let { Spacer(Modifier.height(12.dp)); Text(it, color = if (it.startsWith("A new code")) Cyan else MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        Spacer(Modifier.height(24.dp))
        Button(onClick = { onVerify(code) }, enabled = !busy && code.length == 6, modifier = Modifier.fillMaxWidth().height(54.dp)) {
            if (busy) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) else Text("VERIFY EMAIL")
        }
        TextButton(onClick = onResend, enabled = !busy, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Resend code") }
    }
}

@Composable
fun AssistantSetupScreen(
    ghostName: String, preferredName: String, offlineEnabled: Boolean, voiceSetupSkipped: Boolean,
    onGhostNameChange: (String) -> Unit, onPreferredNameChange: (String) -> Unit,
    onOfflineChange: (Boolean) -> Unit, onVoiceSetupSkippedChange: (Boolean) -> Unit, onFinish: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    val titles = listOf("Name your assistant", "What should it call you?", "Quick settings", "Voice setup")
    PageScaffold(title = titles[step], subtitle = "Setup ${step + 1} of ${titles.size}", onBack = { if (step > 0) step-- }) {
        when (step) {
            0 -> {
                Text("Give your assistant a name. You can change it later.", color = Muted)
                Spacer(Modifier.height(18.dp))
                OutlinedTextField(ghostName, onGhostNameChange, Modifier.fillMaxWidth(), label = { Text("Assistant name") }, singleLine = true)
            }
            1 -> {
                Text("Personalize how your assistant speaks to you.", color = Muted)
                Spacer(Modifier.height(18.dp))
                OutlinedTextField(preferredName, onPreferredNameChange, Modifier.fillMaxWidth(), label = { Text("Your preferred name (optional)") }, singleLine = true)
            }
            2 -> {
                SettingToggle("Offline mode", "Prefer on-device features when available. Downloaded models may be required.", offlineEnabled, onOfflineChange)
                HorizontalDivider(Modifier.padding(vertical = 12.dp))
                Text("Online AI and account features need an internet connection. Offline mode does not imply full capability on every phone.", color = Muted, style = MaterialTheme.typography.bodySmall)
            }
            3 -> {
                Surface(shape = CircleShape, color = Color(0xFF6E56CF).copy(alpha = .18f), modifier = Modifier.size(92.dp).align(Alignment.CenterHorizontally)) {
                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Mic, contentDescription = null, tint = Color(0xFFA78BFA), modifier = Modifier.size(40.dp)) }
                }
                Spacer(Modifier.height(20.dp))
                Text("Voice enrollment is optional", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text("Voice samples are sensitive biometric data. This first version does not record or store a voiceprint. You can skip this and set up voice features later.", color = Muted)
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = voiceSetupSkipped, onCheckedChange = onVoiceSetupSkippedChange)
                    Text("Skip voice setup for now", color = Muted)
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Button(
            onClick = { if (step < titles.lastIndex) step++ else onFinish() },
            enabled = when (step) { 0 -> ghostName.isNotBlank(); 3 -> voiceSetupSkipped; else -> true },
            modifier = Modifier.fillMaxWidth().height(54.dp)
        ) { Text(if (step == titles.lastIndex) "FINISH SETUP" else "CONTINUE") }
        if (step == titles.lastIndex && !voiceSetupSkipped) {
            Text("Voice enrollment will be added with explicit consent and secure on-device handling.", modifier = Modifier.padding(top = 8.dp), color = Muted, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SettingToggle(title: String, detail: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(detail, color = Muted, style = MaterialTheme.typography.bodySmall)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun PageScaffold(title: String, subtitle: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(Night).statusBarsPadding().navigationBarsPadding().padding(horizontal = 24.dp)) {
        IconButton(onClick = onBack, modifier = Modifier.padding(top = 8.dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        }
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(subtitle, color = Muted)
        Spacer(Modifier.height(24.dp))
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), content = content)
        Spacer(Modifier.height(16.dp))
    }
}
