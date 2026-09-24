package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KaliToolsData
import com.example.model.KaliTool
import com.example.model.ToolCategory
import com.example.ui.theme.KaliBg
import com.example.ui.theme.KaliBlue
import com.example.ui.theme.KaliCyan
import com.example.ui.theme.KaliGreen
import com.example.ui.theme.KaliSurface
import com.example.ui.theme.KaliSurfaceSubtle
import com.example.ui.theme.KaliSurfaceVariant
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * A Tool Arsenal library component showcasing a grid of cybersecurity tools
 * (such as Nmap, Metasploit, Aircrack-ng, SQLMap, Wireshark, John the Ripper, etc.)
 * with brief descriptions, categories, command previews, and a dedicated 'Run' button
 * for each to simulate tool execution.
 */
@Composable
fun ToolArsenalGridComponent(
    modifier: Modifier = Modifier,
    isPersianLanguage: Boolean = false,
    onToolSelected: (KaliTool) -> Unit = {},
    onRunToolInTerminal: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<ToolCategory?>(null) }
    var isGridView by remember { mutableStateOf(true) }

    // Map to track simulated execution states per tool id
    val runningStates = remember { mutableStateMapOf<String, Boolean>() }

    val filteredTools = remember(searchQuery, selectedCategory) {
        KaliToolsData.tools.filter { tool ->
            val matchCat = selectedCategory == null || tool.category == selectedCategory
            val matchQuery = searchQuery.isBlank() ||
                    tool.name.contains(searchQuery, ignoreCase = true) ||
                    tool.id.contains(searchQuery, ignoreCase = true) ||
                    tool.summaryEn.contains(searchQuery, ignoreCase = true) ||
                    tool.summaryFa.contains(searchQuery, ignoreCase = true)
            matchCat && matchQuery
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KaliBg)
            .testTag("tool_arsenal_component")
    ) {
        // --- 1. Top Controls Bar: Search & View Toggle ---
        Surface(
            color = KaliSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = if (isPersianLanguage) "جستجوی زرادخانه ابزارها (Nmap, Metasploit, ...)" else "Search Tool Arsenal (Nmap, Metasploit, ...)",
                                color = Color(0xFF64748B),
                                fontSize = 12.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = KaliCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Clear", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("arsenal_search_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = KaliCyan,
                            unfocusedBorderColor = KaliSurfaceVariant,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // Grid / List Toggle Button
                    IconButton(
                        onClick = { isGridView = !isGridView },
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(KaliSurfaceVariant)
                            .testTag("toggle_grid_list_button")
                    ) {
                        Icon(
                            imageVector = if (isGridView) Icons.Default.ViewList else Icons.Default.GridView,
                            contentDescription = if (isGridView) "Switch to List View" else "Switch to Grid View",
                            tint = KaliCyan,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Category Chips Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .testTag("arsenal_categories_row"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text(if (isPersianLanguage) "همه ابزارها" else "All Tools", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = KaliCyan.copy(alpha = 0.25f),
                            selectedLabelColor = KaliCyan
                        ),
                        modifier = Modifier.padding(end = 6.dp)
                    )

                    ToolCategory.values().forEach { category ->
                        val isSelected = selectedCategory == category
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = if (isSelected) null else category },
                            label = {
                                Text(
                                    text = if (isPersianLanguage) category.titleFa else category.titleEn,
                                    fontSize = 11.sp
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = getCategoryIcon(category),
                                    contentDescription = category.titleEn,
                                    modifier = Modifier.size(14.dp),
                                    tint = if (isSelected) KaliCyan else Color.Gray
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = KaliCyan.copy(alpha = 0.25f),
                                selectedLabelColor = KaliCyan
                            ),
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                }
            }
        }

        // --- 2. Grid or List of Cybersecurity Tools ---
        if (filteredTools.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.Search, contentDescription = "No tools", tint = Color.Gray, modifier = Modifier.size(40.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (isPersianLanguage) "ابزاری با این مشخصات یافت نشد" else "No matching tools found in the arsenal",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )
                }
            }
        } else if (isGridView) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                contentPadding = PaddingValues(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("tool_arsenal_grid")
            ) {
                items(filteredTools, key = { it.id }) { tool ->
                    val isRunning = runningStates[tool.id] == true
                    ArsenalGridCard(
                        tool = tool,
                        isPersian = isPersianLanguage,
                        isRunning = isRunning,
                        onClick = { onToolSelected(tool) },
                        onRun = {
                            scope.launch {
                                runningStates[tool.id] = true
                                val defaultCmd = tool.sampleCommands.firstOrNull()?.command ?: "${tool.id} --help"
                                Toast.makeText(
                                    context,
                                    if (isPersianLanguage) "شبیه‌سازی اجرای ${tool.name} در ترمینال..." else "Simulating ${tool.name} in Terminal...",
                                    Toast.LENGTH_SHORT
                                ).show()
                                delay(600)
                                onRunToolInTerminal(defaultCmd)
                                runningStates[tool.id] = false
                            }
                        }
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("tool_arsenal_list")
            ) {
                items(filteredTools, key = { it.id }) { tool ->
                    val isRunning = runningStates[tool.id] == true
                    ArsenalListCard(
                        tool = tool,
                        isPersian = isPersianLanguage,
                        isRunning = isRunning,
                        onClick = { onToolSelected(tool) },
                        onRun = {
                            scope.launch {
                                runningStates[tool.id] = true
                                val defaultCmd = tool.sampleCommands.firstOrNull()?.command ?: "${tool.id} --help"
                                Toast.makeText(
                                    context,
                                    if (isPersianLanguage) "شبیه‌سازی اجرای ${tool.name}..." else "Simulating ${tool.name}...",
                                    Toast.LENGTH_SHORT
                                ).show()
                                delay(600)
                                onRunToolInTerminal(defaultCmd)
                                runningStates[tool.id] = false
                            }
                        }
                    )
                }
            }
        }
    }
}

