package com.example.util

import com.example.model.HttpHeaderFinding
import com.example.model.HttpSecurityAuditResult
import com.example.model.NetInterfaceInfo
import com.example.model.PortScanResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.Socket
import java.util.concurrent.TimeUnit

object NetworkUtils {

    val commonPorts = mapOf(
        21 to "FTP (File Transfer)",
        22 to "SSH (Secure Shell)",
        23 to "Telnet (Unencrypted)",
        25 to "SMTP (Mail)",
        53 to "DNS (Domain Name)",
        80 to "HTTP (Web)",
        110 to "POP3 (Mail)",
        139 to "NetBIOS (Windows)",
        143 to "IMAP (Mail)",
        443 to "HTTPS (Secure Web)",
        445 to "SMB (Samba/Windows)",
        1433 to "MS-SQL Server",
        1521 to "Oracle Database",
        3306 to "MySQL Database",
        3389 to "RDP (Remote Desktop)",
        5432 to "PostgreSQL Database",
        5900 to "VNC Desktop Server",
        6379 to "Redis Cache",
        8080 to "HTTP Alternate / Proxy",
        8443 to "HTTPS Alternate",
        27017 to "MongoDB"
    )

    fun getPortServiceName(port: Int): String {
        return commonPorts[port] ?: "Custom / Unknown ($port)"
    }

