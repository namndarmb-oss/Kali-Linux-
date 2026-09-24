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
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.model.AppLanguage
import com.example.model.NetInterfaceInfo
import com.example.model.PortScanResult
import com.example.ui.components.LiveNetworkScanner
import com.example.ui.components.WebSecurityAuditorComponent
import com.example.ui.theme.KaliBg
import com.example.ui.theme.KaliBlue
import com.example.ui.theme.KaliCyan
import com.example.ui.theme.KaliGreen
import com.example.ui.theme.KaliSurface
import com.example.ui.theme.KaliSurfaceVariant
import com.example.viewmodel.KaliViewModel

@Composable
fun NetOpsScreen(
    viewModel: KaliViewModel,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    val tabTitles = if (language == AppLanguage.FA) {
        listOf("پویشگر زنده", "اسکنر پورت", "بازرس وب (Auditor)", "کارت‌های شبکه", "پینگ و DNS")
    } else {
        listOf("Live Scanner", "Port Scanner", "Web Auditor", "Network Interfaces", "Ping & DNS")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KaliBg)
    ) {
        // Sub-Tab Navigation
        TabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = KaliSurface,
            contentColor = KaliCyan,
            indicator = { tabPositions ->
                SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedSubTab]),
                    color = KaliCyan
                )
            }
        ) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = selectedSubTab == index,
                    onClick = { selectedSubTab = index },
                    text = {
                        Text(
                            text = title,
                            fontSize = 11.sp,
                            fontWeight = if (selectedSubTab == index) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1
                        )
                    }
                )
            }
        }

        when (selectedSubTab) {
            0 -> LiveNetworkScanner(
                isPersianLanguage = language == AppLanguage.FA,
                onPortScanRequest = { ip ->
                    viewModel.setScanTarget(ip)
                    selectedSubTab = 1
                },
                onDeviceSelected = { device ->
                    viewModel.setScanTarget(device.ip)
                }
            )
            1 -> PortScannerTab(viewModel, language)
            2 -> WebSecurityAuditorComponent(
                isPersianLanguage = language == AppLanguage.FA
            )
            3 -> InterfacesTab(viewModel, language)
            4 -> PingDnsTab(viewModel, language)
        }
    }
}