/**
 * Card item for Grid representation of each security tool.
 */
@Composable
fun ArsenalGridCard(
    tool: KaliTool,
    isPersian: Boolean,
    isRunning: Boolean,
    onClick: () -> Unit,
    onRun: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("tool_arsenal_card_${tool.id}"),
        colors = CardDefaults.cardColors(containerColor = KaliSurface),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, KaliSurfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            // Header: Category Icon + Category Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(KaliCyan.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = getCategoryIcon(tool.category),
                        contentDescription = tool.category.titleEn,
                        tint = KaliCyan,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(KaliBlue.copy(alpha = 0.2f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (isPersian) tool.category.titleFa else tool.category.titleEn,
                        color = KaliBlue,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Tool Name
            Text(
                text = tool.name,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Brief Description
            Text(
                text = if (isPersian) tool.summaryFa else tool.summaryEn,
                color = Color(0xFF94A3B8),
                fontSize = 11.sp,
                lineHeight = 15.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.height(45.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Executable command hint
            val sampleCmd = tool.sampleCommands.firstOrNull()?.command ?: tool.syntax
            Surface(
                color = KaliBg,
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = sampleCmd.lines().first(),
                    color = KaliGreen,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Prominent 'Run' Button to simulate tool execution
            Button(
                onClick = onRun,
                enabled = !isRunning,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRunning) KaliSurfaceVariant else KaliCyan,
                    contentColor = KaliBg
                ),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .testTag("run_tool_button_${tool.id}")
            ) {
                if (isRunning) {
                    CircularProgressIndicator(modifier = Modifier.size(14.dp), color = KaliCyan, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPersian) "در حال اجرا..." else "Running...",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = KaliCyan
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Run Tool",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isPersian) "شبیه‌سازی اجرا" else "Run Tool",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * Card item for List representation of each security tool.
 */
@Composable
fun ArsenalListCard(
    tool: KaliTool,
    isPersian: Boolean,
    isRunning: Boolean,
    onClick: () -> Unit,
    onRun: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("tool_arsenal_card_${tool.id}"),
        colors = CardDefaults.cardColors(containerColor = KaliSurface),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, KaliSurfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(KaliCyan.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getCategoryIcon(tool.category),
                    contentDescription = tool.category.titleEn,
                    tint = KaliCyan,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = tool.name,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(KaliBlue.copy(alpha = 0.2f))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = if (isPersian) tool.category.titleFa else tool.category.titleEn,
                            color = KaliBlue,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = if (isPersian) tool.summaryFa else tool.summaryEn,
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onRun,
                enabled = !isRunning,
                colors = ButtonDefaults.buttonColors(
                    containerColor = KaliCyan,
                    contentColor = KaliBg
                ),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier
                    .height(34.dp)
                    .testTag("run_tool_button_${tool.id}")
            ) {
                if (isRunning) {
                    CircularProgressIndicator(modifier = Modifier.size(14.dp), color = KaliBg, strokeWidth = 2.dp)
                } else {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Run Tool",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isPersian) "اجرا" else "Run",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * Returns a high-quality relevant icon for each Kali tool category.
 */
fun getCategoryIcon(category: ToolCategory): ImageVector {
    return when (category) {
        ToolCategory.INFO_GATHERING -> Icons.Default.Search
        ToolCategory.VULN_ANALYSIS -> Icons.Default.BugReport
        ToolCategory.WEB_APPS -> Icons.Default.Security
        ToolCategory.PASSWORD_ATTACKS -> Icons.Default.Lock
        ToolCategory.WIRELESS_ATTACKS -> Icons.Default.Wifi
        ToolCategory.REVERSE_ENGINEERING -> Icons.Default.Code
        ToolCategory.EXPLOITATION -> Icons.Default.Terminal
        ToolCategory.SNIFFING_SPOOFING -> Icons.Default.Visibility
        ToolCategory.POST_EXPLOITATION -> Icons.Default.Terminal
        ToolCategory.FORENSICS -> Icons.Default.Security
        ToolCategory.STRESS_TESTING -> Icons.Default.Memory
        ToolCategory.HARDWARE_HACKING -> Icons.Default.Memory
        ToolCategory.REPORTING -> Icons.Default.Security
        ToolCategory.CRYPTOGRAPHY -> Icons.Default.Lock
    }
}
