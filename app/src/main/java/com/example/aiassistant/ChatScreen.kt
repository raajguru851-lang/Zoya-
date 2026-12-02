package com.example.aiassistant

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(vm: ChatViewModel) {
    val msgs by vm.messages.collectAsState()
    val listState = rememberLazyListState()
    var input by remember { mutableStateOf("") }
    var keyInput by remember { mutableStateOf("") }

    LaunchedEffect(msgs.size) { if (msgs.isNotEmpty()) listState.animateScrollToItem(msgs.lastIndex) }

    if (vm.apiKey.isEmpty()) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Claude API Key") },
            text = { OutlinedTextField(keyInput, { keyInput = it }, singleLine = true, label = { Text("sk-ant-...") }) },
            confirmButton = { TextButton({ if (keyInput.isNotBlank()) vm.saveKey(keyInput) }) { Text("Save") } }
        )
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).systemBarsPadding().imePadding()) {
        // Header: mode ke hisaab se gradient
        Box(
            Modifier.fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(vm.mode.color, vm.mode.color.copy(alpha = 0.55f))))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(vm.mode.emoji, fontSize = 34.sp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("AI Assistant", color = Color.White, fontSize = 20.sp)
                    Text("${vm.mode.label} mode", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                }
                TextButton({ vm.toggleTheme() }) { Text(if (vm.dark) "☀️" else "🌙", fontSize = 22.sp) }
                TextButton({ vm.clearMemory() }) { Text("🗑️", fontSize = 20.sp) }
            }
        }

        LazyRow(contentPadding = PaddingValues(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(Mode.values().toList()) { m ->
                FilterChip(
                    selected = m == vm.mode, onClick = { vm.setMode(m) },
                    label = { Text("${m.emoji} ${m.label}") }
                )
            }
        }

        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(), state = listState,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(msgs, key = { it.id }) { m ->
                val mine = m.role == "user"
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
                    Surface(
                        color = if (mine) vm.mode.color else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp), shadowElevation = 1.dp,
                        modifier = Modifier.widthIn(max = 300.dp)
                    ) {
                        Text(m.text, Modifier.padding(12.dp),
                            color = if (mine) Color.White else MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
            if (vm.loading) item { Text("Soch raha hoon…", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)) }
            vm.error?.let { e -> item { Text(e, color = Color(0xFFD32F2F), fontSize = 12.sp) } }
        }

        Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                input, { input = it }, Modifier.weight(1f),
                placeholder = { Text("Kuch bolo… ('pro mode' likho to mode badlega)") },
                shape = RoundedCornerShape(24.dp), maxLines = 4
            )
            Spacer(Modifier.width(8.dp))
            Button({ vm.send(input); input = "" }, enabled = !vm.loading) { Text("➤") }
        }
    }
}
