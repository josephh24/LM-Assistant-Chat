package com.example.lmassistant.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lmassistant.viewmodel.ChatViewModel
import com.example.lmassistant.viewmodel.UiMessage
import kotlinx.coroutines.launch

// ─── Colores ────────────────────────────────────────────────────
private val BgDark       = Color(0xFF0D1117)
private val CardDark     = Color(0xFF161B22)
private val TealAccent   = Color(0xFF00C9A7)
private val UserBubble   = Color(0xFF1A6B5A)
private val AiBubble     = Color(0xFF1C2128)
private val TextPrimary  = Color(0xFFE6EDF3)
private val TextMuted    = Color(0xFF8B949E)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(vm: ChatViewModel = viewModel()) {

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var inputText by remember { mutableStateOf("") }

    // Auto-scroll al último mensaje
    LaunchedEffect(vm.messages.size) {
        if (vm.messages.isNotEmpty()) {
            listState.animateScrollToItem(vm.messages.size - 1)
        }
    }

    Scaffold(
        containerColor = BgDark,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "LM Assistant",
                            color = TextPrimary,
                            fontSize = 18.sp
                        )
                        Text(
                            "Powered by LM Studio · IA Local",
                            color = TealAccent,
                            fontSize = 11.sp
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { vm.clearChat() }) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Limpiar chat",
                            tint = TextMuted
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CardDark
                )
            )
        },
        bottomBar = {
            InputBar(
                text = inputText,
                isLoading = vm.isLoading,
                onTextChange = { inputText = it },
                onSend = {
                    if (inputText.isNotBlank()) {
                        vm.sendMessage(inputText.trim())
                        inputText = ""
                        scope.launch {
                            if (vm.messages.isNotEmpty())
                                listState.animateScrollToItem(vm.messages.size - 1)
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (vm.messages.isEmpty()) {
            EmptyState(Modifier.padding(padding))
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(vm.messages) { msg ->
                    MessageBubble(msg)
                }
                if (vm.isLoading) {
                    item { TypingIndicator() }
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(msg: UiMessage) {
    val alignment = if (msg.isUser) Alignment.End else Alignment.Start
    val bubbleColor = if (msg.isUser) UserBubble else AiBubble
    val textColor = TextPrimary
    val cornerShape = if (msg.isUser)
        RoundedCornerShape(16.dp, 4.dp, 16.dp, 16.dp)
    else
        RoundedCornerShape(4.dp, 16.dp, 16.dp, 16.dp)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Text(
            text = if (msg.isUser) "Tú" else "🤖 Asistente",
            fontSize = 11.sp,
            color = if (msg.isUser) TealAccent else TextMuted,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        )
        Box(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .background(bubbleColor, cornerShape)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = msg.text,
                color = textColor,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun TypingIndicator() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(16.dp),
            color = TealAccent,
            strokeWidth = 2.dp
        )
        Spacer(Modifier.width(8.dp))
        Text("El modelo está pensando…", color = TextMuted, fontSize = 12.sp)
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🤖", fontSize = 56.sp)
        Spacer(Modifier.height(16.dp))
        Text("Asistente de IA Local", color = TextPrimary, fontSize = 20.sp)
        Spacer(Modifier.height(8.dp))
        Text(
            "Escribe algo para comenzar.\nEl modelo corre 100% en tu PC.",
            color = TextMuted,
            fontSize = 14.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
private fun InputBar(
    text: String,
    isLoading: Boolean,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit
) {
    Surface(color = CardDark, tonalElevation = 4.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = onTextChange,
                placeholder = { Text("Escribe tu pregunta…", color = TextMuted) },
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = TealAccent,
                    unfocusedBorderColor = Color(0xFF30363D),
                    cursorColor = TealAccent,
                    focusedContainerColor = AiBubble,
                    unfocusedContainerColor = AiBubble,
                ),
                shape = RoundedCornerShape(12.dp),
                maxLines = 4,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend() }),
                enabled = !isLoading
            )
            Spacer(Modifier.width(8.dp))
            FilledIconButton(
                onClick = onSend,
                enabled = text.isNotBlank() && !isLoading,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = TealAccent,
                    disabledContainerColor = Color(0xFF2A3A35)
                )
            ) {
                Icon(
                    Icons.Default.Send,
                    contentDescription = "Enviar",
                    tint = Color(0xFF0D1117)
                )
            }
        }
    }
}
