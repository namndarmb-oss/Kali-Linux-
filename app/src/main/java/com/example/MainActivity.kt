package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.ui.components.TopAppBarKali
import com.example.ui.screens.ArsenalScreen
import com.example.ui.screens.CryptoScreen
import com.example.ui.screens.NetHunterScreen
import com.example.ui.screens.NetOpsScreen
import com.example.ui.screens.TerminalScreen
import com.example.ui.theme.KaliBg
import com.example.ui.theme.KaliCyan
import com.example.ui.theme.KaliLinuxTheme
import com.example.ui.theme.KaliSurface
import com.example.ui.theme.KaliSurfaceVariant
import com.example.viewmodel.KaliViewModel
import com.example.viewmodel.MainTab

class MainActivity : ComponentActivity() {

    private val viewModel: KaliViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KaliLinuxTheme {
                KaliApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun KaliApp(viewModel: KaliViewModel) {
    val language by viewModel.language.collectAsState()
    val currentTab by viewModel.currentTab.collectAsState()
    var isRootMode by remember { mutableStateOf(false) }

    val layoutDirection = if (language == AppLanguage.FA) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Scaffold(
            topBar = {
                TopAppBarKali(
                    language = language,
                    isRoot = isRootMode,
                    onToggleLanguage = { viewModel.toggleLanguage() },
                    onToggleRoot = {
                        isRootMode = !isRootMode
                        viewModel.terminalEngine.isRoot = isRootMode
                    }
                )
            },
            bottomBar = {
                KaliBottomNavigation(
                    currentTab = currentTab,
                    language = language,
                    onSelectTab = { viewModel.setTab(it) }
                )
            },
            containerColor = KaliBg,
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(KaliBg)
            ) {
                when (currentTab) {
                    MainTab.TERMINAL -> {
                        // Ensure Terminal text is strictly LTR for authentic shell formatting
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            TerminalScreen(
                                terminalEngine = viewModel.terminalEngine,
                                language = language,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    MainTab.ARSENAL -> {
                        ArsenalScreen(
                            viewModel = viewModel,
                            language = language,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    MainTab.NETOPS -> {
                        NetOpsScreen(
                            viewModel = viewModel,
                            language = language,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    MainTab.CRYPTO -> {
                        CryptoScreen(
                            viewModel = viewModel,
                            language = language,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    MainTab.NETHUNTER -> {
                        NetHunterScreen(
                            viewModel = viewModel,
                            language = language,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KaliBottomNavigation(
    currentTab: MainTab,
    language: AppLanguage,
    onSelectTab: (MainTab) -> Unit
) {
    NavigationBar(
        containerColor = KaliSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        val tabs = listOf(
            Triple(MainTab.TERMINAL, Icons.Default.Terminal, "nav_terminal"),
            Triple(MainTab.ARSENAL, Icons.Default.Security, "nav_arsenal"),
            Triple(MainTab.NETOPS, Icons.Default.Router, "nav_netops"),
            Triple(MainTab.CRYPTO, Icons.Default.Key, "nav_crypto"),
            Triple(MainTab.NETHUNTER, Icons.Default.School, "nav_nethunter")
        )

        tabs.forEach { (tab, icon, testTag) ->
            val isSelected = currentTab == tab
            NavigationBarItem(
                selected = isSelected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.titleEn,
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = {
                    Text(
                        text = if (language == AppLanguage.FA) tab.titleFa else tab.titleEn,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = KaliBg,
                    selectedTextColor = KaliCyan,
                    indicatorColor = KaliCyan,
                    unselectedIconColor = Color(0xFF64748B),
                    unselectedTextColor = Color(0xFF64748B)
                ),
                modifier = Modifier.testTag(testTag)
            )
        }
    }
}
