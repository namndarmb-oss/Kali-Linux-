package com.example.data

import com.example.model.KaliTool
import com.example.model.SampleCommand
import com.example.model.ToolCategory
import com.example.model.ToolFlag

object KaliToolsData {
    val tools: List<KaliTool> = listOf(
        KaliTool(
            id = "nmap",
            name = "Nmap (Network Mapper)",
            category = ToolCategory.INFO_GATHERING,
            summaryEn = "Industry standard network scanner, host discovery & vulnerability detection.",
            summaryFa = "استاندارد جهانی اسکن شبکه، کشف میزبان‌ها، پورت‌ها و تشخیص آسیب‌پذیری‌ها.",
            syntax = "nmap [Scan Type...] [Options] {target specification}",
            commonFlags = listOf(
                ToolFlag("-sS", "", "TCP SYN Stealth scan (half-open, very fast & stealthy)", "اسکن مخفیانه TCP SYN (سریع و پنهان)"),
                ToolFlag("-sV", "", "Probe open ports to determine service/version info", "تشخیص نسخه و نام دقیق سرویس‌های فعال"),
                ToolFlag("-O", "", "Enable OS detection via TCP/IP fingerprinting", "تشخیص سیستم‌عامل هدف بر اساس رفتار پکت‌ها"),
                ToolFlag("-p", "ports", "Specify target ports (e.g. 1-1000, 80,443)", "تعیین پورت‌های مورد نظر برای اسکن (مثلاً 1-1000 یا 80,443)", "1-1000"),
                ToolFlag("-A", "", "Aggressive scan (enables OS, version, script scanning & traceroute)", "اسکن تهاجمی شامل سیستم‌عامل، نسخه، اسکریپت و تریس‌روت"),
                ToolFlag("-T4", "", "Set timing template (4 = aggressive/fast scan)", "تنظیم سرعت اسکن (T4 برای سرعت بالا)"),
                ToolFlag("-Pn", "", "Treat all hosts as online (skip host discovery ping)", "در نظر گرفتن میزبان به عنوان آنلاین بدون ارسال پینگ"),
                ToolFlag("--script", "name", "Run NSE script (vuln, default, safe, auth)", "اجرای اسکریپت‌های موتور NSE (مانند vuln یا default)", "vuln")
            ),
            fullDescriptionEn = "Nmap ('Network Mapper') is an open-source tool for network exploration and security auditing. It was designed to rapidly scan large networks, although it works fine against single hosts. It uses raw IP packets in novel ways to determine what hosts are available, what services they offer, what operating systems they run, and what type of packet filters/firewalls are in use.",
            fullDescriptionFa = "ان‌مپ (Nmap) ابزار متن‌باز شماره یک در دنیای هک قانونمند برای شناسایی شبکه و ممیزی امنیتی است. این ابزار با ارسال پکت‌های خام IP، وضعیت پورت‌های باز، سیستم‌عامل، سرویس‌ها و فایروال‌های هدف را تحلیل می‌کند.",
            sampleCommands = listOf(
                SampleCommand("Quick SYN Port Scan", "اسکن سریع پورت‌های باز", "nmap -sS -T4 -p 1-1000 192.168.1.1"),
                SampleCommand("Service & OS Detection", "تشخیص سیستم‌عامل و سرویس‌ها", "nmap -sV -O -p 21,22,80,443,8080 target.local"),
                SampleCommand("Vulnerability Detection Script", "اسکن کامل آسیب‌پذیری‌ها با اسکریپت", "nmap --script vuln -p 80,443 target.local"),
                SampleCommand("Full Stealth Subnet Scan", "اسکن مخفیانه کل زیرشبکه بدون پینگ", "nmap -sS -Pn -T4 192.168.1.0/24")
            )
        ),
        KaliTool(
            id = "msfconsole",
            name = "Metasploit Framework",
            category = ToolCategory.EXPLOITATION,
            summaryEn = "World's most widely used penetration testing and exploit execution framework.",
            summaryFa = "محبوب‌ترین فریم‌ورک تست نفوذ، اکسپلویت و مدیریت پی‌لودها در جهان.",
            syntax = "msfconsole [options]",
            commonFlags = listOf(
                ToolFlag("-q", "", "Quiet mode: do not print banner on startup", "حالت بی‌صدا: اجرا بدون نمایش بنر اولیه"),
                ToolFlag("-x", "cmd", "Execute specific Metasploit console commands directly", "اجرای مستقیم دستورات کنسول در هنگام استارت"),
                ToolFlag("-r", "file", "Execute commands from a resource file (.rc)", "اجرای دستورات از روی یک فایل منبع (.rc)")
            ),
            fullDescriptionEn = "The Metasploit Framework is a penetration testing platform that enables you to find, exploit, and validate vulnerabilities. It contains thousands of public exploits, auxiliary scanners, post-exploitation modules, payloads, encoders, and nops.",
            fullDescriptionFa = "فریم‌ورک متاسپلویت قدرتمندترین پلتفرم تست نفوذ است که هزاران اکسپلویت، ماژول کمکی و پی‌لودهای آماده را برای آزمودن امنیت سرورها و سامانه‌ها فراهم می‌کند.",
            sampleCommands = listOf(
                SampleCommand("Launch Console Silently", "اجرای سریع کنسول بدون بنر", "msfconsole -q"),
                SampleCommand("Search for Vulnerability", "جستجوی اکسپلویت برای سرویس خاص", "search type:exploit name:apache"),
                SampleCommand("Configure Multi-Handler", "راه‌اندازی لیسنر برای گرفتن دسترسی معکوس", "use exploit/multi/handler\nset PAYLOAD windows/meterpreter/reverse_tcp\nset LHOST 192.168.1.10\nset LPORT 4444\nexploit")
            )
        ),
        KaliTool(
            id = "sqlmap",
            name = "SQLMap",
            category = ToolCategory.VULN_ANALYSIS,
            summaryEn = "Automatic SQL injection and database takeover tool.",
            summaryFa = "ابزار خودکار شناسایی و نفوذ به دیتابیس از طریق آسیب‌پذیری SQL Injection.",
            syntax = "sqlmap -u [URL] [options]",
            commonFlags = listOf(
                ToolFlag("-u", "url", "Target URL (e.g. 'http://www.site.com/vuln.php?id=1')", "آدرس هدف که دارای پارامتر مشکوک است"),
                ToolFlag("--batch", "", "Never ask for user input, use default behavior", "اجرای خودکار و بدون پرسش مداوم سوالات"),
                ToolFlag("--dbs", "", "Enumerate database management system databases", "استخراج لیست تمام دیتابیس‌های موجود در سرور"),
                ToolFlag("--tables", "", "Enumerate DBMS database tables", "استخراج لیست جداول موجود در دیتابیس"),
                ToolFlag("-D", "dbname", "DBMS database to enumerate", "انتخاب دیتابیس خاص برای بررسی دقیق"),
                ToolFlag("-T", "table", "DBMS database table to enumerate", "انتخاب جدول خاص برای مشاهده ستون‌ها و داده‌ها"),
                ToolFlag("--dump", "", "Dump DBMS database table entries", "استخراج و دانلود تمام داده‌های جدول انتخاب شده"),
                ToolFlag("--level", "1-5", "Level of tests to perform (1-5, default 1)", "سطح آزمایش‌ها و عمق بررسی (۱ تا ۵)", "3"),
                ToolFlag("--risk", "1-3", "Risk of tests to perform (1-3, default 1)", "میزان خطر ترافیک برای سرور هدف (۱ تا ۳)", "2")
            ),
            fullDescriptionEn = "sqlmap is an open source penetration testing tool that automates the process of detecting and exploiting SQL injection flaws and taking over of database servers. It comes with a powerful detection engine, many niche features for the ultimate penetration tester and a broad range of switches.",
            fullDescriptionFa = "اس‌کیوال مپ ابزار حرفه‌ای اتوماتیک برای کشف باگ‌های تزریق پایگاه‌داده (SQLi) و استخراج خودکار اطلاعات از قبیل پسوردها، کاربران و اطلاعات دیتابیس است.",
            sampleCommands = listOf(
                SampleCommand("Detect SQLi & List DBs", "کشف باگ و لیست کردن دیتابیس‌ها", "sqlmap -u \"https://target.com/item.php?id=5\" --batch --dbs"),
                SampleCommand("List Tables in DB", "استخراج جداول دیتابیس مشخص", "sqlmap -u \"https://target.com/item.php?id=5\" -D mydb --tables --batch"),
                SampleCommand("Dump Credentials Table", "استخراج اطلاعات کاربران و هش پسوردها", "sqlmap -u \"https://target.com/item.php?id=5\" -D mydb -T users --dump")
            )
        ),
        KaliTool(
            id = "aircrack-ng",
            name = "Aircrack-ng Suite",
            category = ToolCategory.WIRELESS_ATTACKS,
            summaryEn = "Complete suite of tools to assess WiFi network security (WEP/WPA/WPA2).",
            summaryFa = "مجموعه ابزارهای ارزیابی امنیت شبکه‌های وای‌فای و شکستن کلیدهای WEP/WPA/WPA2.",
            syntax = "aircrack-ng [options] <.cap or .ivs file>",
            commonFlags = listOf(
                ToolFlag("-w", "wordlist", "Path to dictionary wordlist for WPA/WPA2 key cracking", "مسیر فایل پسورد لیست برای حمله دیکشنری"),
                ToolFlag("-b", "bssid", "Access point MAC address (BSSID)", "مک‌آدرس اکسس‌پوینت هدف (BSSID)"),
                ToolFlag("-e", "essid", "Target network SSID name", "نام شبکه وای‌فای هدف (SSID)")
            ),
            fullDescriptionEn = "Aircrack-ng is a complete suite of tools to assess WiFi network security. All aspects of WiFi security are monitored: packet capturing and exporting of data, testing WiFi cards and driver capabilities, attacking via replay attacks, deauthentication, fake access points, and cracking WEP and WPA-PSK.",
            fullDescriptionFa = "ایرکرک ان‌جی جامع‌ترین پکیج بررسی امنیت شبکه‌های بی‌سیم است که از ابزارهایی نظیر airmon-ng (فعال‌سازی حالت مانیتور)، airodump-ng (کپچر پکت‌ها و هندشیک) و aircrack-ng (کرک هندشیک) تشکیل شده است.",
            sampleCommands = listOf(
                SampleCommand("Enable Monitor Mode", "فعال کردن حالت شنود روی کارت شبکه", "airmon-ng start wlan0"),
                SampleCommand("Capture 4-Way Handshake", "شنود و ذخیره پکت‌های هندشیک وای‌فای", "airodump-ng -c 6 --bssid 00:11:22:33:44:55 -w capture wlan0mon"),
                SampleCommand("Deauth Client to capture Handshake", "ارسال سیگنال قطع ارتباط برای دریافت هندشیک", "aireplay-ng --deauth 5 -a 00:11:22:33:44:55 wlan0mon"),
                SampleCommand("Crack WPA2 Handshake with Wordlist", "کرک کلید وای‌فای با فایل پسورد", "aircrack-ng -w /usr/share/wordlists/rockyou.txt -b 00:11:22:33:44:55 capture-01.cap")
            )
        ),
        KaliTool(
            id = "wireshark",
            name = "Wireshark & Tshark",
            category = ToolCategory.SNIFFING_SPOOFING,
            summaryEn = "Network protocol analyzer for live packet inspection and forensic analysis.",
            summaryFa = "تحلیل‌گر پیشرفته پروتکل‌های شبکه و بررسی زنده پکت‌های عبوری و ترافیک.",
            syntax = "tshark [options] | wireshark",
            commonFlags = listOf(
                ToolFlag("-i", "interface", "Network interface to listen on (e.g. eth0, wlan0)", "کارت شبکه مورد نظر جهت شنود پکت‌ها"),
                ToolFlag("-f", "filter", "Capture filter in BPF syntax (e.g. 'port 80 or port 443')", "فیلتر کپچر بر اساس سینتکس BPF"),
                ToolFlag("-Y", "display_filter", "Display filter (e.g. 'http.request.method == GET')", "فیلتر نمایشی پروتکل‌ها"),
                ToolFlag("-w", "file.pcap", "Write raw packet data to specified PCAP file", "ذخیره پکت‌ها در فایل با فرمت pcap")
            ),
            fullDescriptionEn = "Wireshark is the world's foremost and widely-used network protocol analyzer. It lets you see what's happening on your network at a microscopic level. Tshark is the terminal/CLI equivalent of Wireshark, perfect for mobile environments.",
            fullDescriptionFa = "وایرشارک و نسخه خط فرمانی آن تی‌شارک (Tshark) امکان شنود، دیکود و کالبدشکافی تمام پروتکل‌های شبکه از لایه ۲ تا لایه ۷ را فراهم می‌سازند.",
            sampleCommands = listOf(
                SampleCommand("Listen on Interface", "شنود پکت‌ها روی کارت شبکه", "tshark -i eth0 -c 50"),
                SampleCommand("Capture Only HTTP Traffic", "فیلتر کردن فقط ترافیک وب و HTTP", "tshark -i eth0 -Y \"http.request\" -T fields -e http.host -e http.request.uri"),
                SampleCommand("Save Live Capture to PCAP", "ذخیره ترافیک زنده در فایل", "tshark -i wlan0 -w /tmp/traffic.pcap")
            )
        ),
        KaliTool(
            id = "john",
            name = "John the Ripper",
            category = ToolCategory.PASSWORD_ATTACKS,
            summaryEn = "Fast and versatile password hash cracker supporting hundreds of hash formats.",
            summaryFa = "ابزار قدرتمند شکستن هش پسوردها با پشتیبانی از صدها الگوریتم رمزنگاری.",
            syntax = "john [options] [hash_file]",
            commonFlags = listOf(
                ToolFlag("--wordlist", "path", "Use wordlist mode with specified dictionary", "استفاده از لیست کلمات دیکشنری", "/usr/share/wordlists/rockyou.txt"),
                ToolFlag("--format", "format", "Specify hash algorithm (e.g. raw-md5, raw-sha256, nt)", "تعیین فرمت هش (مانند md5, sha256 یا NTLM)"),
                ToolFlag("--rules", "", "Enable word mangling rules to mutate passwords", "فعال‌سازی قوانین تغییر فرمت و جهش کاراکترها"),
                ToolFlag("--show", "", "Show cracked passwords for specified hash file", "نمایش پسوردهای شکسته شده قبلی")
            ),
            fullDescriptionEn = "John the Ripper is an Open Source password security auditing and password recovery tool available for many operating systems. Its primary purpose is to detect weak Unix passwords, but it supports Windows LM/NTLM hashes, Kerberos, SSH keys, zip/rar archives, and hundreds of other types.",
            fullDescriptionFa = "جان د ریپر (John) از معتبرترین ابزارهای شکستن انواع هش‌ها، پسوردهای لینوکس، ویندوز و فایل‌های فشرده قفل شده است.",
            sampleCommands = listOf(
                SampleCommand("Crack MD5 Hashes with RockYou", "شکستن هش‌های MD5 با دیکشنری", "john --format=raw-md5 --wordlist=rockyou.txt hashes.txt"),
                SampleCommand("Crack Linux Shadow Passwords", "شکستن پسوردهای شادو سیستم‌عامل لینوکس", "unshadow /etc/passwd /etc/shadow > unshadowed.txt\njohn --rules --wordlist=rockyou.txt unshadowed.txt"),
                SampleCommand("Show Cracked Passwords", "مشاهده پسوردهای کشف شده", "john --show hashes.txt")
            )
        ),
        KaliTool(
            id = "hydra",
            name = "THC-Hydra",
            category = ToolCategory.PASSWORD_ATTACKS,
            summaryEn = "Parallelized network login brute-forcer supporting SSH, FTP, HTTP, RDP, SMB.",
            summaryFa = "ابزار فوق‌العاده سریع تست نفوذ ورود و بروت‌فورس پروتکل‌های SSH, FTP, HTTP و RDP.",
            syntax = "hydra [[[-l LOGIN|-L FILE] [-p PASS|-P FILE]] | [-C FILE]] [options] target service",
            commonFlags = listOf(
                ToolFlag("-l", "username", "Single target username", "نام کاربری مشخص"),
                ToolFlag("-L", "userlist.txt", "File with list of usernames to test", "فایل شامل لیست نام‌های کاربری"),
                ToolFlag("-p", "password", "Single password to test", "رمز عبور مشخص"),
                ToolFlag("-P", "passlist.txt", "File with list of passwords (wordlist)", "فایل شامل لیست رمزهای عبور"),
                ToolFlag("-t", "tasks", "Number of parallel connections (default 16)", "تعداد رشته‌ها و کانکشن‌های همزمان", "4"),
                ToolFlag("-V", "", "Verbose mode (show login + pass attempts)", "نمایش جزئیات هر تلاش در لحظه"),
                ToolFlag("-s", "port", "Specify custom port if not standard", "تعیین پورت سفارشی سرویس")
            ),
            fullDescriptionEn = "THC-Hydra is a very fast network logon cracker which support many different services and protocols: FTP, SSH, Telnet, MySQL, PostgreSQL, RDP, SMB, HTTP-FORM-POST, and more. It offers massively parallelized attack capabilities.",
            fullDescriptionFa = "هیدرا یکی از نام‌آشناترین ابزارهای حملات Brute Force شبکه‌ای است که با قابلیت چندنخی (Multithreading) می‌تواند روی انواع پروتکل‌های لاگین تست ورود انجام دهد.",
            sampleCommands = listOf(
                SampleCommand("Brute-Force SSH Server", "تست ورود به سرور SSH با کاربر root", "hydra -l root -P passwords.txt ssh://192.168.1.50 -t 4"),
                SampleCommand("Brute-Force FTP Server", "تست ورود به سرویس FTP با یوزرلیست و پس‌لیست", "hydra -L users.txt -P passwords.txt 192.168.1.50 ftp"),
                SampleCommand("HTTP POST Login Brute Force", "تست ورود به فرم وب‌سایت", "hydra -l admin -P passwords.txt target.com http-post-form \"/login.php:user=^USER^&pass=^PASS^:F=Login failed\"")
            )
        ),
        KaliTool(
            id = "gobuster",
            name = "Gobuster",
            category = ToolCategory.WEB_APPS,
            summaryEn = "High-speed directory, DNS subdomain, and virtual host brute-forcer written in Go.",
            summaryFa = "ابزار پرسرعت کشف دایرکتوری‌های مخفی وب‌سایت‌ها و ساب‌دامین‌ها نوشته شده با زبان Go.",
            syntax = "gobuster [dir|dns|vhost] [options]",
            commonFlags = listOf(
                ToolFlag("-u", "url", "Target base URL for directory brute-forcing", "آدرس صفحه اصلی وب‌سایت هدف"),
                ToolFlag("-w", "wordlist", "Path to wordlist file", "مسیر فایل لیست نام دایرکتوری‌ها"),
                ToolFlag("-x", "extensions", "File extensions to search (e.g. php,html,txt,json)", "فرمت فایل‌های مورد نظر (مانند php,html,txt)"),
                ToolFlag("-t", "threads", "Number of concurrent threads (default 10)", "تعداد تردها و درخواست‌های همزمان", "20"),
                ToolFlag("-s", "codes", "Positive status codes (e.g. 200,204,301,302,307)", "کدهای وضعیت HTTP که مدنظر هستند", "200,204,301,302,307")
            ),
            fullDescriptionEn = "Gobuster is a tool used to brute-force URIs (directories and files) in web sites, DNS subdomains (with wildcard support), Virtual Host names on target web servers, and Open Amazon S3 buckets.",
            fullDescriptionFa = "گوباستر به دلیل سرعت بسیار بالا در کشف صفحات مخفی وب‌سایت، پنل‌های ادمین، فایل‌های پیکربندی و زیردامنه‌ها شناخته می‌شود.",
            sampleCommands = listOf(
                SampleCommand("Discover Hidden Directories", "کشف پوشه‌ها و صفحات مخفی سایت", "gobuster dir -u https://target.com/ -w /usr/share/wordlists/dirb/common.txt -x php,txt,html -t 25"),
                SampleCommand("Subdomain Enumeration", "پیدا کردن ساب‌دامین‌های یک دامنه", "gobuster dns -d target.com -w subdomains.txt -t 30")
            )
        ),
        KaliTool(
            id = "nikto",
            name = "Nikto Web Scanner",
            category = ToolCategory.VULN_ANALYSIS,
            summaryEn = "Open source web server scanner that tests for dangerous files, CGIs, and outdated software.",
            summaryFa = "اسکنر کامل سرورهای وب برای بررسی بیش از ۶۷۰۰ فایل خطرناک، کانفیگ‌های ناامن و باگ‌ها.",
            syntax = "nikto -h [host] [options]",
            commonFlags = listOf(
                ToolFlag("-h", "host", "Target host or IP address to scan", "آدرس سرور یا دامنه وب‌سایت هدف"),
                ToolFlag("-p", "port", "Port to use (default 80 or 443 with -ssl)", "پورت وب سرور"),
                ToolFlag("-ssl", "", "Force SSL mode on port", "اجبار اتصال از طریق پروتکل امن SSL/HTTPS"),
                ToolFlag("-Tuning", "1-9", "Scan tuning options (e.g. 1:interesting files, 2:misconfiguration)", "تنظیم نوع اسکن (تست فایل‌های حساس، پیکربندی، تزریق و...)")
            ),
            fullDescriptionEn = "Nikto is an Open Source (GPL) web server scanner which performs comprehensive tests against web servers for multiple items, including over 6700 potentially dangerous files/programs, checks for outdated versions of over 1250 servers, and version specific problems on over 270 servers.",
            fullDescriptionFa = "نیکتو از ابزارهای پایه‌ای کالی لینوکس است که به سرعت تنظیمات هدرهای امنیتی، فایل‌های پشتیبان، دایرکتوری‌های حساس و نسخه‌های منسوخ وب‌سرور را بررسی می‌کند.",
            sampleCommands = listOf(
                SampleCommand("Standard Web Server Scan", "اسکن عمومی وب‌سرور", "nikto -h https://target.com"),
                SampleCommand("Scan Specific Port with SSL", "اسکن پورت خاص به همراه گواهی SSL", "nikto -h 192.168.1.10 -p 8443 -ssl")
            )
        ),
        KaliTool(
            id = "hashcat",
            name = "Hashcat",
            category = ToolCategory.PASSWORD_ATTACKS,
            summaryEn = "World's fastest and most advanced password recovery and hash cracking engine.",
            summaryFa = "سریع‌ترین و پیشرفته‌ترین موتور شکستن انواع هش‌ها در جهان با پشتیبانی شتاب‌دهنده.",
            syntax = "hashcat [options] hash|hashfile [mask|wordfiles|directories]",
            commonFlags = listOf(
                ToolFlag("-m", "mode", "Hash-type mode (0: MD5, 100: SHA1, 1000: NTLM, 1400: SHA256)", "کد نوع هش (مثلا 0 برای MD5، 1000 برای NTLM)", "0"),
                ToolFlag("-a", "attack", "Attack mode (0: Straight/Wordlist, 3: Brute-force/Mask)", "نوع حمله (0 دیکشنری، 3 بروت‌فورس ماسک)", "0"),
                ToolFlag("-o", "output.txt", "File to write cracked passwords into", "فایل خروجی جهت ذخیره پسوردهای بازیابی شده")
            ),
            fullDescriptionEn = "Hashcat is the world's fastest and most advanced password recovery utility, supporting five unique modes of attack for over 300 highly-optimized hashing algorithms.",
            fullDescriptionFa = "هش‌کت ابزار تخصصی تیم‌های قرمز برای کرک سریع هش‌های NTLM، اکتیودایرکتوری، WPA2 و دیتابیس‌ها است.",
            sampleCommands = listOf(
                SampleCommand("Crack NTLM Hash with Dictionary", "کرک هش ویندوز NTLM با دیکشنری", "hashcat -m 1000 -a 0 hashes.txt rockyou.txt"),
                SampleCommand("Crack MD5 with 6-digit Mask", "کرک هش MD5 با ماسک اعداد ۶ رقمی", "hashcat -m 0 -a 3 hash.txt ?d?d?d?d?d?d")
            )
        ),
        KaliTool(
            id = "ghidra",
            name = "Ghidra Reverse Engineering",
            category = ToolCategory.REVERSE_ENGINEERING,
            summaryEn = "NSA-developed software reverse engineering suite with powerful decompiler.",
            summaryFa = "ابزار مهندسی معکوس و دیکامپایل کدهای باینری، فایل‌های اجرایی و بدافزارها توسعه یافته توسط NSA.",
            syntax = "ghidraRun",
            commonFlags = listOf(
                ToolFlag("analyzeHeadless", "project_dir", "Run headless analysis without GUI", "اجرای آنالیز خودکار و بدون محیط گرافیکی")
            ),
            fullDescriptionEn = "Ghidra is a software reverse engineering (SRE) framework developed by NSA's Research Directorate. It includes a suite of full-featured, high-end software analysis tools that enable users to analyze compiled code on a variety of platforms including Windows, macOS, and Linux.",
            fullDescriptionFa = "گیدرا ابزار برتر مهندسی معکوس برای تحلیل کدهای ماشین، کشف آسیب‌پذیری‌های نرم‌افزاری و تحلیل ساختار بدافزارها است.",
            sampleCommands = listOf(
                SampleCommand("Start Ghidra Suite", "راه‌اندازی محیط کاری گیدرا", "ghidraRun"),
                SampleCommand("Headless Batch Analysis", "آنالیز دسته‌ای فایل بدون نیاز به رابط کاربری", "analyzeHeadless /tmp/ghidra_proj MyProject -import sample.exe")
            )
        ),
        KaliTool(
            id = "sublist3r",
            name = "Sublist3r",
            category = ToolCategory.INFO_GATHERING,
            summaryEn = "Fast OSINT subdomain enumeration tool using search engines and public records.",
            summaryFa = "ابزار سریع شناسایی زیردامنه‌های یک وب‌سایت با استفاده از موتورهای جستجو و منابع OSINT.",
            syntax = "sublist3r -d [domain] [options]",
            commonFlags = listOf(
                ToolFlag("-d", "domain", "Domain name to enumerate subdomains of", "نام دامنه اصلی هدف"),
                ToolFlag("-b", "engines", "Specific search engines (Google, Yahoo, Bing, Baidu)", "موتورهای جستجوی مورد نظر"),
                ToolFlag("-o", "output.txt", "Save the results to text file", "ذخیره نتایج در فایل متنی"),
                ToolFlag("-t", "threads", "Number of concurrent threads", "تعداد نخ‌ها", "10")
            ),
            fullDescriptionEn = "Sublist3r is a python tool designed to enumerate subdomains of websites using OSINT. It helps penetration testers and bug hunters gather and gather subdomains for the domain that they are targeting.",
            fullDescriptionFa = "سابلایستر با جستجو در گوگل، بینگ، یاهو، بایدو، نت‌کرافت و VirusTotal تمام ساب‌دامین‌های دامنه را پیدا می‌کند.",
            sampleCommands = listOf(
                SampleCommand("Enumerate Subdomains", "پیدا کردن زیردامنه‌های یک سایت", "sublist3r -d example.com -o subdomains.txt"),
                SampleCommand("Enumerate with 20 Threads", "اجرای سریع با ۲۰ نخ همزمان", "sublist3r -d example.com -t 20")
            )
        ),
        KaliTool(
            id = "burpsuite",
            name = "Burp Suite",
            category = ToolCategory.WEB_APPS,
            summaryEn = "World leading web vulnerability scanner, intercepting proxy, and security testing platform.",
            summaryFa = "محبوب‌ترین پلتفرم تست نفوذ وب‌اپلیکیشن‌ها، پروکسی شنود درخواست‌ها، ریپیتر و اینترودر.",
            syntax = "burpsuite",
            commonFlags = listOf(
                ToolFlag("--project-file", "file", "Open or create specified Burp project file", "باز کردن فایل پروژه ذخیره شده"),
                ToolFlag("--config-file", "file", "Load custom configuration json", "بارگذاری تنظیمات سفارشی")
            ),
            fullDescriptionEn = "Burp Suite is an integrated platform and graphical tool for performing security testing of web applications. Its various tools work seamlessly together to support the entire testing process, from initial mapping and analysis of an application's attack surface, through to finding and exploiting security vulnerabilities.",
            fullDescriptionFa = "برپ سوئیت استاندارد طلایی کارشناسان وب هاستینگ و باگ‌بانتی است که با رهگیری بسته‌های HTTP/S، امکان دستکاری پارامترها و کشف باگ‌های XSS, CSRF و SSRF را مهیا می‌سازد.",
            sampleCommands = listOf(
                SampleCommand("Launch Burp Suite", "راه‌اندازی محیط گرافیکی برپ", "burpsuite"),
                SampleCommand("Configure Proxy Listener", "تنظیم پروکسی روی پورت 8080", "Proxy -> Options -> Add 127.0.0.1:8080")
            )
        ),
        KaliTool(
            id = "wpscan",
            name = "WPScan",
            category = ToolCategory.WEB_APPS,
            summaryEn = "Black box WordPress vulnerability scanner for themes, plugins, and core security.",
            summaryFa = "اسکنر تخصصی آسیب‌پذیری‌های سیستم مدیریت محتوای وردپرس، افزونه‌ها و پوسته‌ها.",
            syntax = "wpscan --url [URL] [options]",
            commonFlags = listOf(
                ToolFlag("--url", "URL", "The WordPress URL/domain to scan", "آدرس وب‌سایت وردپرسی هدف"),
                ToolFlag("-e", "type", "Enumeration mode (vp: vulnerable plugins, vt: themes, u: users)", "نوع اطلاعات استخراجی (افزونه‌های آسیب‌پذیر یا کاربران)", "vp,u"),
                ToolFlag("--api-token", "token", "WPScan vulnerability database API token", "توکن دسترسی به دیتابیس باگ‌های رسمی")
            ),
            fullDescriptionEn = "WPScan is an award-winning black box WordPress security scanner written for security professionals and blog maintainers to test the security of their sites.",
            fullDescriptionFa = "دبلیو‌پی‌اسکن با بررسی دایرکتوری‌های افزونه‌ها و پوسته‌ها، نسخه‌های قدیمی دارای آسیب‌پذیری و نام کاربری نویسندگان وبلاگ را کشف می‌کند.",
            sampleCommands = listOf(
                SampleCommand("Full WordPress Audit", "اسکن کامل افزونه‌ها و پوسته‌ها", "wpscan --url https://target-blog.com --enumerate vp,vt,u"),
                SampleCommand("Enumerate Admin Users", "استخراج لیست کاربران سایت", "wpscan --url https://target-blog.com -e u")
            )
        ),
        KaliTool(
            id = "searchsploit",
            name = "SearchSploit",
            category = ToolCategory.EXPLOITATION,
            summaryEn = "Command-line search tool for Exploit Database archive (CVEs & PoC code).",
            summaryFa = "ابزار جستجوی آفلاین در آرشیو عظیم اکسپلویت‌های وب‌سایت Exploit-DB و کدهای PoC.",
            syntax = "searchsploit [options] term1 [term2 ...]",
            commonFlags = listOf(
                ToolFlag("-c", "", "Perform case-sensitive search", "جستجوی حساس به حروف بزرگ و کوچک"),
                ToolFlag("-m", "id", "Mirror/copy the exploit file to current directory", "کپی کردن فایل کد اکسپلویت در پوشه جاری"),
                ToolFlag("-x", "id", "Examine / view the exploit details and source code", "مشاهده سورس کد اکسپلویت"),
                ToolFlag("--cve", "cve_id", "Search for specific CVE identifier", "جستجو بر اساس شماره CVE")
            ),
            fullDescriptionEn = "searchsploit is a command line search tool for Exploit-DB that allows you to take an offline copy of the database with you everywhere. Perfect for air-gapped security testing.",
            fullDescriptionFa = "سرچ‌اسپلویت بدون نیاز به اینترنت به شما اجازه می‌دهد هزاران کد اکسپلویت تایید شده را بر اساس نام نرم‌افزار، نسخه یا شماره باگ CVE بیابید.",
            sampleCommands = listOf(
                SampleCommand("Search Apache Vulnerabilities", "جستجوی اکسپلویت‌های وب‌سرور آپاچی", "searchsploit apache 2.4.49"),
                SampleCommand("Search by CVE", "جستجو با شناسه آسیب‌پذیری", "searchsploit --cve 2021-44228"),
                SampleCommand("Copy Exploit Code", "کپی کردن کد آسیب‌پذیری به فولدر محلی", "searchsploit -m 42031")
            )
        ),
        KaliTool(
            id = "netcat",
            name = "Netcat (nc / ncat)",
            category = ToolCategory.INFO_GATHERING,
            summaryEn = "The versatile TCP/IP Swiss Army knife for port checking, banner grabbing, and raw sockets.",
            summaryFa = "چاقوی سوئیسی ارتباطات شبکه برای تست پورت‌ها، دریافت بنر سرویس‌ها و ایجاد لیسنر.",
            syntax = "nc [options] [host] [port]",
            commonFlags = listOf(
                ToolFlag("-l", "", "Listen mode for incoming connections", "حالت شنود اتصالات ورودی (لیسنر)"),
                ToolFlag("-p", "port", "Local port number to bind or connect", "شماره پورت محلی"),
                ToolFlag("-v", "", "Verbose output", "نمایش جزئیات اتصال"),
                ToolFlag("-n", "", "Numeric-only IP addresses (no DNS lookup)", "عدم استفاده از DNS برای سرعت بالاتر"),
                ToolFlag("-z", "", "Zero-I/O mode (used for fast port scanning)", "اسکن سریع پورت بدون ارسال داده")
            ),
            fullDescriptionEn = "Netcat is a featured networking utility which reads and writes data across network connections, using the TCP/IP protocol. It is designed to be a reliable 'back-end' engine used directly or easily driven by other programs.",
            fullDescriptionFa = "نت‌کت ساده‌ترین و قدرتمندترین ابزار برای ایجاد تونل‌های ارتباطی، تست پورت، انتقال فایل بین سیستم‌ها و گوش دادن به ارتباطات ورودی است.",
            sampleCommands = listOf(
                SampleCommand("Port Connectivity Check", "تست سریع باز بودن پورت", "nc -zv 192.168.1.1 22 80 443"),
                SampleCommand("Grab HTTP Banner", "دریافت اطلاعات سرور از طریق سوکت خام", "printf \"HEAD / HTTP/1.0\\r\\n\\r\\n\" | nc 192.168.1.1 80"),
                SampleCommand("Start Local Listener", "ایجاد لیسنر روی پورت ۴۴۴۴", "nc -lvnp 4444")
            )
        ),
        KaliTool(
            id = "responder",
            name = "Responder",
            category = ToolCategory.SNIFFING_SPOOFING,
            summaryEn = "LLMNR, NBT-NS, and MDNS poisoner with built-in HTTP/SMB rogue auth servers.",
            summaryFa = "ابزار مسموم‌سازی پروتکل‌های شناسایی نام ویندوز (LLMNR/NBT-NS) و دریافت هش‌های احراز هویت.",
            syntax = "responder -I [interface] [options]",
            commonFlags = listOf(
                ToolFlag("-I", "eth0", "Network interface to inspect and poison", "کارت شبکه متصل به دامین محلی"),
                ToolFlag("-w", "", "Start the WPAD rogue authentication server", "فعال کردن سرور جعلی پروکسی WPAD"),
                ToolFlag("-v", "", "Verbose mode (print detailed responses)", "نمایش پیام‌های دقیق")
            ),
            fullDescriptionEn = "Responder is an LLMNR, NBT-NS and MDNS poisoner, with built-in rogue authentication servers (HTTP, SMB, MSSQL, FTP, LDAP) which captures NetNTLM hashes when Windows clients query local hostnames.",
            fullDescriptionFa = "ریسپاندر در شبکه‌های محلی ویندوز با پاسخ جعلی به درخواست‌های اشتباه سیستم‌ها، امکان کپچر هش‌های NetNTLMv2 کاربران را فراهم می‌سازد.",
            sampleCommands = listOf(
                SampleCommand("Start Poisoning on eth0", "شروع شنود و مسموم‌سازی در کارت شبکه", "responder -I eth0 -dwv")
            )
        ),
        KaliTool(
            id = "binwalk",
            name = "Binwalk",
            category = ToolCategory.FORENSICS,
            summaryEn = "Firmware extraction and binary analysis tool for embedded devices and IoT.",
            summaryFa = "ابزار کالبدشکافی و استخراج فریمور تجهیزات سخت‌افزاری، روترها و اینترنت اشیا (IoT).",
            syntax = "binwalk [options] [file]",
            commonFlags = listOf(
                ToolFlag("-e", "", "Automatically extract known file types and file systems", "استخراج خودکار فایل‌سیستم‌های درون فریمور"),
                ToolFlag("-B", "", "Scan target file for common file signatures", "جستجو بر اساس امضای هدر فایل‌ها"),
                ToolFlag("-M", "", "Recursively scan extracted files", "آنالیز بازگشتی و تو در تو"),
                ToolFlag("-E", "", "Calculate file entropy for encryption/compression detection", "محاسبه آنتروپی برای تشخیص فایل‌های فشرده یا رمزنگاری‌شده")
            ),
            fullDescriptionEn = "Binwalk is a tool for searching a given binary image for embedded files and executable code. Specifically, it is designed for identifying files and code embedded inside of firmware images.",
            fullDescriptionFa = "بین‌واک ابزار استاندارد ممیزی امنیت تجهیزات سخت‌افزاری است که لایه‌های فشرده SquashFS، کرنل لینوکس و اسکریپت‌های روتر را از فایل آپدیت استخراج می‌کند.",
            sampleCommands = listOf(
                SampleCommand("Analyze Firmware Signatures", "بررسی امضاهای موجود در فریمور", "binwalk router_firmware.bin"),
                SampleCommand("Extract Entire Filesystem", "استخراج کامل فایل‌سیستم لینوکس روتر", "binwalk -e -M router_firmware.bin"),
                SampleCommand("Calculate Entropy Graph", "محاسبه و رسم نمودار آنتروپی فایل", "binwalk -E firmware.bin")
            )
        ),
        KaliTool(
            id = "radare2",
            name = "Radare2 (r2)",
            category = ToolCategory.REVERSE_ENGINEERING,
            summaryEn = "Advanced open-source reverse engineering framework and hex editor.",
            summaryFa = "فریم‌ورک پیشرفته و همه‌فن‌حریف مهندسی معکوس، دیباگر و تحلیل کدهای اسمبلی.",
            syntax = "r2 [options] [file]",
            commonFlags = listOf(
                ToolFlag("-d", "", "Debug the target executable", "اجرای برنامه در حالت دیباگ"),
                ToolFlag("-A", "", "Analyze all referenced code and functions upon opening", "آنالیز خودکار تمام توابع بلافاصله پس از باز شدن"),
                ToolFlag("-w", "", "Open in write/patch mode", "باز کردن فایل در حالت قابل ویرایش برای پچ کردن")
            ),
            fullDescriptionEn = "Radare2 is a complete framework for reverse-engineering and analyzing binaries; composed of a set of small utilities that can be used together or independently from the command line.",
            fullDescriptionFa = "راداره ۲ به دلیل سبکی و قدرت بالا برای کرک‌می‌ها، مسابقات CTF و تحلیل باینری‌های لینوکس و اندروید استفاده می‌شود.",
            sampleCommands = listOf(
                SampleCommand("Open and Analyze Binary", "باز کردن و آنالیز باینری", "r2 -A ./target_binary"),
                SampleCommand("Disassemble Main Function", "دیس‌اسمبل کردن تابع main", "s main\npdf")
            )
        ),
        KaliTool(
            id = "dradis",
            name = "Dradis Framework",
            category = ToolCategory.REPORTING,
            summaryEn = "Effective information sharing and standardized penetration testing reporting platform.",
            summaryFa = "پلتفرم استاندارد و مشارکتی مستندسازی و تولید گزارش‌های نهایی آزمون نفوذ.",
            syntax = "dradis",
            commonFlags = listOf(
                ToolFlag("-p", "port", "Port to bind web server (default 3004)", "پورت وب‌سرور پنل گزارش‌گیری")
            ),
            fullDescriptionEn = "Dradis is an open source collaboration and reporting framework for IT security teams. It allows pen-testers to import scan results from Nmap, Burp, and Nessus to generate consistent client deliverables.",
            fullDescriptionFa = "درادیس با جمع‌آوری داده‌های خروجی اسکنرهای مختلف، به تیم‌های ممیزی امکان تدوین گزارش‌های حرفه‌ای را در کوتاه‌ترین زمان می‌دهد.",
            sampleCommands = listOf(
                SampleCommand("Start Dradis Server", "راه‌اندازی سرور محلی گزارش‌دهی", "bundle exec rails server -p 3004")
            )
        )
    )
}
