package com.example.ui.screens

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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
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
import com.example.ui.components.NetHunterGuideComponent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.NetHunterData
import com.example.model.AppLanguage
import com.example.model.CtfChallenge
import com.example.model.NetHunterStep
import com.example.ui.theme.KaliBg
import com.example.ui.theme.KaliBlue
import com.example.ui.theme.KaliCyan
import com.example.ui.theme.KaliGreen
import com.example.ui.theme.KaliSurface
import com.example.ui.theme.KaliSurfaceVariant
import com.example.viewmodel.KaliViewModel

@Composable
fun NetHunterScreen(
    viewModel: KaliViewModel,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    val tabTitles = if (language == AppLanguage.FA) {
        listOf("آموزش NetHunter", "چالش‌های CTF", "ساختار گرادل و پروژه")
    } else {
        listOf("NetHunter Guide", "CTF Challenges", "Gradle Architecture")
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
            0 -> NetHunterGuideComponent(
                isPersianLanguage = language == AppLanguage.FA,
                onRunInTerminal = { cmd -> viewModel.executeInTerminal(cmd) },
                onCopyCommand = { cmd -> viewModel.copyToClipboard(cmd) }
            )
            1 -> CtfLabTab(viewModel, language)
            2 -> com.example.ui.components.GradleStructureViewer(
                isPersianLanguage = language == AppLanguage.FA,
                onRunInTerminal = { cmd -> viewModel.executeInTerminal(cmd) },
                onCopyPath = { path -> viewModel.copyToClipboard(path) }
            )
        }
    }
}

@Composable
fun NetHunterGuideTab(viewModel: KaliViewModel, language: AppLanguage) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
            .testTag("nethunter_guide_view")
    ) {
        item {
            // Kali Banner Card
            Card(
                colors = CardDefaults.cardColors(containerColor = KaliSurface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Image(
                        painter = painterResource(id = R.drawable.img_kali_banner),
                        contentDescription = "Kali Banner",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (language == AppLanguage.FA) "راهنمای راه‌اندازی Kali NetHunter روی موبایل" else "Kali NetHunter Mobile Setup Guide",
                            color = KaliCyan,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (language == AppLanguage.FA)
                                "نصب کامل کالی لینوکس واقعی روی گوشی بدون نیاز به روت (Rootless) از طریق Termux و VNC KeX Desktop."
                            else
                                "Install full genuine Kali Linux on Android without root using Termux and NetHunter KeX graphical desktop.",
                            color = Color(0xFF94A3B8),
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (language == AppLanguage.FA) "مراحل گام به گام نصب:" else "Step-by-step Setup:",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        items(NetHunterData.rootlessSteps) { step ->
            NetHunterStepCard(step, language, viewModel::copyToClipboard)
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
fun NetHunterStepCard(step: NetHunterStep, language: AppLanguage, onCopy: (String) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = KaliSurface),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(KaliCyan),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${step.stepNumber}",
                        color = KaliBg,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (language == AppLanguage.FA) step.titleFa else step.titleEn,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (language == AppLanguage.FA) step.descriptionFa else step.descriptionEn,
                color = Color(0xFFCBD5E1),
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            if (step.commandToCopy != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = KaliBg,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = step.commandToCopy,
                            color = KaliGreen,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { onCopy(step.commandToCopy) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy command",
                                tint = KaliCyan,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            val tip = if (language == AppLanguage.FA) step.tipFa else step.tipEn
            if (tip != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Tip",
                        tint = Color(0xFFFFB703),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tip,
                        color = Color(0xFFFFB703),
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
fun CtfLabTab(viewModel: KaliViewModel, language: AppLanguage) {
    val challenges by viewModel.ctfChallenges.collectAsState()
    val score by viewModel.ctfScore.collectAsState()

    val rank = when {
        score >= 350 -> if (language == AppLanguage.FA) "استاد کالی (Kali Master)" else "Kali Master"
        score >= 200 -> if (language == AppLanguage.FA) "متخصص تست نفوذ (PenTester)" else "Penetration Tester"
        score >= 100 -> if (language == AppLanguage.FA) "محقق امنیت سایبری" else "Security Researcher"
        else -> if (language == AppLanguage.FA) "تازه‌کار (Script Kiddie)" else "Script Kiddie"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
            .testTag("ctf_lab_view")
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = KaliSurface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (language == AppLanguage.FA) "آزمایشگاه چالش‌های نفوذ (CTF Challenges)" else "CTF Cybersecurity Lab",
                            color = KaliCyan,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (language == AppLanguage.FA) "رتبه فعلی: $rank" else "Current Rank: $rank",
                            color = KaliGreen,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.EmojiEvents, contentDescription = "Trophy", tint = Color(0xFFFFB703))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$score PTS",
                            color = Color(0xFFFFB703),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }

        items(challenges) { challenge ->
            CtfCard(challenge, language) { ans ->
                viewModel.submitCtfAnswer(challenge.id, ans)
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
fun CtfCard(challenge: CtfChallenge, language: AppLanguage, onSubmit: (String) -> Boolean) {
    var userAnswer by remember { mutableStateOf("") }
    var showHint by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Card(
        colors = CardDefaults.cardColors(containerColor = KaliSurface),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (language == AppLanguage.FA) challenge.titleFa else challenge.titleEn,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(KaliCyan.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${challenge.points} pts",
                            color = KaliCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (challenge.isSolved) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Solved", tint = KaliGreen)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (language == AppLanguage.FA) challenge.questionFa else challenge.questionEn,
                color = Color(0xFFCBD5E1),
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                lineHeight = 18.sp
            )

            if (showHint) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = KaliBg,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "💡 ${if (language == AppLanguage.FA) challenge.hintFa else challenge.hintEn}",
                        color = Color(0xFFFFB703),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (!challenge.isSolved) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = userAnswer,
                        onValueChange = {
                            userAnswer = it
                            errorMessage = null
                        },
                        placeholder = { Text(if (language == AppLanguage.FA) "پاسخ یا پرچم..." else "Flag / Answer...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = KaliCyan,
                            unfocusedBorderColor = KaliSurfaceVariant,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            val success = onSubmit(userAnswer)
                            if (!success) {
                                errorMessage = if (language == AppLanguage.FA) "پاسخ نادرست است!" else "Incorrect flag!"
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = KaliCyan, contentColor = KaliBg)
                    ) {
                        Text(if (language == AppLanguage.FA) "ارسال" else "Submit", fontWeight = FontWeight.Bold)
                    }
                }

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = errorMessage!!, color = Color(0xFFFF3B69), fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (showHint) (if (language == AppLanguage.FA) "مخفی کردن راهنما" else "Hide Hint")
                    else (if (language == AppLanguage.FA) "نمایش راهنما" else "Show Hint"),
                    color = KaliBlue,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .clickable { showHint = !showHint }
                        .padding(vertical = 4.dp)
                )
            } else {
                Surface(
                    color = KaliGreen.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (language == AppLanguage.FA) "✔ با موفقیت حل شد! پرچم: ${challenge.answer}" else "✔ Solved! Flag: ${challenge.answer}",
                        color = KaliGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }
}
