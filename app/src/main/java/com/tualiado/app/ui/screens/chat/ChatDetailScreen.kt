package com.tualiado.app.ui.screens.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.tualiado.app.ui.theme.*

@Composable
fun ChatDetailScreen(
    conversationId: String,
    navController: NavController,
) {
    val conv = MOCK_CONVERSATIONS.find { it.id == conversationId } ?: MOCK_CONVERSATIONS.first()

    var messageText by remember { mutableStateOf("") }
    var messages    by remember { mutableStateOf(conv.messages) }
    val listState   = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Column(modifier = Modifier.fillMaxSize().background(AppBackground)) {
        // ── Header ────────────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(TealDark, TealPrimary)))
                .padding(top = 48.dp, bottom = 12.dp, start = 8.dp, end = 16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, null, tint = SurfaceWhite)
                }

                Box {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier         = Modifier.size(40.dp).clip(CircleShape).background(SurfaceWhite.copy(alpha = 0.25f)),
                    ) {
                        Text(conv.professionalInitials, style = MaterialTheme.typography.labelLarge, color = SurfaceWhite, fontWeight = FontWeight.Bold)
                    }
                    if (conv.isOnline) {
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(CircleShape)
                                .background(SuccessGreen)
                                .align(Alignment.BottomEnd),
                        )
                    }
                }

                Spacer(Modifier.width(10.dp))

                Column {
                    Text(conv.professionalName, style = MaterialTheme.typography.titleMedium, color = SurfaceWhite, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (conv.isOnline) "En línea" else "Desconectado",
                        style  = MaterialTheme.typography.bodySmall,
                        color  = SurfaceWhite.copy(alpha = 0.8f),
                        fontSize = 12.sp,
                    )
                }
            }
        }

        // ── Request context banner ────────────────────────────────────────────
        Surface(color = GreenSoft) {
            Row(
                modifier          = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Build, null, tint = TealPrimary, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(conv.requestTitle, style = MaterialTheme.typography.labelSmall, color = TealPrimary, fontSize = 11.sp)
            }
        }

        // ── Messages ──────────────────────────────────────────────────────────
        LazyColumn(
            state           = listState,
            contentPadding  = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier        = Modifier.weight(1f),
        ) {
            items(messages, key = { it.id }) { msg ->
                MessageBubble(msg)
            }
        }

        // ── Input row ─────────────────────────────────────────────────────────
        Surface(color = SurfaceWhite, shadowElevation = 4.dp) {
            Row(
                modifier          = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value           = messageText,
                    onValueChange   = { messageText = it },
                    placeholder     = { Text("Escribe un mensaje…", color = TextHint, fontSize = 14.sp) },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction      = ImeAction.Send,
                    ),
                    keyboardActions = KeyboardActions(onSend = {
                        if (messageText.isNotBlank()) {
                            val newMsg = ChatMessage(
                                id     = "m${messages.size + 1}",
                                text   = messageText.trim(),
                                isSent = true,
                                time   = "ahora",
                            )
                            messages    = messages + newMsg
                            messageText = ""
                        }
                    }),
                    shape    = RoundedCornerShape(24.dp),
                    colors   = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = TealPrimary,
                        unfocusedBorderColor = DividerGray,
                        focusedTextColor     = CarbonText,
                        unfocusedTextColor   = CarbonText,
                    ),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                    modifier  = Modifier.weight(1f),
                    maxLines  = 4,
                )

                Spacer(Modifier.width(8.dp))

                val canSend = messageText.isNotBlank()
                IconButton(
                    onClick  = {
                        if (canSend) {
                            val newMsg = ChatMessage(
                                id     = "m${messages.size + 1}",
                                text   = messageText.trim(),
                                isSent = true,
                                time   = "ahora",
                            )
                            messages    = messages + newMsg
                            messageText = ""
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (canSend) TealPrimary else DividerGray),
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Send, null, tint = SurfaceWhite, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

// ── Message bubble ─────────────────────────────────────────────────────────────

@Composable
private fun MessageBubble(msg: ChatMessage) {
    val bubbleColor = if (msg.isSent) TealPrimary else SurfaceWhite
    val textColor   = if (msg.isSent) SurfaceWhite else CarbonText
    val timeColor   = if (msg.isSent) SurfaceWhite.copy(alpha = 0.7f) else TextHint
    val shape       = RoundedCornerShape(
        topStart    = 16.dp,
        topEnd      = 16.dp,
        bottomStart = if (msg.isSent) 16.dp else 4.dp,
        bottomEnd   = if (msg.isSent) 4.dp  else 16.dp,
    )

    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.isSent) Arrangement.End else Arrangement.Start,
    ) {
        Surface(
            color           = bubbleColor,
            shape           = shape,
            shadowElevation = if (msg.isSent) 0.dp else 1.dp,
            modifier        = Modifier.widthIn(max = 280.dp),
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = textColor, lineHeight = 20.sp)
                Spacer(Modifier.height(2.dp))
                Text(
                    msg.time,
                    style    = MaterialTheme.typography.labelSmall,
                    color    = timeColor,
                    fontSize = 10.sp,
                    modifier = Modifier.align(Alignment.End),
                )
            }
        }
    }
}