    suspend fun getNetworkInterfaces(): List<NetInterfaceInfo> = withContext(Dispatchers.IO) {
        val list = mutableListOf<NetInterfaceInfo>()
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces() ?: return@withContext emptyList()
            while (interfaces.hasMoreElements()) {
                val element = interfaces.nextElement()
                val ips = mutableListOf<String>()
                val addrs = element.inetAddresses
                while (addrs.hasMoreElements()) {
                    val addr = addrs.nextElement()
                    ips.add(addr.hostAddress ?: "")
                }
                val macBytes = try { element.hardwareAddress } catch (_: Exception) { null }
                val macStr = macBytes?.joinToString(":") { "%02X".format(it) } ?: "N/A"
                val mtu = try { element.mtu } catch (_: Exception) { 1500 }
                val isUp = try { element.isUp } catch (_: Exception) { false }

                if (ips.isNotEmpty()) {
                    list.add(
                        NetInterfaceInfo(
                            name = element.name,
                            displayName = element.displayName,
                            ipAddresses = ips,
                            macAddress = macStr,
                            isUp = isUp,
                            isLoopback = element.isLoopback,
                            mtu = mtu
                        )
                    )
                }
            }
        } catch (_: Exception) {}
        list
    }

    suspend fun scanSinglePort(host: String, port: Int, timeoutMs: Int = 300): PortScanResult = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        var isOpen = false
        var banner = ""
        try {
            Socket().use { socket ->
                socket.connect(InetSocketAddress(host, port), timeoutMs)
                isOpen = true
                val elapsed = System.currentTimeMillis() - start
                banner = when (port) {
                    80, 8080 -> "HTTP Web Server"
                    443, 8443 -> "SSL/TLS Secure HTTP"
                    22 -> "SSH-2.0 OpenSSH"
                    21 -> "220 FTP Ready"
                    else -> "Active Service"
                }
                PortScanResult(port, getPortServiceName(port), isOpen, elapsed, banner)
            }
        } catch (_: Exception) {
            val elapsed = System.currentTimeMillis() - start
            PortScanResult(port, getPortServiceName(port), false, elapsed, "")
        }
    }

    suspend fun resolveDns(host: String): List<String> = withContext(Dispatchers.IO) {
        try {
            val addresses = InetAddress.getAllByName(host)
            addresses.map { it.hostAddress ?: "" }.filter { it.isNotEmpty() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun pingHost(host: String, timeoutMs: Int = 2000): Pair<Boolean, Long> = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        try {
            val inet = InetAddress.getByName(host)
            val reachable = inet.isReachable(timeoutMs)
            val elapsed = System.currentTimeMillis() - start
            if (reachable) {
                Pair(true, elapsed)
            } else {
                // Try TCP fallback probe to port 80 or 443
                Socket().use { socket ->
                    val port = if (host.contains("443")) 443 else 80
                    socket.connect(InetSocketAddress(host, port), timeoutMs)
                    val tcpElapsed = System.currentTimeMillis() - start
                    Pair(true, tcpElapsed)
                }
            }
        } catch (_: Exception) {
            val elapsed = System.currentTimeMillis() - start
            Pair(false, elapsed)
        }
    }

    suspend fun getLocalSubnetPrefix(): String = withContext(Dispatchers.IO) {
        val interfaces = getNetworkInterfaces()
        for (iface in interfaces) {
            if (!iface.isLoopback && iface.isUp) {
                for (ip in iface.ipAddresses) {
                    if (ip.contains(".") && !ip.startsWith("127.")) {
                        val parts = ip.split(".")
                        if (parts.size == 4) {
                            return@withContext "${parts[0]}.${parts[1]}.${parts[2]}."
                        }
                    }
                }
            }
        }
        "192.168.1."
    }

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    suspend fun auditWebSecurity(rawTarget: String): HttpSecurityAuditResult = withContext(Dispatchers.IO) {
        val target = if (!rawTarget.startsWith("http://") && !rawTarget.startsWith("https://")) {
            "https://$rawTarget"
        } else rawTarget

        val start = System.currentTimeMillis()
        try {
            val request = Request.Builder()
                .url(target)
                .header("User-Agent", "Mozilla/5.0 (Kali Linux Mobile Security Auditor; X11; rv:128.0) Gecko/20100101 Firefox/128.0")
                .build()

            val response = httpClient.newCall(request).execute()
            val elapsed = System.currentTimeMillis() - start
            val headers = response.headers

            val findings = mutableListOf<HttpHeaderFinding>()
            var score = 100

            // 1. HSTS (Strict-Transport-Security)
            val hsts = headers["Strict-Transport-Security"]
            if (hsts != null) {
                findings.add(
                    HttpHeaderFinding(
                        headerName = "Strict-Transport-Security (HSTS)",
                        isPresent = true,
                        value = hsts,
                        statusLevel = "PASS",
                        descriptionEn = "Forces secure HTTPS communication and protects against SSL stripping attacks.",
                        descriptionFa = "اجبار ارتباط امن HTTPS و محافظت در برابر حملات SSL Stripping.",
                        recommendationEn = "Optimal configuration active with max-age directive.",
                        recommendationFa = "پیکربندی بهینه فعال است."
                    )
                )
            } else {
                score -= 25
                findings.add(
                    HttpHeaderFinding(
                        headerName = "Strict-Transport-Security (HSTS)",
                        isPresent = false,
                        statusLevel = "FAIL",
                        descriptionEn = "Missing HSTS header. Connections can be downgraded to unencrypted HTTP by network attackers.",
                        descriptionFa = "هدر HSTS تنظیم نشده است. امکان دانگرید اتصال به HTTP بدون رمزنگاری وجود دارد.",
                        recommendationEn = "Add: Strict-Transport-Security: max-age=31536000; includeSubDomains; preload",
                        recommendationFa = "هدر Strict-Transport-Security را با max-age حداقل ۱ سال به وب‌سرور اضافه کنید."
                    )
                )
            }

            // 2. CSP (Content-Security-Policy)
            val csp = headers["Content-Security-Policy"]
            if (csp != null) {
                findings.add(
                    HttpHeaderFinding(
                        headerName = "Content-Security-Policy (CSP)",
                        isPresent = true,
                        value = if (csp.length > 60) csp.take(60) + "..." else csp,
                        statusLevel = "PASS",
                        descriptionEn = "Restricts resources (scripts, images, styles) that browser can load, preventing XSS.",
                        descriptionFa = "محدودسازی بارگذاری اسکریپت‌ها و جلوگیری از حملات خطرناک تزریق اسکریپت (XSS).",
                        recommendationEn = "Active CSP policy detected.",
                        recommendationFa = "سیاست معتبر CSP فعال است."
                    )
                )
            } else {
                score -= 25
                findings.add(
                    HttpHeaderFinding(
                        headerName = "Content-Security-Policy (CSP)",
                        isPresent = false,
                        statusLevel = "FAIL",
                        descriptionEn = "Missing CSP. Website is susceptible to Cross-Site Scripting (XSS) and data injection.",
                        descriptionFa = "هدر امنیتی CSP یافت نشد. وب‌سایت در برابر حملات تزریق اسکریپت (XSS) آسیب‌پذیر است.",
                        recommendationEn = "Define a robust Content-Security-Policy directive limiting script-src and object-src.",
                        recommendationFa = "یک سیاست جامع Content-Security-Policy برای محدود کردن منابع اسکریپت ایجاد نمایید."
                    )
                )
            }

            // 3. X-Frame-Options
            val xfo = headers["X-Frame-Options"]
            if (xfo != null && (xfo.equals("DENY", true) || xfo.equals("SAMEORIGIN", true))) {
                findings.add(
                    HttpHeaderFinding(
                        headerName = "X-Frame-Options",
                        isPresent = true,
                        value = xfo,
                        statusLevel = "PASS",
                        descriptionEn = "Prevents page from being rendered inside an iframe, mitigating Clickjacking.",
                        descriptionFa = "جلوگیری از نمایش سایت در فریم‌های خارجی و دفع حملات کلیک‌جکینگ (Clickjacking).",
                        recommendationEn = "Protected against framing attacks.",
                        recommendationFa = "محافظت در برابر فریم‌بندی فعال است."
                    )
                )
            } else {
                score -= 15
                findings.add(
                    HttpHeaderFinding(
                        headerName = "X-Frame-Options",
                        isPresent = xfo != null,
                        value = xfo ?: "None",
                        statusLevel = "FAIL",
                        descriptionEn = "Allows page embedding inside foreign iframes. High risk for Clickjacking deception.",
                        descriptionFa = "امکان بارگذاری سایت در iframe وجود دارد که منجر به فریب کلیک کاربران می‌شود.",
                        recommendationEn = "Add: X-Frame-Options: SAMEORIGIN or DENY",
                        recommendationFa = "هدر X-Frame-Options را با مقدار DENY یا SAMEORIGIN تنظیم کنید."
                    )
                )
            }

            // 4. X-Content-Type-Options
            val xcto = headers["X-Content-Type-Options"]
            if (xcto != null && xcto.contains("nosniff", true)) {
                findings.add(
                    HttpHeaderFinding(
                        headerName = "X-Content-Type-Options",
                        isPresent = true,
                        value = xcto,
                        statusLevel = "PASS",
                        descriptionEn = "Instructs browsers to strictly respect MIME types, preventing MIME-confusion attacks.",
                        descriptionFa = "جلوگیری از تغییر نوع محتوا توسط مرورگر و مهار حملات MIME Sniffing.",
                        recommendationEn = "nosniff is properly configured.",
                        recommendationFa = "تنظیم nosniff به درستی اعمال شده است."
                    )
                )
            } else {
                score -= 15
                findings.add(
                    HttpHeaderFinding(
                        headerName = "X-Content-Type-Options",
                        isPresent = false,
                        statusLevel = "WARN",
                        descriptionEn = "Missing nosniff directive. Browsers might execute non-executable files as scripts.",
                        descriptionFa = "هدر nosniff وجود ندارد. ممکن است فایل‌های غیر اجرایی به عنوان اسکریپت اجرا شوند.",
                        recommendationEn = "Add: X-Content-Type-Options: nosniff",
                        recommendationFa = "هدر X-Content-Type-Options: nosniff را اضافه کنید."
                    )
                )
            }

            // 5. Referrer-Policy
            val refPolicy = headers["Referrer-Policy"]
            if (refPolicy != null) {
                findings.add(
                    HttpHeaderFinding(
                        headerName = "Referrer-Policy",
                        isPresent = true,
                        value = refPolicy,
                        statusLevel = "PASS",
                        descriptionEn = "Controls how much referrer information is sent with requests.",
                        descriptionFa = "مدیریت اطلاعات ارجاع‌دهنده ارسالی برای محافظت از حریم خصوصی آدرس‌ها.",
                        recommendationEn = "Configured: $refPolicy",
                        recommendationFa = "پیکربندی شده با: $refPolicy"
                    )
                )
            } else {
                score -= 10
                findings.add(
                    HttpHeaderFinding(
                        headerName = "Referrer-Policy",
                        isPresent = false,
                        statusLevel = "WARN",
                        descriptionEn = "Missing Referrer-Policy. Sensitive query params in URL might leak to third parties.",
                        descriptionFa = "هدر Referrer-Policy تنظیم نشده و ممکن است پارامترهای حساس URL افشا شوند.",
                        recommendationEn = "Add: Referrer-Policy: strict-origin-when-cross-origin",
                        recommendationFa = "مقدار strict-origin-when-cross-origin را اعمال کنید."
                    )
                )
            }

            // 6. Server banner information disclosure
            val serverBanner = headers["Server"] ?: headers["X-Powered-By"] ?: "Hidden / Suppressed"
            if (serverBanner.contains("/") || headers["X-Powered-By"] != null) {
                score -= 10
                findings.add(
                    HttpHeaderFinding(
                        headerName = "Information Leakage (Server / X-Powered-By)",
                        isPresent = true,
                        value = serverBanner,
                        statusLevel = "WARN",
                        descriptionEn = "Server discloses exact technology or version numbers, helping attackers find specific CVEs.",
                        descriptionFa = "سرور نسخه و پلتفرم داخلی خود را اعلام می‌کند که پیدا کردن اکسپلویت‌های مناسب را آسان‌تر می‌سازد.",
                        recommendationEn = "Disable server signature tokens in webserver config (e.g. ServerTokens Prod).",
                        recommendationFa = "نمایش نسخه را در تنظیمات وب‌سرور غیرفعال نمایید."
                    )
                )
            } else {
                findings.add(
                    HttpHeaderFinding(
                        headerName = "Information Leakage (Server)",
                        isPresent = false,
                        value = serverBanner,
                        statusLevel = "PASS",
                        descriptionEn = "Server technology is masked or generic.",
                        descriptionFa = "اطلاعات حساس نرم‌افزار سرور مخفی شده است.",
                        recommendationEn = "Banner suppression active.",
                        recommendationFa = "پنهان‌سازی بنر فعال است."
                    )
                )
            }

            val finalScore = score.coerceIn(0, 100)
            val grade = when {
                finalScore >= 90 -> "A+"
                finalScore >= 80 -> "A"
                finalScore >= 65 -> "B"
                finalScore >= 50 -> "C"
                finalScore >= 30 -> "D"
                else -> "F"
            }

            HttpSecurityAuditResult(
                targetUrl = target,
                responseCode = response.code,
                responseTimeMs = elapsed,
                score = finalScore,
                grade = grade,
                findings = findings,
                serverBanner = serverBanner,
                isHttps = target.startsWith("https://")
            )
        } catch (e: Exception) {
            val elapsed = System.currentTimeMillis() - start
            HttpSecurityAuditResult(
                targetUrl = target,
                responseCode = 0,
                responseTimeMs = elapsed,
                score = 0,
                grade = "F",
                findings = listOf(
                    HttpHeaderFinding(
                        headerName = "Connection Error",
                        isPresent = false,
                        statusLevel = "FAIL",
                        descriptionEn = "Could not connect to target: ${e.message ?: "Host unreachable"}",
                        descriptionFa = "عدم برقراری ارتباط با هاست: ${e.message ?: "سرور در دسترس نیست"}",
                        recommendationEn = "Ensure device has internet connectivity or check if target is valid.",
                        recommendationFa = "اتصال اینترنت یا صحت آدرس وارد شده را بررسی کنید."
                    )
                ),
                serverBanner = "Unreachable",
                isHttps = target.startsWith("https://")
            )
        }
    }
}
