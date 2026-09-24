package com.example.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.example.model.AppLanguage
import com.example.terminal.KaliTerminalEngine
import com.example.ui.components.InteractiveTerminalEmulator
import kotlinx.coroutines.launch

@Composable
fun TerminalScreen(
    terminalEngine: KaliTerminalEngine,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val lines by terminalEngine.lines.collectAsState()
    val isExecuting by terminalEngine.isExecuting.collectAsState()
    val commandHistory by terminalEngine.commandHistory.collectAsState()
    val scope = rememberCoroutineScope()

    val quickCommands = listOf(
        "help",
        "neofetch",
        "nmap 127.0.0.1",
        "ifconfig",
        "ping 8.8.8.8",
        "whoami",
        "ls -la",
        "curl https://api.ipify.org",
        "msfconsole",
        "hashid 5f4dcc3b5aa765d61d8327deb882cf99",
        "cat /etc/os-release",
        "clear"
    )

    InteractiveTerminalEmulator(
        lines = lines,
        onExecuteCommand = { cmd ->
            scope.launch {
                terminalEngine.executeCommand(cmd)
            }
        },
        modifier = modifier.fillMaxSize(),
        prompt = terminalEngine.getPrompt(),
        isExecuting = isExecuting,
        onInterrupt = {
            scope.launch {
                terminalEngine.executeCommand("^C")
            }
        },
        onClear = {
            scope.launch {
                terminalEngine.executeCommand("clear")
            }
        },
        commandHistory = commandHistory,
        quickSuggestions = quickCommands,
        terminalTitle = "zsh 5.9 (${if (terminalEngine.isRoot) "root" else "kali"}@mobile: ${terminalEngine.currentDir})",
        enableToolbar = true,
        inputPlaceholder = if (language == AppLanguage.FA) "دستور کالی را بنویسید (مثلاً nmap, ping, ifconfig)..." else "Enter Kali command (e.g. nmap, ping, ifconfig)..."
    )
}
