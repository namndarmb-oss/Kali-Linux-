package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LineType
import com.example.model.TerminalLine
import com.example.ui.theme.KaliBg
import com.example.ui.theme.KaliBlue
import com.example.ui.theme.KaliCyan
import com.example.ui.theme.KaliGreen
import com.example.ui.theme.KaliSurface
import com.example.ui.theme.KaliSurfaceVariant
import com.example.ui.theme.KaliTermBg
import com.example.ui.theme.KaliTermMuted
import com.example.ui.theme.KaliTermPrompt
import com.example.ui.theme.KaliTermText
import com.example.ui.theme.KaliTermWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * An interactive, customizable terminal emulator component for executing shell commands,
 * with a scrollable text output window, ANSI-styled lines, virtual key row,
 * command history navigation, and integrated input field.
 */
@Composable
fun InteractiveTerminalEmulator(
    lines: List<TerminalLine>,
    onExecuteCommand: (String) -> Unit,
    modifier: Modifier = Modifier,
    prompt: String = "┌──(kali㉿nethunter)-[~]\n└─$ ",
    isExecuting: Boolean = false,
    onInterrupt: () -> Unit = {},
    onClear: () -> Unit = {},
    commandHistory: List<String> = emptyList(),
    quickSuggestions: List<String> = listOf("help", "neofetch", "nmap 127.0.0.1", "ping 8.8.8.8", "ifconfig", "clear"),
    terminalTitle: String = "zsh 5.9 (PTY /dev/pts/0)",
    enableToolbar: Boolean = true,
    inputPlaceholder: String = "Enter command (e.g. nmap, ping, ifconfig)..."
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    var inputText by remember { mutableStateOf("") }
    var currentDraft by remember { mutableStateOf("") }
    var historyIndex by remember { mutableIntStateOf(-1) }
    var fontSizeSp by remember { mutableFloatStateOf(13f) }
    var filterQuery by remember { mutableStateOf("") }
    var isSearchVisible by remember { mutableStateOf(false) }
    var justCopied by remember { mutableStateOf(false) }

    val cycleHistoryUp: () -> Unit = {
        if (commandHistory.isNotEmpty()) {
            if (historyIndex == -1) {
                currentDraft = inputText
                historyIndex = commandHistory.size - 1
                inputText = commandHistory[historyIndex]
            } else if (historyIndex > 0) {
                historyIndex--
                inputText = commandHistory[historyIndex]
            }
        }
    }

    val cycleHistoryDown: () -> Unit = {
        if (commandHistory.isNotEmpty() && historyIndex != -1) {
            if (historyIndex < commandHistory.size - 1) {
                historyIndex++
                inputText = commandHistory[historyIndex]
            } else {
                historyIndex = -1
                inputText = currentDraft
            }
        }
    }

    val handleExecuteCommand: (String) -> Unit = { cmd ->
        val trimmed = cmd.trim()
        if (trimmed.isNotEmpty() && !isExecuting) {
            inputText = ""
            currentDraft = ""
            historyIndex = -1
            onExecuteCommand(trimmed)
        }
    }

    LaunchedEffect(justCopied) {
        if (justCopied) {
            delay(2000)
            justCopied = false
        }
    }

    // Auto-scroll when new lines appear if user is near bottom
    val isScrolledToBottom by remember {
        derivedStateOf {
            val totalItems = listState.layoutInfo.totalItemsCount
            if (totalItems == 0) true
            else {
                val lastVisibleItemIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                lastVisibleItemIndex >= totalItems - 2
            }
        }
    }

    LaunchedEffect(lines.size) {
        if (lines.isNotEmpty()) {
            listState.animateScrollToItem(lines.size - 1)
        }
    }

    val displayedLines = remember(lines, filterQuery) {
        if (filterQuery.isBlank()) lines
        else lines.filter { it.text.contains(filterQuery, ignoreCase = true) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KaliTermBg)
            .testTag("interactive_terminal_emulator")
    ) {
        // --- 1. Terminal Header Toolbar ---
        Surface(
            color = KaliSurface,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: Status and Title
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isExecuting) KaliCyan else KaliGreen)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = terminalTitle,
                        color = KaliTermMuted,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Right: Actions (Search, Zoom, Clear, Copy All)
                if (enableToolbar) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { isSearchVisible = !isSearchVisible },
                            modifier = Modifier.size(28.dp).testTag("terminal_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search Output",
                                tint = if (isSearchVisible) KaliCyan else Color.Gray,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                if (fontSizeSp > 10f) fontSizeSp -= 1f
                            },
                            modifier = Modifier.size(28.dp).testTag("terminal_zoom_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ZoomOut,
                                contentDescription = "Zoom Out",
                                tint = Color.Gray,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                if (fontSizeSp < 18f) fontSizeSp += 1f
                            },
                            modifier = Modifier.size(28.dp).testTag("terminal_zoom_in_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ZoomIn,
                                contentDescription = "Zoom In",
                                tint = Color.Gray,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                val fullText = lines.joinToString("\n") { it.text }
                                clipboardManager.setText(AnnotatedString(fullText))
                            },
                            modifier = Modifier.size(28.dp).testTag("terminal_copy_all_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy All",
                                tint = Color.Gray,
                                modifier = Modifier.size(15.dp)
                            )
                        }

                        IconButton(
                            onClick = onClear,
                            modifier = Modifier.size(28.dp).testTag("terminal_clear_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Clear Terminal",
                                tint = Color(0xFFFF5555),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Output Filter Bar (Search within terminal output)
        AnimatedVisibility(visible = isSearchVisible) {
            Surface(
                color = KaliSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = filterQuery,
                        onValueChange = { filterQuery = it },
                        placeholder = { Text("Filter terminal lines (grep)...", fontSize = 12.sp, color = Color.Gray) },
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .testTag("terminal_filter_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = KaliCyan,
                            unfocusedBorderColor = Color.DarkGray,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    if (filterQuery.isNotEmpty()) {
                        IconButton(onClick = { filterQuery = "" }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear search", tint = Color.Gray)
                        }
                    }
                }
            }
        }

        // --- 2. Scrollable Output Text Area ---
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            SelectionContainer(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("terminal_scrollable_output")
                ) {
                    items(displayedLines, key = { it.id }) { line ->
                        TerminalOutputLineItem(
                            line = line,
                            fontSizeSp = fontSizeSp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                }
            }

            // Prominent 'Copy to Clipboard' Button inside Output Area
            if (lines.isNotEmpty()) {
                Surface(
                    onClick = {
                        val textToCopy = if (filterQuery.isNotBlank()) {
                            displayedLines.joinToString("\n") { it.text }
                        } else {
                            lines.joinToString("\n") { it.text }
                        }
                        clipboardManager.setText(AnnotatedString(textToCopy))
                        justCopied = true
                        Toast.makeText(context, "Command output copied to clipboard", Toast.LENGTH_SHORT).show()
                    },
                    color = KaliSurface.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(8.dp),
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.dp, if (justCopied) KaliGreen.copy(alpha = 0.7f) else KaliCyan.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 8.dp, end = 10.dp)
                        .testTag("copy_to_clipboard_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = if (justCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                            contentDescription = "Copy to Clipboard",
                            tint = if (justCopied) KaliGreen else KaliCyan,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (justCopied) "Copied!" else "Copy to Clipboard",
                            color = if (justCopied) KaliGreen else KaliCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            // Floating Jump-to-Bottom Button if user scrolled up
            if (!isScrolledToBottom && lines.isNotEmpty()) {
                Surface(
                    onClick = {
                        scope.launch {
                            listState.animateScrollToItem(lines.size - 1)
                        }
                    },
                    color = KaliCyan.copy(alpha = 0.9f),
                    shape = CircleShape,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 10.dp)
                        .size(36.dp)
                        .testTag("terminal_scroll_bottom_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Scroll to bottom",
                            tint = KaliBg,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // --- 3. Virtual Keys & Suggestion Chips Row ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(KaliSurfaceVariant)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 5.dp)
                .testTag("terminal_quick_keys_row"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // TAB auto-complete
            TerminalKeyButton("TAB") {
                if (inputText.isNotEmpty()) {
                    val candidate = quickSuggestions.firstOrNull { it.startsWith(inputText, ignoreCase = true) }
                    if (candidate != null) inputText = candidate
                }
            }

            // Ctrl+C interrupt
            TerminalKeyButton("Ctrl+C", textColor = Color(0xFFFF5555)) {
                onInterrupt()
            }

            // History Up
            TerminalKeyButton(
                label = "↑",
                modifier = Modifier.testTag("terminal_quick_up_button")
            ) {
                cycleHistoryUp()
            }

            // History Down
            TerminalKeyButton(
                label = "↓",
                modifier = Modifier.testTag("terminal_quick_down_button")
            ) {
                cycleHistoryDown()
            }

            // Special shell characters
            listOf("|", "/", "-", "&", ">").forEach { ch ->
                TerminalKeyButton(ch) {
                    inputText += if (inputText.isNotEmpty() && !inputText.endsWith(" ")) " $ch " else "$ch "
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Quick suggestion commands
            quickSuggestions.forEach { cmd ->
                Surface(
                    onClick = {
                        handleExecuteCommand(cmd)
                    },
                    color = KaliSurface,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.padding(end = 6.dp).height(26.dp)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cmd,
                            color = KaliTermText,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        // --- 4. Shell Command Input Field & History Controls ---
        Surface(
            color = KaliSurface,
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                // Command History Index Indicator
                if (historyIndex != -1 && commandHistory.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 3.dp, start = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "HISTORY [${historyIndex + 1}/${commandHistory.size}]: ↑ / ↓ to cycle",
                            color = KaliGreen,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Prompt label
                    Text(
                        text = if (prompt.contains("#")) "# " else "$ ",
                        color = if (prompt.contains("#")) Color(0xFFFF3B69) else KaliCyan,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 17.sp,
                        modifier = Modifier.padding(start = 4.dp, end = 2.dp)
                    )

                    // Text Field for Command with Hardware/Virtual Keyboard Arrow Navigation
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = inputPlaceholder,
                                color = KaliTermMuted,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        },
                        textStyle = TextStyle(
                            color = KaliTermWhite,
                            fontSize = 14.sp,
                            fontFamily = FontFamily.Monospace
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .onPreviewKeyEvent { event ->
                                if (event.type == KeyEventType.KeyDown) {
                                    when (event.key) {
                                        Key.DirectionUp -> {
                                            cycleHistoryUp()
                                            true
                                        }
                                        Key.DirectionDown -> {
                                            cycleHistoryDown()
                                            true
                                        }
                                        else -> false
                                    }
                                } else false
                            }
                            .testTag("terminal_command_input_field"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Send,
                            autoCorrectEnabled = false
                        ),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                handleExecuteCommand(inputText)
                            }
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = KaliCyan,
                            unfocusedBorderColor = KaliSurfaceVariant,
                            focusedContainerColor = KaliTermBg,
                            unfocusedContainerColor = KaliTermBg,
                            cursorColor = KaliCyan
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    // Dedicated Arrow Up & Down History Navigation Buttons
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        IconButton(
                            onClick = { cycleHistoryUp() },
                            enabled = commandHistory.isNotEmpty(),
                            modifier = Modifier
                                .size(24.dp)
                                .testTag("terminal_history_up_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowUpward,
                                contentDescription = "History Up",
                                tint = if (commandHistory.isNotEmpty()) KaliCyan else Color.DarkGray,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        IconButton(
                            onClick = { cycleHistoryDown() },
                            enabled = commandHistory.isNotEmpty() && historyIndex != -1,
                            modifier = Modifier
                                .size(24.dp)
                                .testTag("terminal_history_down_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowDownward,
                                contentDescription = "History Down",
                                tint = if (commandHistory.isNotEmpty() && historyIndex != -1) KaliCyan else Color.DarkGray,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Execute Button
                    IconButton(
                        onClick = {
                            handleExecuteCommand(inputText)
                        },
                        enabled = !isExecuting && inputText.isNotBlank(),
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (inputText.isNotBlank() && !isExecuting) KaliCyan else KaliSurfaceVariant)
                            .testTag("terminal_execute_button")
                    ) {
                        if (isExecuting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = KaliCyan,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Execute Command",
                                tint = if (inputText.isNotBlank()) KaliBg else Color.Gray,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Renders individual styled terminal output lines.
 */
@Composable
fun TerminalOutputLineItem(
    line: TerminalLine,
    fontSizeSp: Float
) {
    val (color, weight) = when (line.type) {
        LineType.INPUT -> Pair(KaliTermPrompt, FontWeight.SemiBold)
        LineType.BANNER -> Pair(KaliCyan, FontWeight.Normal)
        LineType.SUCCESS -> Pair(KaliGreen, FontWeight.Normal)
        LineType.ERROR -> Pair(Color(0xFFFF3B69), FontWeight.Medium)
        LineType.INFO -> Pair(KaliBlue, FontWeight.Normal)
        LineType.SYSTEM -> Pair(Color(0xFFFFB703), FontWeight.Bold)
        LineType.OUTPUT -> Pair(KaliTermWhite, FontWeight.Normal)
    }

    Text(
        text = line.text,
        color = color,
        fontSize = fontSizeSp.sp,
        fontFamily = FontFamily.Monospace,
        fontWeight = weight,
        lineHeight = (fontSizeSp + 5).sp
    )
}

/**
 * Virtual keyboard toolbar key button.
 */
@Composable
fun TerminalKeyButton(
    label: String,
    textColor: Color = KaliCyan,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = KaliSurface,
        shape = RoundedCornerShape(4.dp),
        modifier = modifier
            .padding(end = 5.dp)
            .height(26.dp)
            .testTag("key_btn_$label")
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = textColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}
