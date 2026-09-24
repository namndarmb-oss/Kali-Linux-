package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.UnfoldLess
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.NetHunterData
import com.example.model.NetHunterCategory
import com.example.model.NetHunterGuideItem
import com.example.ui.theme.KaliBg
import com.example.ui.theme.KaliBlue
import com.example.ui.theme.KaliCyan
import com.example.ui.theme.KaliGreen
import com.example.ui.theme.KaliSurface
import com.example.ui.theme.KaliSurfaceSubtle
import com.example.ui.theme.KaliSurfaceVariant

/**
 * A comprehensive NetHunter Guide component that displays step-by-step documentation
 * in an expandable list format, allowing users to toggle through guides on
 * Installation, Configuration, and Kernel Management.
 */
@Composable
fun NetHunterGuideComponent(
    modifier: Modifier = Modifier,
    isPersianLanguage: Boolean = false,
    onRunInTerminal: (String) -> Unit = {},
    onCopyCommand: (String) -> Unit = {}
) {
    var selectedCategory by remember { mutableStateOf(NetHunterCategory.INSTALLATION) }
    var searchQuery by remember { mutableStateOf("") }
    val clipboardManager = LocalClipboardManager.current

    // Map to track expanded states for each guide item ID
    val expandedStates = remember { mutableStateMapOf<String, Boolean>() }

    val filteredItems = remember(selectedCategory, searchQuery) {
        NetHunterData.guideItems.filter { item ->
            val matchCategory = item.category == selectedCategory
            val matchQuery = searchQuery.isBlank() ||
                    item.titleEn.contains(searchQuery, ignoreCase = true) ||
                    item.titleFa.contains(searchQuery, ignoreCase = true) ||
                    item.summaryEn.contains(searchQuery, ignoreCase = true) ||
                    item.summaryFa.contains(searchQuery, ignoreCase = true) ||
                    item.commands.any { it.contains(searchQuery, ignoreCase = true) }
            matchCategory && matchQuery
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KaliBg)
            .testTag("nethunter_guide_component")
    ) {
        // --- 1. Category Selector Navigation (Installation / Configuration / Kernel Management) ---
        TabRow(
            selectedTabIndex = selectedCategory.ordinal,
            containerColor = KaliSurface,
            contentColor = KaliCyan,
            indicator = { tabPositions ->
                SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedCategory.ordinal]),
                    color = KaliCyan
                )
            },
            modifier = Modifier.testTag("nethunter_guide_categories_tabrow")
        ) {
            NetHunterCategory.values().forEach { category ->
                val isSelected = selectedCategory == category
                Tab(
                    selected = isSelected,
                    onClick = { selectedCategory = category },
                    icon = {
                        Icon(
                            imageVector = when (category) {
                                NetHunterCategory.INSTALLATION -> Icons.Default.Download
                                NetHunterCategory.CONFIGURATION -> Icons.Default.Settings
                                NetHunterCategory.KERNEL_MANAGEMENT -> Icons.Default.Memory
                            },
                            contentDescription = category.titleEn,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    text = {
                        Text(
                            text = if (isPersianLanguage) category.titleFa else category.titleEn,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1
                        )
                    },
                    modifier = Modifier.testTag("guide_tab_${category.name.lowercase()}")
                )
            }
        }

        // --- 2. Search & Controls Bar ---
        Surface(
            color = KaliSurfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = if (isPersianLanguage) "جستجو در راهنما و دستورات..." else "Search guide & commands...",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp
                        )
                    },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = KaliCyan, modifier = Modifier.size(18.dp))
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
                        .height(44.dp)
                        .testTag("guide_search_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KaliCyan,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Toggle Expand All / Collapse All button
                IconButton(
                    onClick = {
                        val anyExpanded = filteredItems.any { expandedStates[it.id] == true }
                        filteredItems.forEach { item ->
                            expandedStates[item.id] = !anyExpanded
                        }
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(KaliSurface)
                        .testTag("toggle_expand_all_button")
                ) {
                    val anyExpanded = filteredItems.any { expandedStates[it.id] == true }
                    Icon(
                        imageVector = if (anyExpanded) Icons.Default.UnfoldLess else Icons.Default.UnfoldMore,
                        contentDescription = "Expand or Collapse All",
                        tint = KaliCyan,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // --- 3. Expandable Documentation List ---
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp)
                .testTag("nethunter_guide_expandable_list")
        ) {
            item {
                Spacer(modifier = Modifier.height(10.dp))
                // Category Header Banner Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = KaliSurface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Image(
                            painter = painterResource(id = R.drawable.img_kali_banner),
                            contentDescription = "NetHunter Banner",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(95.dp)
                                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = if (isPersianLanguage) selectedCategory.titleFa else selectedCategory.titleEn,
                                    color = KaliCyan,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = when (selectedCategory) {
                                        NetHunterCategory.INSTALLATION -> if (isPersianLanguage) "راه‌اندازی کامل کالی لینوکس روی گوشی" else "Complete rootfs setup & Termux integration"
                                        NetHunterCategory.CONFIGURATION -> if (isPersianLanguage) "دسکتاپ گرافیکی، صدا، دیتابیس و حملات HID" else "Desktop KeX, sound, DB & USB attack vectors"
                                        NetHunterCategory.KERNEL_MANAGEMENT -> if (isPersianLanguage) "درایورهای وای‌فای، مانیتورینگ و فلش TWRP" else "Wi-Fi injection, custom kernels & OTG gadgets"
                                    },
                                    color = Color(0xFF94A3B8),
                                    fontSize = 12.sp
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(KaliCyan.copy(alpha = 0.2f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${filteredItems.size} " + if (isPersianLanguage) "مرحله" else "Guides",
                                    color = KaliCyan,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Step items rendered in expandable list format
            items(filteredItems, key = { it.id }) { item ->
                val isExpanded = expandedStates[item.id] == true
                ExpandableGuideCard(
                    item = item,
                    isExpanded = isExpanded,
                    isPersian = isPersianLanguage,
                    onToggle = {
                        expandedStates[item.id] = !isExpanded
                    },
                    onCopyCommand = { cmd ->
                        clipboardManager.setText(AnnotatedString(cmd))
                        onCopyCommand(cmd)
                    },
                    onRunCommand = onRunInTerminal
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

/**
 * An individual expandable card for each documentation step.
 */
@Composable
fun ExpandableGuideCard(
    item: NetHunterGuideItem,
    isExpanded: Boolean,
    isPersian: Boolean,
    onToggle: () -> Unit,
    onCopyCommand: (String) -> Unit,
    onRunCommand: (String) -> Unit
) {
    val arrowRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "arrow_rotation"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onToggle() }
            .testTag("guide_item_${item.id}"),
        colors = CardDefaults.cardColors(containerColor = KaliSurface),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row (Clickable for Expand / Collapse)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Step Number Bubble
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(if (isExpanded) KaliCyan else KaliSurfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${item.stepNumber}",
                            color = if (isExpanded) KaliBg else KaliCyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isPersian) item.titleFa else item.titleEn,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = if (isPersian) item.summaryFa else item.summaryEn,
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }

                // Tag and Arrow
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(KaliBlue.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = item.tag,
                            color = KaliBlue,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Toggle expand",
                        tint = if (isExpanded) KaliCyan else Color.Gray,
                        modifier = Modifier
                            .size(22.dp)
                            .rotate(arrowRotation)
                    )
                }
            }

            // Expandable Content Body
            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                ) {
                    // Detailed bullet steps
                    val detailedList = if (isPersian) item.detailedStepsFa else item.detailedStepsEn
                    detailedList.forEach { stepText ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "• ",
                                color = KaliCyan,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stepText,
                                color = Color(0xFFCBD5E1),
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }

                    // Terminal Commands block
                    if (item.commands.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (isPersian) "دستورات قابل اجرا در ترمینال:" else "Executable Commands:",
                            color = KaliGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        item.commands.forEach { command ->
                            Surface(
                                color = KaliBg,
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = command,
                                        color = KaliGreen,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace,
                                        modifier = Modifier.weight(1f)
                                    )

                                    Row {
                                        IconButton(
                                            onClick = { onCopyCommand(command) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ContentCopy,
                                                contentDescription = "Copy command",
                                                tint = KaliCyan,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }

                                        IconButton(
                                            onClick = { onRunCommand(command) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = "Run in Terminal",
                                                tint = KaliGreen,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Tips Box
                    val tips = if (isPersian) item.tipsFa else item.tipsEn
                    if (tips.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        tips.forEach { tip ->
                            Surface(
                                color = KaliSurfaceSubtle,
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lightbulb,
                                        contentDescription = "Tip",
                                        tint = Color(0xFFFFB703),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = tip,
                                        color = Color(0xFFFFB703),
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    }

                    // Warning Box if any
                    val warning = if (isPersian) item.warningFa else item.warningEn
                    if (warning != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            color = Color(0xFFFF3B69).copy(alpha = 0.15f),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Warning",
                                    tint = Color(0xFFFF3B69),
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = warning,
                                    color = Color(0xFFFF3B69),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
