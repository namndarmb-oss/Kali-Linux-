package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KaliToolsData
import com.example.model.AppLanguage
import com.example.model.KaliTool
import com.example.model.ToolCategory
import com.example.ui.components.ToolArsenalGridComponent
import com.example.ui.theme.KaliBg
import com.example.ui.theme.KaliBlue
import com.example.ui.theme.KaliCyan
import com.example.ui.theme.KaliGreen
import com.example.ui.theme.KaliSurface
import com.example.ui.theme.KaliSurfaceSubtle
import com.example.ui.theme.KaliSurfaceVariant
import com.example.viewmodel.KaliViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArsenalScreen(
    viewModel: KaliViewModel,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val selectedTool by viewModel.selectedTool.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(KaliBg)
    ) {
        ToolArsenalGridComponent(
            isPersianLanguage = language == AppLanguage.FA,
            onToolSelected = { tool -> viewModel.selectTool(tool) },
            onRunToolInTerminal = { cmd -> viewModel.executeInTerminal(cmd) }
        )

        // Modal Sheet for Tool Details and Command Builder
        if (selectedTool != null) {
            ModalBottomSheet(
                onDismissRequest = { viewModel.selectTool(null) },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = KaliSurface
            ) {
                ToolDetailContent(
                    tool = selectedTool!!,
                    language = language,
                    onClose = { viewModel.selectTool(null) },
                    onCopy = { text -> viewModel.copyToClipboard(text) },
                    onRunInTerminal = { cmd ->
                        viewModel.selectTool(null)
                        viewModel.executeInTerminal(cmd)
                    }
                )
            }
        }
    }
}

@Composable
fun CategoryChip(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = if (isSelected) KaliCyan else KaliSurfaceVariant,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.padding(end = 8.dp)
    ) {
        Text(
            text = title,
            color = if (isSelected) KaliBg else Color(0xFFCBD5E1),
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun ToolCard(
    tool: KaliTool,
    language: AppLanguage,
    onClick: () -> Unit,
    onRunTerminal: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("tool_card_${tool.id}"),
        colors = CardDefaults.cardColors(containerColor = KaliSurface),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tool.name,
                    color = KaliCyan,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(KaliBlue.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (language == AppLanguage.FA) tool.category.titleFa else tool.category.titleEn,
                        color = KaliBlue,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (language == AppLanguage.FA) tool.summaryFa else tool.summaryEn,
                color = Color(0xFF94A3B8),
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Syntax preview bar
            Surface(
                color = KaliBg,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tool.syntax,
                        color = KaliGreen,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.weight(1f)
                    )

                    Row {
                        IconButton(
                            onClick = { onRunTerminal(tool.sampleCommands.firstOrNull()?.command ?: tool.id) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Run in Terminal",
                                tint = KaliCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ToolDetailContent(
    tool: KaliTool,
    language: AppLanguage,
    onClose: () -> Unit,
    onCopy: (String) -> Unit,
    onRunInTerminal: (String) -> Unit
) {
    var targetHost by remember { mutableStateOf("192.168.1.1") }
    val activeFlags = remember { mutableStateMapOf<String, Boolean>() }

    val builtCommand = remember(targetHost, activeFlags.toMap()) {
        val selectedFlagsStr = tool.commonFlags.filter { activeFlags[it.flag] == true }
            .joinToString(" ") { flag ->
                if (flag.param.isNotEmpty()) "${flag.flag} ${flag.defaultValue.ifEmpty { "value" }}"
                else flag.flag
            }
        val flagsPart = if (selectedFlagsStr.isNotEmpty()) " $selectedFlagsStr" else ""
        "${tool.id}$flagsPart $targetHost".trim()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tool.name,
                    color = KaliCyan,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                IconButton(onClick = onClose) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (language == AppLanguage.FA) tool.fullDescriptionFa else tool.fullDescriptionEn,
                color = Color(0xFFE2E8F0),
                fontSize = 14.sp,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Interactive Command Builder Box
            Text(
                text = if (language == AppLanguage.FA) "ساخت دستور سفارشی (Command Builder):" else "Interactive Command Builder:",
                color = KaliGreen,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = targetHost,
                onValueChange = { targetHost = it },
                label = { Text(if (language == AppLanguage.FA) "آدرس هدف یا پارامتر اصلی" else "Target Host / Main Param") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = KaliCyan,
                    unfocusedBorderColor = KaliSurfaceVariant,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (language == AppLanguage.FA) "انتخاب پارامترها و فلگ‌ها:" else "Select Options & Flags:",
                color = Color(0xFF94A3B8),
                fontSize = 13.sp
            )
        }

        items(tool.commonFlags) { flag ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        activeFlags[flag.flag] = !(activeFlags[flag.flag] ?: false)
                    }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = activeFlags[flag.flag] == true,
                    onCheckedChange = { activeFlags[flag.flag] = it },
                    colors = CheckboxDefaults.colors(checkedColor = KaliCyan)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = "${flag.flag} ${flag.param}".trim(),
                        color = KaliCyan,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (language == AppLanguage.FA) flag.descFa else flag.descEn,
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))

            // Live generated command result
            Surface(
                color = KaliBg,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = if (language == AppLanguage.FA) "دستور نهایی آماده اجرا:" else "Generated Command:",
                        color = Color(0xFF64748B),
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = builtCommand,
                        color = KaliGreen,
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        OutlinedButton(
                            onClick = { onCopy(builtCommand) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = KaliCyan)
                        ) {
                            Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (language == AppLanguage.FA) "کپی" else "Copy")
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = { onRunInTerminal(builtCommand) },
                            colors = ButtonDefaults.buttonColors(containerColor = KaliCyan, contentColor = KaliBg)
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Run", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (language == AppLanguage.FA) "اجرا در ترمینال" else "Run in Shell")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Sample Commands
            Text(
                text = if (language == AppLanguage.FA) "دستورات نمونه و سناریوهای کاربردی:" else "Practical Scenarios & Examples:",
                color = KaliCyan,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        items(tool.sampleCommands) { sample ->
            Surface(
                color = KaliSurfaceSubtle,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = if (language == AppLanguage.FA) sample.titleFa else sample.titleEn,
                        color = Color(0xFFCBD5E1),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = sample.command,
                        color = KaliGreen,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = if (language == AppLanguage.FA) "کپی" else "Copy",
                            color = KaliCyan,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .clickable { onCopy(sample.command) }
                                .padding(4.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (language == AppLanguage.FA) "اجرا در شل" else "Run in Shell",
                            color = KaliBlue,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .clickable { onRunInTerminal(sample.command) }
                                .padding(4.dp)
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}
