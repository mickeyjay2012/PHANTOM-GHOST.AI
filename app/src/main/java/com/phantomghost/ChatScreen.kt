package com.phantomghost

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun ChatScreen(ghostName: String, preferredName: String) {
    var message by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(Color(0xFF090B14)).statusBarsPadding().navigationBarsPadding()) {
        Text(ghostName, Modifier.fillMaxWidth().padding(20.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text("${if (preferredName.isBlank()) "Hello" else "Hello, $preferredName"}. Your assistant is ready for setup.", modifier = Modifier.padding(24.dp), textAlign = TextAlign.Center, color = Color(0xFFAAA6BA))
        }
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {}) { Icon(Icons.Default.Mic, contentDescription = "Voice input", tint = Color(0xFFA78BFA)) }
            OutlinedTextField(value = message, onValueChange = { message = it }, modifier = Modifier.weight(1f), placeholder = { Text("Message $ghostName") })
            Spacer(Modifier.width(8.dp))
            FilledIconButton(onClick = { message = "" }, enabled = message.isNotBlank()) { Icon(Icons.Default.Send, contentDescription = "Send") }
        }
    }
}
