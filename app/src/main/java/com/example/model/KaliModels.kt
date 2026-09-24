package com.example.model

enum class AppLanguage {
    EN,
    FA
}

enum class ToolCategory(val titleEn: String, val titleFa: String, val iconName: String) {
    INFO_GATHERING("Information Gathering", "جمع‌آوری اطلاعات", "Search"),
    VULN_ANALYSIS("Vulnerability Analysis", "تحلیل آسیب‌پذیری", "BugReport"),
    WEB_APPS("Web Applications", "برنامه‌های وب", "Language"),
    PASSWORD_ATTACKS("Password Attacks", "حملات رمز عبور", "Lock"),
    WIRELESS_ATTACKS("Wireless Attacks", "حملات بی‌سیم و وای‌فای", "Wifi"),
    REVERSE_ENGINEERING("Reverse Engineering", "مهندسی معکوس", "Code"),
    EXPLOITATION("Exploitation Tools", "ابزارهای نفوذ و اکسپلویت", "Security"),
    SNIFFING_SPOOFING("Sniffing & Spoofing", "شنود و جعل هویت", "Visibility"),
    POST_EXPLOITATION("Post Exploitation", "پس از نفوذ و کنترل", "Terminal"),
    FORENSICS("Forensics & Incident", "جرم‌شناسی دیجیتال", "Fingerprint"),
    STRESS_TESTING("Stress Testing & DoS", "تست فشار و انکار سرویس", "Speed"),
    HARDWARE_HACKING("Hardware Hacking", "هک سخت‌افزار و IoT", "Memory"),
    REPORTING("Reporting Tools", "مستندسازی و گزارش‌دهی", "Description"),
    CRYPTOGRAPHY("Cryptography & Hashes", "رمزنگاری و تحلیل هش", "EnhancedEncryption")
}

data class KaliTool(
    val id: String,
    val name: String,
    val category: ToolCategory,
    val summaryEn: String,
    val summaryFa: String,
    val syntax: String,
    val commonFlags: List<ToolFlag>,
    val fullDescriptionEn: String,
    val fullDescriptionFa: String,
    val sampleCommands: List<SampleCommand>
)

data class ToolFlag(
    val flag: String,
    val param: String = "",
    val descEn: String,
    val descFa: String,
    val defaultValue: String = ""
)

data class SampleCommand(
    val titleEn: String,
    val titleFa: String,
    val command: String
)

enum class LineType {
    INPUT,
    OUTPUT,
    ERROR,
    BANNER,
    SUCCESS,
    INFO,
    SYSTEM
}

data class TerminalLine(
    val id: Long = System.currentTimeMillis() + (0..9999).random(),
    val type: LineType,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class PortScanResult(
    val port: Int,
    val service: String,
    val isOpen: Boolean,
    val responseTimeMs: Long,
    val banner: String = ""
)

data class DiscoveredDevice(
    val ip: String,
    val mac: String = "N/A",
    val hostname: String = "",
    val vendorOrType: String = "Unknown Device",
    val latencyMs: Long = 0L,
    val isGateway: Boolean = false,
    val isSelf: Boolean = false,
    val openPorts: List<Int> = emptyList()
)

data class NetInterfaceInfo(
    val name: String,
    val displayName: String,
    val ipAddresses: List<String>,
    val macAddress: String,
    val isUp: Boolean,
    val isLoopback: Boolean,
    val mtu: Int
)

data class ReverseShellPayload(
    val id: String,
    val name: String,
    val language: String,
    val template: String,
    val descriptionEn: String,
    val descriptionFa: String
)

data class CtfChallenge(
    val id: String,
    val titleEn: String,
    val titleFa: String,
    val category: String,
    val points: Int,
    val difficultyEn: String,
    val difficultyFa: String,
    val questionEn: String,
    val questionFa: String,
    val hintEn: String,
    val hintFa: String,
    val answer: String,
    val isSolved: Boolean = false
)

enum class NetHunterCategory(val titleEn: String, val titleFa: String) {
    INSTALLATION("Installation", "نصب و راه‌اندازی"),
    CONFIGURATION("Configuration", "پیکربندی و تنظیمات"),
    KERNEL_MANAGEMENT("Kernel Management", "مدیریت کرنل و درایورها")
}

data class NetHunterGuideItem(
    val id: String,
    val stepNumber: Int,
    val category: NetHunterCategory,
    val titleEn: String,
    val titleFa: String,
    val summaryEn: String,
    val summaryFa: String,
    val detailedStepsEn: List<String>,
    val detailedStepsFa: List<String>,
    val commands: List<String> = emptyList(),
    val tipsEn: List<String> = emptyList(),
    val tipsFa: List<String> = emptyList(),
    val warningEn: String? = null,
    val warningFa: String? = null,
    val tag: String = "Essential"
)

data class NetHunterStep(
    val stepNumber: Int,
    val titleEn: String,
    val titleFa: String,
    val descriptionEn: String,
    val descriptionFa: String,
    val commandToCopy: String? = null,
    val tipEn: String? = null,
    val tipFa: String? = null
)

data class HttpHeaderFinding(
    val headerName: String,
    val isPresent: Boolean,
    val value: String = "",
    val statusLevel: String, // "PASS", "WARN", "FAIL"
    val descriptionEn: String,
    val descriptionFa: String,
    val recommendationEn: String,
    val recommendationFa: String
)

data class HttpSecurityAuditResult(
    val targetUrl: String,
    val responseCode: Int,
    val responseTimeMs: Long,
    val score: Int, // 0 to 100
    val grade: String, // "A+", "A", "B", "C", "D", "F"
    val findings: List<HttpHeaderFinding>,
    val serverBanner: String = "Hidden",
    val isHttps: Boolean = true
)

enum class FindingSeverity(val titleEn: String, val titleFa: String, val cvssScore: Double) {
    CRITICAL("Critical", "بحرانی", 9.5),
    HIGH("High", "بالا", 8.0),
    MEDIUM("Medium", "متوسط", 5.5),
    LOW("Low", "پایین", 3.0),
    INFO("Informational", "اطلاعاتی", 0.0)
}

data class PenTestFinding(
    val id: String,
    val title: String,
    val target: String,
    val severity: FindingSeverity,
    val description: String,
    val remediation: String,
    val dateAdded: Long = System.currentTimeMillis()
)

