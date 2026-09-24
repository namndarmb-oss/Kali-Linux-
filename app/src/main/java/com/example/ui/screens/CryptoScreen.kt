package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.PayloadsData
import com.example.model.AppLanguage
import com.example.model.ReverseShellPayload
import com.example.ui.theme.KaliBg
import com.example.ui.theme.KaliBlue
import com.example.ui.theme.KaliCyan
import com.example.ui.theme.KaliGreen
import com.example.ui.theme.KaliSurface
import com.example.ui.theme.KaliSurfaceVariant
import com.example.util.CryptoUtils
import com.example.viewmodel.KaliViewModel

@Composable
fun CryptoScreen(
    viewModel: KaliViewModel,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    val tabTitles = if (language == AppLanguage.FA) {
        listOf("تولید و تحلیل هش", "پی‌لود و شل معکوس", "رمزگشایی و انکودر", "آنالیز پسورد")
    } else {
        listOf("Hashes", "Reverse Shells", "Encoders", "Password Audit")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KaliBg)
    ) {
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
                            fontSize = 12.sp,
                            fontWeight = if (selectedSubTab == index) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        when (selectedSubTab) {
            0 -> HashTab(viewModel, language)
            1 -> ReverseShellTab(viewModel, language)
            2 -> EncodersTab(viewModel, language)
            3 -> PasswordAuditTab(language)
        }
    }
}

