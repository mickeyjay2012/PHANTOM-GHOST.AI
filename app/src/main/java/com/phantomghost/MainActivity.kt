package com.phantomghost

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.phantomghost.ui.theme.PhantomGhostTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PhantomGhostTheme {
                PhantomGhostApp()
            }
        }
    }
}

@Composable
fun PhantomGhostApp() {
    val navController = rememberNavController()
    var ghostName by remember { mutableStateOf("Ghost") }

    NavHost(navController = navController, startDestination = "welcome") {
        composable("welcome") { WelcomeScreen { navController.navigate("setup") } }
        composable("setup") {
            SetupScreen(
                ghostName = ghostName,
                onGhostNameChange = { ghostName = it },
                onContinue = { navController.navigate("chat") }
            )
        }
        composable("chat") { ChatScreen(ghostName) }
    }
}

@Composable
fun WelcomeScreen(onContinue: () -> Unit) {
    val colorStops = arrayOf(
        0.0f to Color(0xFF090B14),
        0.58f to Color(0xFF10112A),
        1.0f to Color(0xFF24143D)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colorStops = colorStops))
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.size(160.dp),
                shape = RoundedCornerShape(80.dp),
                color = Color(0xFF6E56CF).copy(alpha = 0.18f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("PG", style = MaterialTheme.typography.displayLarge, color = Color(0xFFA78BFA))
                }
            }
            Spacer(Modifier.height(32.dp))
            Text("PHANTOM GHOST", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text(
                "Your private, intelligent companion — designed to listen, understand, remember, and act.",
                modifier = Modifier.widthIn(max = 360.dp),
                textAlign = TextAlign.Center,
                color = Color(0xFFCBC7DA)
            )
            Spacer(Modifier.height(40.dp))
            Button(onClick = onContinue, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                Text("BEGIN SETUP")
            }
        }
    }
}

@Composable
fun SetupScreen(ghostName: String, onGhostNameChange: (String) -> Unit, onContinue: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Color(0xFF090B14)).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(72.dp))
        Text("Name your Phantom", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text("Choose a name for your personal AI assistant.", color = Color(0xFFAAA6BA))
        Spacer(Modifier.height(32.dp))
        OutlinedTextField(value = ghostName, onValueChange = onGhostNameChange, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(Modifier.weight(1f))
        Button(onClick = onContinue, enabled = ghostName.isNotBlank(), modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text("CONTINUE")
        }
    }
}

@Composable
fun ChatScreen(ghostName: String) {
    var message by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().background(Color(0xFF090B14))) {
        Text(
            ghostName,
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text("Ready for conversation", color = Color(0xFFAAA6BA))
        }
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {}) { Icon(Icons.Default.Mic, contentDescription = "Voice input", tint = Color(0xFFA78BFA)) }
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Message $ghostName") }
            )
            Spacer(Modifier.width(8.dp))
            FilledIconButton(onClick = { message = "" }, enabled = message.isNotBlank()) {
                Icon(Icons.Default.Send, contentDescription = "Send")
            }
        }
    }
}
