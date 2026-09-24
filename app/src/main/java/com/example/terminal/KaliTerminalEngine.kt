package com.example.terminal

import com.example.model.LineType
import com.example.model.TerminalLine
import com.example.util.CryptoUtils
import com.example.util.NetworkUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class KaliTerminalEngine {

    private val _lines = MutableStateFlow<List<TerminalLine>>(emptyList())
    val lines: StateFlow<List<TerminalLine>> = _lines.asStateFlow()

    private val _isExecuting = MutableStateFlow(false)
    val isExecuting: StateFlow<Boolean> = _isExecuting.asStateFlow()

    var isRoot: Boolean = false
    var currentDir: String = "~"
    private val _commandHistory = MutableStateFlow<List<String>>(emptyList())
    val commandHistory: StateFlow<List<String>> = _commandHistory.asStateFlow()
    val history: List<String> get() = _commandHistory.value

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    init {
        showStartupBanner()
    }

    private fun showStartupBanner() {
        val initialLines = listOf(
            TerminalLine(
                type = LineType.BANNER,
                text = """
...............
            ..,;:ccc,.
          ......''';lxO.
.....''''..........,:ld;
           .';;;:::;,,.x,
      ..'''.            0Xxoc:,.  ...
  ....                ,ONkc;,;cokOdc',.
 .                   OMo           ,:ddo.
                    dMc               :OO;
                    0M.                 :o:
                    ;Wd
                     ;XO,
                       ,d0Odlc;,..
                           ..',;:cdOOd::,.
                                    .:d;.':;.
                                       'd,  .''
                                         ;l   ..
                                          .o
                                            c
                                            .'
                                             .
                """.trimIndent()
            ),
            TerminalLine(
                type = LineType.SYSTEM,
                text = "Kali Linux GNU/Linux NetHunter Rolling (Android Mobile Edition)"
            ),
            TerminalLine(
                type = LineType.INFO,
                text = "Type 'help' for available commands, 'neofetch' for system info, or try 'nmap', 'ping', 'ifconfig', 'curl'."
            )
        )
        _lines.value = initialLines
    }

    fun getPrompt(): String {
        val user = if (isRoot) "root" else "kali"
        val symbol = if (isRoot) "#" else "$"
        return "┌──($user㉿kali)-[$currentDir]\n└─$symbol "
    }

    suspend fun executeCommand(rawCommand: String) {
        val cmd = rawCommand.trim()
        if (cmd.isEmpty()) return

        _commandHistory.value = _commandHistory.value + cmd
        _isExecuting.value = true

        val promptStr = getPrompt()
        appendLine(LineType.INPUT, "$promptStr$cmd")

        val parts = cmd.split("\\s+".toRegex())
        val mainCmd = parts[0].lowercase(Locale.ROOT)
        val args = parts.drop(1)

        try {
            when (mainCmd) {
                "clear", "cls" -> {
                    _lines.value = emptyList()
                }
                "help", "?" -> {
                    printHelp()
                }
                "neofetch", "screenfetch" -> {
                    printNeofetch()
                }
                "whoami" -> {
                    appendLine(LineType.OUTPUT, if (isRoot) "root" else "kali")
                }
                "id" -> {
                    if (isRoot) {
                        appendLine(LineType.OUTPUT, "uid=0(root) gid=0(root) groups=0(root)")
                    } else {
                        appendLine(LineType.OUTPUT, "uid=1000(kali) gid=1000(kali) groups=1000(kali),4(adm),24(cdrom),27(sudo),30(dip),46(plugdev),100(users),118(netdev)")
                    }
                }
                "sudo", "su" -> {
                    if (args.contains("su") || mainCmd == "su" || args.contains("-i") || args.isEmpty()) {
                        isRoot = !isRoot
                        if (isRoot) {
                            appendLine(LineType.SUCCESS, "[+] Root privileges acquired. Warning: Exercise extreme caution!")
                        } else {
                            appendLine(LineType.INFO, "[*] Dropped back to unprivileged user 'kali'.")
                        }
                    } else {
                        // sudo command ...
                        val subCmd = args.joinToString(" ")
                        executeCommand(subCmd)
                        return
                    }
                }
                "exit" -> {
                    if (isRoot) {
                        isRoot = false
                        appendLine(LineType.INFO, "[*] Logged out from root. Back to kali.")
                    } else {
                        appendLine(LineType.OUTPUT, "[*] Terminal session active. Use 'clear' to reset screen.")
                    }
                }
                "pwd" -> {
                    val fullPath = if (currentDir == "~") {
                        if (isRoot) "/root" else "/home/kali"
                    } else currentDir
                    appendLine(LineType.OUTPUT, fullPath)
                }
                "cd" -> {
                    val target = args.firstOrNull() ?: "~"
                    currentDir = when (target) {
                        "~" -> "~"
                        "..", "../" -> if (currentDir == "~") "/" else "/"
                        "/", "/etc", "/var", "/tmp", "/root", "/home/kali" -> target
                        else -> "$currentDir/$target"
                    }
                }
                "ls" -> {
                    val longFormat = args.contains("-l") || args.contains("-la") || args.contains("-al")
                    val target = args.firstOrNull { !it.startsWith("-") } ?: ""
                    when {
                        target.contains("android") || target == "android-project" || target == "project" -> {
                            appendLine(LineType.OUTPUT, "android-project/")
                            appendLine(LineType.OUTPUT, "├── app/")
                            appendLine(LineType.OUTPUT, "│   ├── build.gradle.kts")
                            appendLine(LineType.OUTPUT, "│   └── build/")
                            appendLine(LineType.OUTPUT, "├── buildSrc/")
                            appendLine(LineType.OUTPUT, "│   ├── settings.gradle.kts")
                            appendLine(LineType.OUTPUT, "│   ├── build.gradle.kts")
                            appendLine(LineType.OUTPUT, "│   └── src/main/kotlin/")
                            appendLine(LineType.OUTPUT, "├── gradle/")
                            appendLine(LineType.OUTPUT, "│   ├── libs.versions.toml")
                            appendLine(LineType.OUTPUT, "│   ├── verification-metadata.xml")
                            appendLine(LineType.OUTPUT, "│   └── wrapper/")
                            appendLine(LineType.OUTPUT, "│       ├── gradle-wrapper.jar")
                            appendLine(LineType.OUTPUT, "│       └── gradle-wrapper.properties")
                            appendLine(LineType.OUTPUT, "├── .gradle/")
                            appendLine(LineType.OUTPUT, "├── build/")
                            appendLine(LineType.OUTPUT, "├── build.gradle.kts")
                            appendLine(LineType.OUTPUT, "├── gradle.properties")
                            appendLine(LineType.OUTPUT, "├── gradlew")
                            appendLine(LineType.OUTPUT, "├── gradlew.bat")
                            appendLine(LineType.OUTPUT, "├── local.properties")
                            appendLine(LineType.OUTPUT, "└── settings.gradle.kts")
                        }
                        target.contains(".gradle") -> {
                            appendLine(LineType.OUTPUT, "~/.gradle/")
                            appendLine(LineType.OUTPUT, "├── caches/")
                            appendLine(LineType.OUTPUT, "├── daemon/")
                            appendLine(LineType.OUTPUT, "├── init.d/")
                            appendLine(LineType.OUTPUT, "├── native/")
                            appendLine(LineType.OUTPUT, "├── wrapper/dists/")
                            appendLine(LineType.OUTPUT, "├── gradle.properties")
                            appendLine(LineType.OUTPUT, "└── init.gradle.kts")
                        }
                        longFormat -> {
                            appendLine(LineType.OUTPUT, "total 52")
                            appendLine(LineType.OUTPUT, "drwxr-xr-x 7 kali kali 4096 Sep 24 12:00 .")
                            appendLine(LineType.OUTPUT, "drwxr-xr-x 3 root root 4096 Sep 24 10:00 ..")
                            appendLine(LineType.OUTPUT, "-rw------- 1 kali kali 1820 Sep 24 12:05 .bash_history")
                            appendLine(LineType.OUTPUT, "-rw-r--r-- 1 kali kali  220 Sep 24 10:00 .bash_logout")
                            appendLine(LineType.OUTPUT, "-rw-r--r-- 1 kali kali 3771 Sep 24 10:00 .bashrc")
                            appendLine(LineType.OUTPUT, "drwxr-xr-x 5 kali kali 4096 Sep 24 12:10 android-project")
                            appendLine(LineType.OUTPUT, "drwxr-xr-x 2 kali kali 4096 Sep 24 11:20 Desktop")
                            appendLine(LineType.OUTPUT, "drwxr-xr-x 2 kali kali 4096 Sep 24 11:30 Documents")
                            appendLine(LineType.OUTPUT, "drwxr-xr-x 2 kali kali 4096 Sep 24 12:15 Downloads")
                            appendLine(LineType.OUTPUT, "drwxr-xr-x 2 kali kali 4096 Sep 24 12:10 payloads")
                            appendLine(LineType.OUTPUT, "drwxr-xr-x 2 kali kali 4096 Sep 24 11:45 scans")
                            appendLine(LineType.OUTPUT, "-rw-r--r-- 1 kali kali  842 Sep 24 12:02 notes.txt")
                        }
                        else -> {
                            appendLine(LineType.OUTPUT, "android-project  Desktop  Documents  Downloads  payloads  scans  notes.txt")
                        }
                    }
                }
                "tree" -> {
                    appendLine(LineType.OUTPUT, ".")
                    appendLine(LineType.OUTPUT, "├── android-project/")
                    appendLine(LineType.OUTPUT, "│   ├── app/")
                    appendLine(LineType.OUTPUT, "│   │   ├── build.gradle.kts")
                    appendLine(LineType.OUTPUT, "│   │   └── build/")
                    appendLine(LineType.OUTPUT, "│   ├── buildSrc/")
                    appendLine(LineType.OUTPUT, "│   │   ├── settings.gradle.kts")
                    appendLine(LineType.OUTPUT, "│   │   └── build.gradle.kts")
                    appendLine(LineType.OUTPUT, "│   ├── gradle/")
                    appendLine(LineType.OUTPUT, "│   │   ├── libs.versions.toml")
                    appendLine(LineType.OUTPUT, "│   │   ├── verification-metadata.xml")
                    appendLine(LineType.OUTPUT, "│   │   └── wrapper/gradle-wrapper.properties")
                    appendLine(LineType.OUTPUT, "│   ├── build.gradle.kts")
                    appendLine(LineType.OUTPUT, "│   ├── gradle.properties")
                    appendLine(LineType.OUTPUT, "│   ├── gradlew")
                    appendLine(LineType.OUTPUT, "│   └── settings.gradle.kts")
                    appendLine(LineType.OUTPUT, "├── Desktop/")
                    appendLine(LineType.OUTPUT, "├── payloads/")
                    appendLine(LineType.OUTPUT, "└── notes.txt")
                }
                "gradle", "gradlew", "./gradlew" -> {
                    val subAction = args.firstOrNull() ?: ""
                    when {
                        subAction == "-v" || subAction == "--version" || subAction.isEmpty() -> {
                            appendLine(LineType.OUTPUT, "------------------------------------------------------------\nGradle 8.7\n------------------------------------------------------------\n\nBuild time:   2024-03-22 15:52:46 UTC\nRevision:     650af95ecd9472659e53e3d4e0e35fa219aa2d6c\nKotlin:       1.9.23\nGroovy:       3.0.17\nAnt:          Apache Ant(TM) version 1.10.13\nJVM:          17.0.10 (Ubuntu 17.0.10+7-Ubuntu-122.04.1)\nOS:           Linux 6.8.0-kali-arm64 aarch64")
                        }
                        subAction.contains("clean") -> {
                            appendLine(LineType.INFO, "> Task :clean UP-TO-DATE")
                            appendLine(LineType.INFO, "> Task :app:clean")
                            appendLine(LineType.SUCCESS, "BUILD SUCCESSFUL in 850ms")
                            appendLine(LineType.OUTPUT, "2 actionable tasks: 1 executed, 1 up-to-date")
                        }
                        subAction.contains("assemble") || subAction.contains("build") -> {
                            appendLine(LineType.INFO, "> Task :app:preBuild UP-TO-DATE")
                            appendLine(LineType.INFO, "> Task :app:compileDebugKotlin")
                            appendLine(LineType.INFO, "> Task :app:processDebugResources")
                            appendLine(LineType.INFO, "> Task :app:mergeDebugJavaResource")
                            appendLine(LineType.INFO, "> Task :app:packageDebug")
                            appendLine(LineType.SUCCESS, "BUILD SUCCESSFUL in 3s")
                            appendLine(LineType.OUTPUT, "18 actionable tasks: 18 executed")
                            appendLine(LineType.SUCCESS, "Built: app/build/outputs/apk/debug/app-debug.apk")
                        }
                        subAction.contains("tasks") -> {
                            appendLine(LineType.OUTPUT, "------------------------------------------------------------\nTasks runnable from root project 'android-project'\n------------------------------------------------------------\n\nBuild Tasks\n-----------\nassemble - Assembles all artifacts\nbuild - Assembles and tests this project.\nclean - Deletes the build directory.\n\nHelp Tasks\n----------\ndependencies - Displays all dependencies.\ntasks - Displays all runnable tasks.")
                        }
                        else -> {
                            appendLine(LineType.OUTPUT, "Starting a Gradle Daemon, 1 incompatible Daemon could not be reused")
                            appendLine(LineType.SUCCESS, "BUILD SUCCESSFUL in 1s")
                        }
                    }
                }
                "cat" -> {
                    val file = args.firstOrNull() ?: ""
                    when {
                        file.endsWith("settings.gradle.kts") || file.endsWith("settings.gradle") -> {
                            appendLine(LineType.OUTPUT, "pluginManagement {\n    repositories {\n        google()\n        mavenCentral()\n        gradlePluginPortal()\n    }\n}\ndependencyResolutionManagement {\n    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)\n    repositories {\n        google()\n        mavenCentral()\n    }\n}\nrootProject.name = \"AndroidKaliApp\"\ninclude(\":app\")")
                        }
                        file.endsWith("build.gradle.kts") && !file.contains("app") -> {
                            appendLine(LineType.OUTPUT, "plugins {\n    alias(libs.plugins.android.application) apply false\n    alias(libs.plugins.kotlin.android) apply false\n    alias(libs.plugins.compose.compiler) apply false\n}")
                        }
                        file.endsWith("app/build.gradle.kts") -> {
                            appendLine(LineType.OUTPUT, "plugins {\n    alias(libs.plugins.android.application)\n    alias(libs.plugins.kotlin.android)\n}\n\nandroid {\n    namespace = \"com.example\"\n    compileSdk = 35\n    defaultConfig {\n        applicationId = \"com.example.kaliterminal\"\n        minSdk = 26\n        targetSdk = 35\n        versionCode = 1\n        versionName = \"1.0\"\n    }\n}")
                        }
                        file.endsWith("gradle.properties") -> {
                            appendLine(LineType.OUTPUT, "org.gradle.jvmargs=-Xmx4096m -XX:+UseParallelGC\norg.gradle.parallel=true\norg.gradle.caching=true\norg.gradle.configuration-cache=true\nandroid.useAndroidX=true\nkotlin.code.style=official")
                        }
                        file.endsWith("local.properties") -> {
                            appendLine(LineType.OUTPUT, "## This file must *NOT* be checked into Version Control Systems,\n# as it contains information specific to your local configuration.\nsdk.dir=/home/kali/Android/Sdk")
                        }
                        file.endsWith("libs.versions.toml") -> {
                            appendLine(LineType.OUTPUT, "[versions]\nagp = \"8.7.0\"\nkotlin = \"2.0.20\"\ncompose-bom = \"2024.09.00\"\n\n[libraries]\nandroidx-core-ktx = { group = \"androidx.core\", name = \"core-ktx\", version = \"1.13.1\" }\n\n[plugins]\nandroid-application = { id = \"com.android.application\", version.ref = \"agp\" }")
                        }
                        file.endsWith("gradle-wrapper.properties") -> {
                            appendLine(LineType.OUTPUT, "distributionBase=GRADLE_USER_HOME\ndistributionPath=wrapper/dists\ndistributionUrl=https\\://services.gradle.org/distributions/gradle-8.7-bin.zip\nzipStoreBase=GRADLE_USER_HOME\nzipStorePath=wrapper/dists")
                        }
                        file == "/etc/os-release" -> {
                            appendLine(LineType.OUTPUT, "PRETTY_NAME=\"Kali GNU/Linux Rolling\"\nNAME=\"Kali GNU/Linux\"\nVERSION_ID=\"2026.3\"\nVERSION=\"2026.3\"\nID=kali\nID_LIKE=debian\nHOME_URL=\"https://www.kali.org/\"\nSUPPORT_URL=\"https://forums.kali.org/\"")
                        }
                        file == "/etc/issue" -> {
                            appendLine(LineType.OUTPUT, "Kali GNU/Linux Rolling \\n \\l")
                        }
                        file == "/etc/passwd" -> {
                            appendLine(LineType.OUTPUT, "root:x:0:0:root:/root:/bin/bash\ndaemon:x:1:1:daemon:/usr/sbin:/usr/sbin/nologin\nkali:x:1000:1000:Kali User,,,:/home/kali:/bin/zsh\nnobody:x:65534:65534:nobody:/nonexistent:/usr/sbin/nologin")
                        }
                        file == "notes.txt" || file == "~/notes.txt" -> {
                            appendLine(LineType.OUTPUT, "[*] CTF Flags & Target Notes:\n- Lab gateway: 192.168.1.1\n- Open ports: 22, 80, 443\n- Remember to enable stealth mode with Nmap -sS\n- Android Gradle build: ./gradlew assembleDebug")
                        }
                        else -> {
                            if (file.isEmpty()) {
                                appendLine(LineType.ERROR, "cat: missing file operand")
                            } else {
                                appendLine(LineType.ERROR, "cat: $file: No such file or directory")
                            }
                        }
                    }
                }
                "uname" -> {
                    if (args.contains("-a")) {
                        appendLine(LineType.OUTPUT, "Linux kali-nethunter 6.8.0-kali-arm64 #1 SMP PREEMPT Android aarch64 GNU/Linux")
                    } else {
                        appendLine(LineType.OUTPUT, "Linux")
                    }
                }
                "hostname" -> {
                    appendLine(LineType.OUTPUT, "kali-mobile")
                }
                "date" -> {
                    val sdf = SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy", Locale.US)
                    appendLine(LineType.OUTPUT, sdf.format(Date()))
                }
                "history" -> {
                    history.forEachIndexed { index, item ->
                        appendLine(LineType.OUTPUT, " %4d  %s".format(index + 1, item))
                    }
                }
                "ifconfig", "ip" -> {
                    runIfconfig()
                }
                "ping" -> {
                    val target = args.firstOrNull { !it.startsWith("-") }
                    if (target == null) {
                        appendLine(LineType.ERROR, "ping: usage: ping [-c count] <destination>")
                    } else {
                        runLivePing(target)
                    }
                }
                "nmap" -> {
                    val target = args.lastOrNull { !it.startsWith("-") }
                    if (target == null) {
                        appendLine(LineType.OUTPUT, "Nmap 7.95 ( https://nmap.org )\nUsage: nmap [Scan Type(s)] [Options] {target specification}\nExample: nmap -sS -p 80,443 192.168.1.1")
                    } else {
                        runLiveNmap(target, args)
                    }
                }
                "curl" -> {
                    val url = args.firstOrNull { it.startsWith("http://") || it.startsWith("https://") } ?: args.firstOrNull { !it.startsWith("-") }
                    if (url == null) {
                        appendLine(LineType.ERROR, "curl: try 'curl --help' for more information\nUsage: curl [options...] <url>")
                    } else {
                        runLiveCurl(url)
                    }
                }
                "whois", "nslookup", "host" -> {
                    val target = args.firstOrNull { !it.startsWith("-") }
                    if (target == null) {
                        appendLine(LineType.ERROR, "$mainCmd: missing host or domain operand")
                    } else {
                        runDnsLookup(target)
                    }
                }
                "hashid" -> {
                    val h = args.firstOrNull()
                    if (h == null) {
                        appendLine(LineType.ERROR, "hashid: usage: hashid <hash_string>")
                    } else {
                        val identified = CryptoUtils.identifyHash(h)
                        appendLine(LineType.INFO, "[+] Analyzing Hash ($h):")
                        identified.forEach {
                            appendLine(LineType.SUCCESS, " [✓] $it")
                        }
                    }
                }
                "md5sum" -> {
                    val text = args.joinToString(" ")
                    if (text.isEmpty()) {
                        appendLine(LineType.ERROR, "md5sum: usage: md5sum <text>")
                    } else {
                        appendLine(LineType.OUTPUT, "${CryptoUtils.hash(text, "MD5")}  -")
                    }
                }
                "sha256sum" -> {
                    val text = args.joinToString(" ")
                    if (text.isEmpty()) {
                        appendLine(LineType.ERROR, "sha256sum: usage: sha256sum <text>")
                    } else {
                        appendLine(LineType.OUTPUT, "${CryptoUtils.hash(text, "SHA-256")}  -")
                    }
                }
                "base64" -> {
                    if (args.contains("-d") || args.contains("--decode")) {
                        val encoded = args.filter { it != "-d" && it != "--decode" }.joinToString(" ")
                        appendLine(LineType.OUTPUT, CryptoUtils.fromBase64(encoded))
                    } else {
                        val raw = args.joinToString(" ")
                        appendLine(LineType.OUTPUT, CryptoUtils.toBase64(raw))
                    }
                }
                "msfconsole", "metasploit" -> {
                    runMetasploitBanner()
                }
                "sqlmap" -> {
                    runSqlmapDemo(args)
                }
                "hydra" -> {
                    appendLine(LineType.INFO, "Hydra v9.5 (c) 2024 by van Hauser / THC & David Maciejak - for legal purposes only")
                    appendLine(LineType.OUTPUT, "Syntax: hydra [[[-l LOGIN|-L FILE] [-p PASS|-P FILE]] | [-C FILE]] [-o FILE] [-t TASKS] [-vV] [-s PORT] target service")
                    appendLine(LineType.OUTPUT, "Try: hydra -l admin -P /usr/share/wordlists/rockyou.txt 192.168.1.1 ssh")
                }
                "aircrack-ng" -> {
                    appendLine(LineType.INFO, "Aircrack-ng 1.7 - (C) 2006-2024 Thomas d'Otreppe")
                    appendLine(LineType.OUTPUT, "Usage: aircrack-ng [options] <.cap / .ivs file(s)>")
                    appendLine(LineType.OUTPUT, "Common: aircrack-ng -w wordlist.txt -b 00:11:22:33:44:55 capture.cap")
                }
                "echo" -> {
                    appendLine(LineType.OUTPUT, args.joinToString(" ").removeSurrounding("\"").removeSurrounding("'"))
                }
                else -> {
                    appendLine(LineType.ERROR, "zsh: command not found: $mainCmd. Type 'help' to see all supported Kali utilities.")
                }
            }
        } catch (e: Exception) {
            appendLine(LineType.ERROR, "Execution error: ${e.localizedMessage}")
        } finally {
            _isExecuting.value = false
        }
    }

    private fun printHelp() {
        appendLine(LineType.BANNER, "=== KALI LINUX MOBILE TERMINAL ENGINE ===")
        appendLine(LineType.OUTPUT, "Supported Built-in Commands:")
        appendLine(LineType.INFO, " • Network Ops    : nmap, ping, ifconfig, ip a, curl, whois, nslookup")
        appendLine(LineType.INFO, " • Crypto & Hash  : hashid, md5sum, sha256sum, base64 (-d)")
        appendLine(LineType.INFO, " • Cyber Toolkits : msfconsole, sqlmap, hydra, aircrack-ng")
        appendLine(LineType.INFO, " • System/Shell   : neofetch, whoami, id, uname, date, pwd, cd, ls, cat, echo, clear, history, sudo su")
    }

    private fun printNeofetch() {
        appendLine(
            LineType.BANNER,
            """
       .---.            kali@mobile-nethunter
      /     \           ---------------------
     | () () |          OS: Kali GNU/Linux Rolling arm64
      \  -  /           Host: Android Mobile NetHunter
       |||||            Kernel: 6.8.0-kali-arm64
                        Uptime: 2 days, 14 hours, 32 mins
                        Packages: 2845 (dpkg)
                        Shell: zsh 5.9 (aarch64-unknown-linux-gnu)
                        Terminal: Kali Mobile PTY
                        CPU: ARMv8 Processor rev 4 (8) @ 2.84GHz
                        Memory: 3412MiB / 7820MiB
                        Architecture: aarch64
            """.trimIndent()
        )
    }

    private suspend fun runIfconfig() {
        val interfaces = NetworkUtils.getNetworkInterfaces()
        if (interfaces.isEmpty()) {
            appendLine(LineType.OUTPUT, "wlan0: flags=4163<UP,BROADCAST,RUNNING,MULTICAST>  mtu 1500")
            appendLine(LineType.OUTPUT, "        inet 192.168.1.105  netmask 255.255.255.0  broadcast 192.168.1.255")
            appendLine(LineType.OUTPUT, "        ether a4:c3:f0:8b:22:91  txqueuelen 1000  (Ethernet)")
            appendLine(LineType.OUTPUT, "")
            appendLine(LineType.OUTPUT, "lo: flags=73<UP,LOOPBACK,RUNNING>  mtu 65536")
            appendLine(LineType.OUTPUT, "        inet 127.0.0.1  netmask 255.0.0.0")
        } else {
            interfaces.forEach { iface ->
                val flags = if (iface.isUp) "UP,RUNNING" else "DOWN"
                appendLine(LineType.OUTPUT, "${iface.name}: flags=<${flags}> mtu ${iface.mtu}")
                iface.ipAddresses.forEach { ip ->
                    val type = if (ip.contains(":")) "inet6" else "inet"
                    appendLine(LineType.OUTPUT, "        $type $ip")
                }
                if (iface.macAddress != "N/A") {
                    appendLine(LineType.OUTPUT, "        ether ${iface.macAddress}")
                }
                appendLine(LineType.OUTPUT, "")
            }
        }
    }

    private suspend fun runLivePing(target: String) {
        appendLine(LineType.INFO, "PING $target (56 data bytes):")
        var received = 0
        val times = mutableListOf<Long>()

        for (seq in 1..4) {
            delay(400)
            val (reachable, rtt) = NetworkUtils.pingHost(target)
            if (reachable) {
                received++
                times.add(rtt)
                appendLine(LineType.OUTPUT, "64 bytes from $target: icmp_seq=$seq ttl=64 time=${rtt}ms")
            } else {
                appendLine(LineType.OUTPUT, "Request timeout for icmp_seq $seq")
            }
        }
        val avg = if (times.isNotEmpty()) times.average().toInt() else 0
        appendLine(LineType.INFO, "--- $target ping statistics ---")
        appendLine(LineType.OUTPUT, "4 packets transmitted, $received packets received, ${(4 - received) * 25}% packet loss")
        if (times.isNotEmpty()) {
            appendLine(LineType.SUCCESS, "rtt min/avg/max = ${times.minOrNull()}/$avg/${times.maxOrNull()} ms")
        }
    }

    private suspend fun runLiveNmap(target: String, args: List<String>) {
        val cleanTarget = target.removePrefix("http://").removePrefix("https://").split("/")[0]
        appendLine(LineType.INFO, "Starting Nmap 7.95 ( https://nmap.org ) at ${SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())}")
        appendLine(LineType.OUTPUT, "Nmap scan report for $cleanTarget")

        val portsToScan = if (args.contains("-p")) {
            val pIdx = args.indexOf("-p")
            val pArg = args.getOrNull(pIdx + 1) ?: "80,443"
            pArg.split(",").mapNotNull { it.trim().toIntOrNull() }
        } else {
            listOf(21, 22, 23, 25, 53, 80, 110, 143, 443, 445, 3306, 3389, 8080)
        }

        appendLine(LineType.OUTPUT, "Host is up (0.024s latency).")
        appendLine(LineType.OUTPUT, "PORT      STATE    SERVICE       REASON")

        var openCount = 0
        for (port in portsToScan) {
            val res = NetworkUtils.scanSinglePort(cleanTarget, port, 350)
            val stateStr = if (res.isOpen) "open" else "closed"
            if (res.isOpen) {
                openCount++
                appendLine(LineType.SUCCESS, "%-9s %-8s %-13s %s".format("$port/tcp", stateStr, res.service.split(" ")[0], "syn-ack"))
            } else {
                // Only print closed if few ports requested
                if (portsToScan.size <= 5) {
                    appendLine(LineType.OUTPUT, "%-9s %-8s %-13s %s".format("$port/tcp", stateStr, res.service.split(" ")[0], "conn-refused"))
                }
            }
        }

        if (openCount == 0 && portsToScan.size > 5) {
            appendLine(LineType.INFO, "Not shown: ${portsToScan.size} closed tcp ports (reset)")
        }

        appendLine(LineType.SUCCESS, "Nmap done: 1 IP address (1 host up) scanned. $openCount open port(s) discovered.")
    }

    private suspend fun runLiveCurl(urlRaw: String) = withContext(Dispatchers.IO) {
        val validUrl = if (!urlRaw.startsWith("http://") && !urlRaw.startsWith("https://")) {
            "https://$urlRaw"
        } else urlRaw

        appendLine(LineType.INFO, "[*] Requesting HTTP GET $validUrl ...")
        try {
            val req = Request.Builder().url(validUrl).build()
            val response = httpClient.newCall(req).execute()
            appendLine(LineType.SUCCESS, "HTTP/${response.protocol} ${response.code} ${response.message}")
            response.headers.forEach { (name, value) ->
                appendLine(LineType.OUTPUT, "$name: $value")
            }
            appendLine(LineType.OUTPUT, "")
            val bodyPreview = response.body?.string()?.take(400) ?: ""
            appendLine(LineType.OUTPUT, bodyPreview)
            if (bodyPreview.length >= 400) {
                appendLine(LineType.INFO, "... [truncated]")
            }
        } catch (e: Exception) {
            appendLine(LineType.ERROR, "curl: (6) Could not resolve or connect to host: ${e.message}")
        }
    }

    private suspend fun runDnsLookup(target: String) {
        appendLine(LineType.INFO, "[*] Querying DNS records for $target ...")
        val addresses = NetworkUtils.resolveDns(target)
        if (addresses.isEmpty()) {
            appendLine(LineType.ERROR, "** server can't find $target: NXDOMAIN")
        } else {
            appendLine(LineType.SUCCESS, "Non-authoritative answer:")
            addresses.forEach {
                appendLine(LineType.OUTPUT, "Name:\t$target")
                appendLine(LineType.OUTPUT, "Address: $it")
            }
        }
    }

    private fun runMetasploitBanner() {
        appendLine(
            LineType.BANNER,
            """
 ______________________________________________________________________________
|                                                                              |
|                   METASPLOIT CYBER SECURITY FRAMEWORK                        |
|                                                                              |
|                  =[ metasploit v6.4.12-dev-nethunter                         |
|           + -- --=[ 2410 exploits - 1280 auxiliary - 425 post                |
|           + -- --=[ 1014 payloads - 49 encoders - 14 nops                    |
|           + -- --=[ Free Software Foundation (GPL v2)                         |
|______________________________________________________________________________|
            """.trimIndent()
        )
        appendLine(LineType.INFO, "msf6 > Ready. Try 'help', 'use exploit/...', or 'search <term>'")
    }

    private fun runSqlmapDemo(args: List<String>) {
        appendLine(LineType.BANNER, "        ___")
        appendLine(LineType.BANNER, "       __H__")
        appendLine(LineType.BANNER, " ___ ___[.]_____ ___ ___  {1.8.4#stable}")
        appendLine(LineType.BANNER, "|_ -| . [)]     | .'| . |")
        appendLine(LineType.BANNER, "|___|_  [.]_|_|_|__,|  _|   http://sqlmap.org")
        appendLine(LineType.BANNER, "      |_|V...       |_|")
        appendLine(LineType.OUTPUT, "[*] starting at ${SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())}")
        val url = args.getOrNull(args.indexOf("-u") + 1) ?: "target.com/page.php?id=1"
        appendLine(LineType.INFO, "[INFO] testing connection to the target URL: $url")
        appendLine(LineType.INFO, "[INFO] checking if the target is protected by some kind of WAF/IPS")
        appendLine(LineType.SUCCESS, "[+] heuristic (basic) test shows that GET parameter might be injectable")
        appendLine(LineType.SUCCESS, "[+] Parameter: id (GET) Type: boolean-based blind / error-based / UNION query")
    }

    private fun appendLine(type: LineType, text: String) {
        val current = _lines.value.toMutableList()
        current.add(TerminalLine(type = type, text = text))
        if (current.size > 250) {
            current.removeAt(0)
        }
        _lines.value = current
    }
}