@Composable
fun HashTab(viewModel: KaliViewModel, language: AppLanguage) {
    val input by viewModel.cryptoInputText.collectAsState()
    var hashToIdentify by remember { mutableStateOf("") }

    val md5 = remember(input) { CryptoUtils.hash(input, "MD5") }
    val sha1 = remember(input) { CryptoUtils.hash(input, "SHA-1") }
    val sha256 = remember(input) { CryptoUtils.hash(input, "SHA-256") }
    val sha512 = remember(input) { CryptoUtils.hash(input, "SHA-512") }

    val identified = remember(hashToIdentify) {
        if (hashToIdentify.isNotBlank()) CryptoUtils.identifyHash(hashToIdentify) else emptyList()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
            .testTag("crypto_hash_view")
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = KaliSurface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (language == AppLanguage.FA) "محاسبه زنده انواع هش (Live Hash Generator)" else "Live Multi-Hash Generator",
                        color = KaliCyan,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = input,
                        onValueChange = { viewModel.setCryptoInput(it) },
                        label = { Text(if (language == AppLanguage.FA) "متن ورودی جهت تولید هش" else "Plaintext string to hash") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = KaliCyan,
                            unfocusedBorderColor = KaliSurfaceVariant,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    HashRowItem("MD5", md5, viewModel::copyToClipboard)
                    Spacer(modifier = Modifier.height(8.dp))
                    HashRowItem("SHA-1", sha1, viewModel::copyToClipboard)
                    Spacer(modifier = Modifier.height(8.dp))
                    HashRowItem("SHA-256", sha256, viewModel::copyToClipboard)
                    Spacer(modifier = Modifier.height(8.dp))
                    HashRowItem("SHA-512", sha512, viewModel::copyToClipboard)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Hash Identifier Box
            Card(
                colors = CardDefaults.cardColors(containerColor = KaliSurface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (language == AppLanguage.FA) "تشخیص هویت نوع هش (HashID)" else "Hash Identifier (HashID)",
                        color = KaliCyan,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = hashToIdentify,
                        onValueChange = { hashToIdentify = it },
                        label = { Text(if (language == AppLanguage.FA) "هش ناشناخته را اینجا وارد کنید..." else "Paste unknown hash string...") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = KaliCyan,
                            unfocusedBorderColor = KaliSurfaceVariant,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    if (identified.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (language == AppLanguage.FA) "الگوریتم‌های احتمالی شناسایی شده:" else "Identified Possible Algorithms:",
                            color = KaliGreen,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        identified.forEach { algo ->
                            Text(
                                text = "✔ $algo",
                                color = Color(0xFFE2E8F0),
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HashRowItem(algorithm: String, hashVal: String, onCopy: (String) -> Unit) {
    Surface(
        color = KaliBg,
        shape = RoundedCornerShape(6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = algorithm,
                    color = KaliCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = hashVal,
                    color = KaliGreen,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            IconButton(
                onClick = { onCopy(hashVal) },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copy Hash",
                    tint = KaliCyan,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun ReverseShellTab(viewModel: KaliViewModel, language: AppLanguage) {
    val lhost by viewModel.shellLhost.collectAsState()
    val lport by viewModel.shellLport.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
            .testTag("reverse_shells_view")
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = KaliSurface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (language == AppLanguage.FA) "تولیدکننده پی‌لود و شل معکوس (Reverse Shells)" else "Reverse Shell & Payload Generator",
                        color = KaliCyan,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = lhost,
                            onValueChange = { viewModel.setShellParams(it, lport) },
                            label = { Text("LHOST (IP مهاجم)") },
                            singleLine = true,
                            modifier = Modifier.weight(1.5f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = KaliCyan,
                                unfocusedBorderColor = KaliSurfaceVariant,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedTextField(
                            value = lport,
                            onValueChange = { viewModel.setShellParams(lhost, it) },
                            label = { Text("LPORT") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = KaliCyan,
                                unfocusedBorderColor = KaliSurfaceVariant,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (language == AppLanguage.FA) "پی‌لودهای آماده کالی:" else "Ready-to-use Payloads:",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        items(PayloadsData.payloads) { payload ->
            val readyCommand = payload.template
                .replace("{LHOST}", lhost)
                .replace("{LPORT}", lport)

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
                        Text(
                            text = payload.name,
                            color = KaliCyan,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(KaliBlue.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = payload.language,
                                color = KaliBlue,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (language == AppLanguage.FA) payload.descriptionFa else payload.descriptionEn,
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        color = KaliBg,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = readyCommand,
                            color = KaliGreen,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = { viewModel.copyToClipboard(readyCommand) },
                            colors = ButtonDefaults.buttonColors(containerColor = KaliSurfaceVariant, contentColor = KaliCyan)
                        ) {
                            Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (language == AppLanguage.FA) "کپی" else "Copy", fontSize = 12.sp)
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = { viewModel.executeInTerminal(readyCommand) },
                            colors = ButtonDefaults.buttonColors(containerColor = KaliCyan, contentColor = KaliBg)
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Run", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (language == AppLanguage.FA) "ارسال به شل" else "Send to Shell", fontSize = 12.sp)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
fun EncodersTab(viewModel: KaliViewModel, language: AppLanguage) {
    var rawText by remember { mutableStateOf("Kali Linux Mobile 2026") }

    val b64Encoded = remember(rawText) { CryptoUtils.toBase64(rawText) }
    val b64Decoded = remember(rawText) { CryptoUtils.fromBase64(rawText) }
    val hexEncoded = remember(rawText) { CryptoUtils.toHex(rawText) }
    val rot13Result = remember(rawText) { CryptoUtils.rot13(rawText) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = KaliSurface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (language == AppLanguage.FA) "رمزگذاری و کدگشایی داده‌ها (Base64 / Hex / ROT13)" else "Encoders & Decoders Suite",
                        color = KaliCyan,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = rawText,
                        onValueChange = { rawText = it },
                        label = { Text(if (language == AppLanguage.FA) "متن یا کد ورودی" else "Input string") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = KaliCyan,
                            unfocusedBorderColor = KaliSurfaceVariant,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    EncoderResultCard("Base64 Encode", b64Encoded, viewModel::copyToClipboard)
                    Spacer(modifier = Modifier.height(8.dp))
                    EncoderResultCard("Base64 Decode", b64Decoded, viewModel::copyToClipboard)
                    Spacer(modifier = Modifier.height(8.dp))
                    EncoderResultCard("Hexadecimal Encode", hexEncoded, viewModel::copyToClipboard)
                    Spacer(modifier = Modifier.height(8.dp))
                    EncoderResultCard("ROT13 Cipher", rot13Result, viewModel::copyToClipboard)
                }
            }
        }
    }
}

@Composable
fun EncoderResultCard(title: String, value: String, onCopy: (String) -> Unit) {
    Surface(
        color = KaliBg,
        shape = RoundedCornerShape(6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, color = KaliCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(text = value, color = KaliGreen, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
            }
            IconButton(onClick = { onCopy(value) }, modifier = Modifier.size(32.dp)) {
                Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", tint = KaliCyan, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun PasswordAuditTab(language: AppLanguage) {
    var passInput by remember { mutableStateOf("Admin@2026#Kali") }
    val (entropy, strength, time) = remember(passInput) { CryptoUtils.calculateEntropy(passInput) }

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
                    text = if (language == AppLanguage.FA) "ارزیابی انتروپی و زمان کرک پسورد" else "Password Entropy & Brute-Force Auditor",
                    color = KaliCyan,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = passInput,
                    onValueChange = { passInput = it },
                    label = { Text(if (language == AppLanguage.FA) "رمز عبور را برای آزمایش وارد کنید" else "Enter password to audit") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KaliCyan,
                        unfocusedBorderColor = KaliSurfaceVariant,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    color = KaliBg,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (language == AppLanguage.FA) "انتروپی: ${"%.1f".format(entropy)} بیت" else "Entropy: ${"%.1f".format(entropy)} bits",
                            color = KaliCyan,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (language == AppLanguage.FA) "سطح امنیت: $strength" else "Strength: $strength",
                            color = KaliGreen,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (language == AppLanguage.FA) "زمان تخمینی شکستن با GPU کلاستر: $time" else "Time to crack on 10B/s cluster: $time",
                            color = Color(0xFFFFB703),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