@Composable
fun PortScannerTab(viewModel: KaliViewModel, language: AppLanguage) {
    val target by viewModel.scanTarget.collectAsState()
    val portsInput by viewModel.scanPortsInput.collectAsState()
    val isScanning by viewModel.isScanningPorts.collectAsState()
    val progress by viewModel.scanProgress.collectAsState()
    val results by viewModel.scanResults.collectAsState()

    val presets = listOf(
        Pair("Top 10", "21, 22, 23, 25, 80, 110, 143, 443, 3306, 8080"),
        Pair("Web Only", "80, 443, 8080, 8443, 8888"),
        Pair("Databases", "1433, 1521, 3306, 5432, 6379, 27017"),
        Pair("Remote Admin", "22, 23, 3389, 5900, 5901")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
            .testTag("port_scanner_view")
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = KaliSurface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (language == AppLanguage.FA) "اسکنر زنده پورت‌ها (Nmap Native Engine)" else "Live TCP Port Scanner (Nmap Engine)",
                        color = KaliCyan,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = target,
                        onValueChange = { viewModel.setScanTarget(it) },
                        label = { Text(if (language == AppLanguage.FA) "آدرس IP یا دامنه هدف" else "Target IP or Domain") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("scan_target_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = KaliCyan,
                            unfocusedBorderColor = KaliSurfaceVariant,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = portsInput,
                        onValueChange = { viewModel.setScanPorts(it) },
                        label = { Text(if (language == AppLanguage.FA) "پورت‌های هدف (جدا شده با کاما)" else "Target Ports (comma separated)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("scan_ports_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = KaliCyan,
                            unfocusedBorderColor = KaliSurfaceVariant,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Preset Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        presets.forEach { (name, ports) ->
                            Surface(
                                onClick = { viewModel.setScanPorts(ports) },
                                color = KaliSurfaceVariant,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.padding(end = 6.dp)
                            ) {
                                Text(
                                    text = name,
                                    color = KaliCyan,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { viewModel.startPortScan() },
                        enabled = !isScanning && target.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = KaliCyan, contentColor = KaliBg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("start_scan_button")
                    ) {
                        if (isScanning) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = KaliBg, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (language == AppLanguage.FA) "در حال اسکن..." else "Scanning...")
                        } else {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Start Scan")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (language == AppLanguage.FA) "شروع اسکن پورت‌ها" else "Launch Port Scan", fontWeight = FontWeight.Bold)
                        }
                    }

                    if (isScanning) {
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth(),
                            color = KaliGreen
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (results.isNotEmpty()) {
                val openCount = results.count { it.isOpen }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (language == AppLanguage.FA) "نتایج اسکن (${results.size} پورت بررسی شد):" else "Scan Results (${results.size} ports checked):",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$openCount Open",
                        color = if (openCount > 0) KaliGreen else Color.Gray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        items(results) { res ->
            PortResultCard(res, language)
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
fun PortResultCard(result: PortScanResult, language: AppLanguage) {
    Surface(
        color = KaliSurface,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (result.isOpen) KaliGreen else Color(0xFF64748B))
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Port ${result.port}/tcp",
                        color = if (result.isOpen) KaliCyan else Color(0xFFCBD5E1),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = result.service,
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (result.isOpen) KaliGreen.copy(alpha = 0.2f) else Color.DarkGray.copy(alpha = 0.4f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (result.isOpen) "OPEN" else "CLOSED",
                        color = if (result.isOpen) KaliGreen else Color.Gray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${result.responseTimeMs} ms",
                    color = Color(0xFF64748B),
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun InterfacesTab(viewModel: KaliViewModel, language: AppLanguage) {
    val interfaces by viewModel.networkInterfaces.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
            .testTag("interfaces_view")
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (language == AppLanguage.FA) "کارت‌های شبکه و اطلاعات IP دستگاه:" else "Device Network Interfaces & IP Info:",
                    color = KaliCyan,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                IconButton(onClick = { viewModel.refreshNetworkInterfaces() }) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Refresh", tint = KaliCyan)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }

        items(interfaces) { iface ->
            InterfaceCard(iface, language)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun InterfaceCard(iface: NetInterfaceInfo, language: AppLanguage) {
    Card(
        colors = CardDefaults.cardColors(containerColor = KaliSurface),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Router, contentDescription = "Interface", tint = KaliCyan)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = iface.name,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (iface.isUp) KaliGreen.copy(alpha = 0.2f) else Color.Red.copy(alpha = 0.2f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (iface.isUp) "UP" else "DOWN",
                        color = if (iface.isUp) KaliGreen else Color.Red,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            iface.ipAddresses.forEach { ip ->
                Text(
                    text = "• IP: $ip",
                    color = KaliGreen,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            if (iface.macAddress != "N/A") {
                Text(
                    text = "• MAC: ${iface.macAddress}",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Text(
                text = "• MTU: ${iface.mtu} | Loopback: ${iface.isLoopback}",
                color = Color(0xFF64748B),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun PingDnsTab(viewModel: KaliViewModel, language: AppLanguage) {
    val pingHost by viewModel.pingHostInput.collectAsState()
    val isPinging by viewModel.isPinging.collectAsState()
    val pingResult by viewModel.pingResultText.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = KaliSurface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = if (language == AppLanguage.FA) "آزمایش پینگ زنده و DNS" else "Live Ping & DNS Inspector",
                    color = KaliCyan,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = pingHost,
                    onValueChange = { viewModel.setPingHost(it) },
                    label = { Text(if (language == AppLanguage.FA) "آدرس سرور یا دامنه (مثلاً 8.8.8.8 یا google.com)" else "Host / Domain") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KaliCyan,
                        unfocusedBorderColor = KaliSurfaceVariant,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { viewModel.startPingTest() },
                        enabled = !isPinging && pingHost.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = KaliCyan, contentColor = KaliBg),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isPinging) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = KaliBg, strokeWidth = 2.dp)
                        } else {
                            Text(if (language == AppLanguage.FA) "ارسال پینگ" else "Send Ping")
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = { viewModel.executeInTerminal("whois $pingHost") },
                        colors = ButtonDefaults.buttonColors(containerColor = KaliBlue, contentColor = Color.White),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (language == AppLanguage.FA) "Whois در شل" else "Whois in Shell")
                    }
                }

                if (pingResult.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = KaliBg,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = pingResult,
                            color = KaliGreen,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }
    }
}
