package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.GradleCategory
import com.example.data.GradleFileItem
import com.example.data.GradleStructureData
import com.example.ui.theme.KaliBg
import com.example.ui.theme.KaliBlue
import com.example.ui.theme.KaliCyan
import com.example.ui.theme.KaliGreen
import com.example.ui.theme.KaliSurface
import com.example.ui.theme.KaliSurfaceVariant

@Composable
fun GradleStructureViewer(
    isPersianLanguage: Boolean = true,
    onRunInTerminal: (String) -> Unit,
    onCopyPath: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<GradleCategory?>(null) }

    val filteredItems = remember(searchQuery, selectedCategory) {
        GradleStructureData.allItems.filter { item ->
            val matchesCategory = selectedCategory == null || item.category == selectedCategory
            val matchesSearch = searchQuery.isBlank() ||
                    item.path.contains(searchQuery, ignoreCase = true) ||
                    item.titleEn.contains(searchQuery, ignoreCase = true) ||
                    item.titleFa.contains(searchQuery, ignoreCase = true) ||
                    item.descriptionEn.contains(searchQuery, ignoreCase = true) ||
                    item.descriptionFa.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KaliBg)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("gradle_structure_viewer")
    ) {
        // Header title banner
        Card(
            colors = CardDefaults.cardColors(containerColor = KaliSurface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(KaliCyan.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Folder,
                            contentDescription = "Gradle Structure",
                            tint = KaliCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isPersianLanguage) "ساختار و معماری فایل‌های Gradle" else "Gradle & Project Build Architecture",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPersianLanguage) "مرجع کامل فایل‌های ریشه، پوشه gradle، کش‌ها و مسیرهای سیستم" else "Comprehensive reference of root scripts, wrapper, caches & system paths",
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    text = if (isPersianLanguage) "جستجوی فایل، پوشه یا توضیحات..." else "Search files, paths, or description...",
                    fontSize = 12.sp,
                    color = Color.Gray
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
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear search",
                            tint = Color.Gray,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = KaliCyan,
                unfocusedBorderColor = KaliSurfaceVariant,
                focusedContainerColor = KaliSurface,
                unfocusedContainerColor = KaliSurface,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
                .testTag("gradle_search_field")
        )

        // Category Filter Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
        ) {
            item {
                CategoryChip(
                    title = if (isPersianLanguage) "همه (${GradleStructureData.allItems.size})" else "All (${GradleStructureData.allItems.size})",
                    isSelected = selectedCategory == null,
                    onClick = { selectedCategory = null }
                )
            }
            items(GradleCategory.entries.toTypedArray()) { cat ->
                val count = GradleStructureData.allItems.count { it.category == cat }
                CategoryChip(
                    title = "${if (isPersianLanguage) cat.titleFa else cat.titleEn} ($count)",
                    isSelected = selectedCategory == cat,
                    onClick = { selectedCategory = cat }
                )
            }
        }

        // Item Count Bar
        Text(
            text = if (isPersianLanguage) "${filteredItems.size} آیتم یافت شد" else "${filteredItems.size} items listed",
            color = KaliCyan,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        // List of Gradle Items
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("gradle_items_list")
        ) {
            items(filteredItems, key = { it.path }) { item ->
                GradleItemCard(
                    item = item,
                    isPersianLanguage = isPersianLanguage,
                    onRunInTerminal = onRunInTerminal,
                    onCopyPath = onCopyPath
                )
            }
        }
    }
}

@Composable
private fun CategoryChip(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = if (isSelected) KaliCyan else KaliSurface,
        shape = RoundedCornerShape(8.dp),
        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, KaliSurfaceVariant)
    ) {
        Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
            Text(
                text = title,
                color = if (isSelected) KaliBg else Color.LightGray,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
fun GradleItemCard(
    item: GradleFileItem,
    isPersianLanguage: Boolean,
    onRunInTerminal: (String) -> Unit,
    onCopyPath: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = KaliSurface),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, KaliSurfaceVariant.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
            .testTag("gradle_item_${item.path}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Path Row with Icon
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = if (item.isDirectory) Icons.Default.Folder else Icons.Default.Description,
                    contentDescription = if (item.isDirectory) "Directory" else "File",
                    tint = if (item.isDirectory) KaliBlue else KaliCyan,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = item.path,
                    color = KaliCyan,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                // Copy Path Action
                IconButton(
                    onClick = { onCopyPath(item.path) },
                    modifier = Modifier
                        .size(30.dp)
                        .testTag("copy_path_${item.path}")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy Path",
                        tint = Color.Gray,
                        modifier = Modifier.size(15.dp)
                    )
                }

                // Run/Explore in Terminal Action
                IconButton(
                    onClick = {
                        val cmd = if (item.isDirectory) "ls -la ${item.path}" else "cat ${item.path}"
                        onRunInTerminal(cmd)
                    },
                    modifier = Modifier
                        .size(30.dp)
                        .testTag("terminal_explore_${item.path}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Terminal,
                        contentDescription = "Explore in Terminal",
                        tint = KaliGreen,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Title
            Text(
                text = if (isPersianLanguage) item.titleFa else item.titleEn,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(3.dp))

            // Description
            Text(
                text = if (isPersianLanguage) item.descriptionFa else item.descriptionEn,
                color = Color.LightGray.copy(alpha = 0.85f),
                fontSize = 11.sp,
                lineHeight = 16.sp
            )

            // Sensitive or Ignored badge
            if (item.isSensitiveOrIgnored) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(Color(0xFF331A00), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Ignored/Private",
                        tint = Color(0xFFFFB703),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isPersianLanguage) "در .gitignore قرار دارد / فایل محلی یا کش" else "Ignored in .gitignore / Local or cache only",
                        color = Color(0xFFFFB703),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
