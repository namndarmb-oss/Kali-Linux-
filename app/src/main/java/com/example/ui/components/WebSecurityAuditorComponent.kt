package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HttpHeaderFinding
import com.example.model.HttpSecurityAuditResult
import com.example.ui.theme.KaliBg
import com.example.ui.theme.KaliBlue
import com.example.ui.theme.KaliCyan
import com.example.ui.theme.KaliGreen
import com.example.ui.theme.KaliSurface
import com.example.ui.theme.KaliSurfaceSubtle
import com.example.ui.theme.KaliSurfaceVariant
import com.example.util.NetworkUtils
import kotlinx.coroutines.launch

/**
 * An interactive defensive Web Security & HTTP Header Auditor component
 * that scans websites for essential security headers (HSTS, CSP, X-Frame-Options, etc.),
 * evaluates information leakage, and calculates an overall security grade.
 */
@Composable
fun WebSecurityAuditorComponent(
    modifier: Modifier = Modifier,
    isPersianLanguage: Boolean = false,
    initialTarget: String = "https://kali.org"
) {
    var targetUrl by remember { mutableStateOf(initialTarget) }
    var isAuditing by remember { mutableStateOf(false) }
    var auditResult by remember { mutableStateOf<HttpSecurityAuditResult?>(null) }
    var selectedFilter by remember { mutableStateOf("ALL") }

    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current

    val quickTargets = listOf("kali.org", "google.com", "cloudflare.com", "github.com")

    fun runAudit() {
        if (targetUrl.isBlank() || isAuditing) return
        isAuditing = true
        scope.launch {
            val res = NetworkUtils.auditWebSecurity(targetUrl.trim())
            auditResult = res
            isAuditing = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KaliBg)
            .testTag("web_security_auditor_component")
    ) {
        // --- 1. Target & Action Control Card ---
        Card(
            colors = CardDefaults.cardColors(containerColor = KaliSurface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Web Security Auditor",
                        tint = KaliCyan,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (isPersianLanguage) "بازرس هدرهای امنیتی وب (Web Auditor)" else "Web Security & Header Auditor",
                            color = KaliCyan,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = if (isPersianLanguage) "تحلیل دفاعی هدرهای HSTS, CSP, X-Frame و نشت اطلاعات سرور"
                            else "Defensive security analysis of CSP, HSTS, XFO & Server disclosure",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Input + Scan Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = targetUrl,
                        onValueChange = { targetUrl = it },
                        label = { Text(if (isPersianLanguage) "دامنه یا آدرس وب‌سایت" else "Target Domain / URL") },
                        singleLine = true,
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Language, contentDescription = "URL", tint = KaliCyan, modifier = Modifier.size(18.dp))
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("audit_target_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = KaliCyan,
                            unfocusedBorderColor = KaliSurfaceVariant,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = { runAudit() },
                        enabled = !isAuditing && targetUrl.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = KaliCyan, contentColor = KaliBg),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(0.9f)
                            .height(52.dp)
                            .testTag("run_audit_button")
                    ) {
                        if (isAuditing) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = KaliBg, strokeWidth = 2.dp)
                        } else {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Start Audit", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isPersianLanguage) "آزمایش" else "Audit",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Quick Target Suggestion Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isPersianLanguage) "اهداف پیشنهادی: " else "Quick Targets: ",
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                    quickTargets.forEach { q ->
                        Surface(
                            onClick = {
                                targetUrl = "https://$q"
                                runAudit()
                            },
                            color = KaliSurfaceVariant,
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            Text(
                                text = q,
                                color = KaliCyan,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // --- 2. Audit Results Section ---
        auditResult?.let { result ->
            val gradeColor = when (result.grade) {
                "A+", "A" -> KaliGreen
                "B" -> KaliCyan
                "C" -> Color(0xFFFFB703)
                else -> Color(0xFFFF3B69)
            }

            // Summary Score Banner
            Card(
                colors = CardDefaults.cardColors(containerColor = KaliSurfaceSubtle),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .testTag("audit_score_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Grade Badge Circle
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(gradeColor.copy(alpha = 0.2f))
                                .border(2.dp, gradeColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = result.grade,
                                color = gradeColor,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = if (isPersianLanguage) "امتیاز امنیتی: ${result.score} از ۱۰۰" else "Security Score: ${result.score} / 100",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "HTTP ${result.responseCode} • ${result.responseTimeMs} ms • Server: ${result.serverBanner}",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    // Copy Report Action
                    IconButton(
                        onClick = {
                            val report = buildString {
                                appendLine("# Web Security Audit: ${result.targetUrl}")
                                appendLine("Grade: ${result.grade} (${result.score}/100)")
                                appendLine("Server: ${result.serverBanner}")
                                appendLine("---")
                                result.findings.forEach { f ->
                                    appendLine("[${f.statusLevel}] ${f.headerName}: ${f.value.ifEmpty { "Missing" }}")
                                }
                            }
                            clipboardManager.setText(AnnotatedString(report))
                        },
                        modifier = Modifier.testTag("copy_audit_report_button")
                    ) {
                        Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy Report", tint = KaliCyan)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Pair("ALL", if (isPersianLanguage) "همه" else "All"),
                    Pair("ISSUES", if (isPersianLanguage) "آسیب‌پذیری‌ها" else "Issues"),
                    Pair("PASS", if (isPersianLanguage) "امن" else "Passed")
                ).forEach { (key, label) ->
                    FilterChip(
                        selected = selectedFilter == key,
                        onClick = { selectedFilter = key },
                        label = { Text(label, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = KaliCyan.copy(alpha = 0.25f),
                            selectedLabelColor = KaliCyan
                        )
                    )
                }
            }

            // Findings List
            val displayedFindings = result.findings.filter { finding ->
                when (selectedFilter) {
                    "ISSUES" -> finding.statusLevel != "PASS"
                    "PASS" -> finding.statusLevel == "PASS"
                    else -> true
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp)
                    .testTag("audit_findings_list")
            ) {
                items(displayedFindings) { finding ->
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn() + slideInVertically()
                    ) {
                        AuditFindingCard(finding = finding, isPersian = isPersianLanguage)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        } ?: run {
            // Initial placeholder state
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Ready",
                        tint = Color.Gray,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (isPersianLanguage) "آدرس وب‌سایت هدف را وارد کرده و دکمه آزمایش را بزنید"
                        else "Enter a target URL and tap Audit to evaluate security headers",
                        color = Color(0xFF94A3B8),
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

/**
 * Card displaying individual security header evaluation, status badge, and remediation advice.
 */
@Composable
fun AuditFindingCard(
    finding: HttpHeaderFinding,
    isPersian: Boolean
) {
    val statusColor = when (finding.statusLevel) {
        "PASS" -> KaliGreen
        "WARN" -> Color(0xFFFFB703)
        else -> Color(0xFFFF3B69)
    }

    val statusIcon = when (finding.statusLevel) {
        "PASS" -> Icons.Default.CheckCircle
        "WARN" -> Icons.Default.Warning
        else -> Icons.Default.Error
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = KaliSurface),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = statusIcon,
                        contentDescription = finding.statusLevel,
                        tint = statusColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = finding.headerName,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(statusColor.copy(alpha = 0.2f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = finding.statusLevel,
                        color = statusColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isPersian) finding.descriptionFa else finding.descriptionEn,
                color = Color(0xFFCBD5E1),
                fontSize = 12.sp,
                lineHeight = 17.sp
            )

            if (finding.value.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = KaliBg,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Value: ${finding.value}",
                        color = KaliCyan,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }

            if (finding.statusLevel != "PASS") {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = statusColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = if (isPersian) "پیشنهاد رفع: " else "Remediation: ",
                            color = statusColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPersian) finding.recommendationFa else finding.recommendationEn,
                            color = statusColor,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}
