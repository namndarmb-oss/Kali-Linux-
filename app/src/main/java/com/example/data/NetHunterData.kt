package com.example.data

import com.example.model.NetHunterCategory
import com.example.model.NetHunterGuideItem
import com.example.model.NetHunterStep

object NetHunterData {

    val guideItems: List<NetHunterGuideItem> = listOf(
        // --- 1. INSTALLATION GUIDES ---
        NetHunterGuideItem(
            id = "inst_1_termux",
            stepNumber = 1,
            category = NetHunterCategory.INSTALLATION,
            titleEn = "Termux & Storage Preparation",
            titleFa = "آماده‌سازی ترموکس و دسترسی حافظه",
            summaryEn = "Install official Termux build from F-Droid and configure Android shared storage.",
            summaryFa = "نصب نسخه معتبر Termux از منبع F-Droid و فعال‌سازی دسترسی به حافظه اشتراکی گوشی.",
            detailedStepsEn = listOf(
                "Do NOT use Google Play Store Termux (deprecated/unsupported since SDK 29 build failures).",
                "Download Termux from F-Droid or the official GitHub releases.",
                "Execute 'termux-setup-storage' and grant file storage permissions when prompted.",
                "Disable MIUI/OneUI aggressive battery savers for Termux to allow background processes."
            ),
            detailedStepsFa = listOf(
                "از نصب نسخه گوگل پلی ترموکس اکیداً خودداری کنید (به دلیل آپدیت نبودن مخازن قدیمی است).",
                "برنامه Termux را مستقیماً از اف‌دروید (F-Droid) یا گیت‌هاب دانلود کنید.",
                "دستور termux-setup-storage را اجرا کرده و دسترسی به فایل‌ها را تایید کنید.",
                "بهینه‌سازی باتری (Battery Optimization) را برای برنامه خاموش نمایید."
            ),
            commands = listOf("termux-setup-storage"),
            tipsEn = listOf("Grant 'Draw over other apps' if you want floating terminal windows."),
            tipsFa = listOf("مجوز نمایش روی سایر برنامه‌ها را برای راحتی کار فعال کنید."),
            tag = "Step 1"
        ),
        NetHunterGuideItem(
            id = "inst_2_wget",
            stepNumber = 2,
            category = NetHunterCategory.INSTALLATION,
            titleEn = "Update Packages & Install Wget",
            titleFa = "به‌روزرسانی بسته‌ها و نصب ابزار Wget",
            summaryEn = "Refresh Termux repositories, upgrade core utilities, and install the Wget downloader.",
            summaryFa = "به‌روزرسانی مخازن لینوکسی ترموکس و نصب پکیج wget برای دریافت خودکار نصب‌کننده.",
            detailedStepsEn = listOf(
                "Run pkg update to pull the latest Debian/Android packages.",
                "Install wget tool to retrieve the Kali NetHunter rootfs script over HTTPS.",
                "Press 'Y' or Enter if prompted to accept maintainer configurations."
            ),
            detailedStepsFa = listOf(
                "دستور pkg update را برای تازه‌سازی پکیج‌ها اجرا کنید.",
                "ابزار دانلودر wget را با دستور زیر نصب کنید.",
                "در صورت پرسش تایید نگهداری کانفیگ پیش‌فرض، کلید Enter را بزنید."
            ),
            commands = listOf("pkg update -y && pkg install wget -y"),
            tipsEn = listOf("If mirrors fail, run 'termux-change-repo' and choose a reliable mirror."),
            tipsFa = listOf("اگر دانلود کند بود، دستور 'termux-change-repo' را برای انتخاب سرور سریع‌تر بزنید."),
            tag = "Step 2"
        ),
        NetHunterGuideItem(
            id = "inst_3_script",
            stepNumber = 3,
            category = NetHunterCategory.INSTALLATION,
            titleEn = "Fetch Official NetHunter Installer",
            titleFa = "دانلود اسکریپت رسمی نصب Kali NetHunter",
            summaryEn = "Download the official Offensive Security installer script directly to Termux home.",
            summaryFa = "دانلود اسکریپت تایید شده و رسمی آفنسیو سکیوریتی به پوشه اصلی ترموکس.",
            detailedStepsEn = listOf(
                "Wget fetches 'install-nethunter-termux' from the official Offensive Security shortlink (offs.ec).",
                "Ensure at least 4GB of free internal storage on your device before proceeding.",
                "Verify file downloaded successfully using 'ls -la'."
            ),
            detailedStepsFa = listOf(
                "اسکریپت نصب از دامنه رسمی offs.ec دریافت می‌گردد.",
                "حداقل ۴ گیگابایت فضای خالی روی حافظه داخلی گوشی داشته باشید.",
                "با دستور ls -la از صحت دانلود فایل اطمینان حاصل کنید."
            ),
            commands = listOf("wget -O install-nethunter-termux https://offs.ec/2MceZWr"),
            tipsEn = listOf("The script supports automatic checksum validation of the rootfs archive."),
            tipsFa = listOf("این اسکریپت به صورت خودکار چک‌سام فایل دانلودی را اعتبارسنجی می‌کند."),
            tag = "Step 3"
        ),
        NetHunterGuideItem(
            id = "inst_4_deploy",
            stepNumber = 4,
            category = NetHunterCategory.INSTALLATION,
            titleEn = "Grant Execution & Run RootFS Deployment",
            titleFa = "صدور مجوز اجرا و استقرار سیستم‌عامل کالی",
            summaryEn = "Set executable permissions (+x) and extract the full Kali ARM64 root filesystem.",
            summaryFa = "اعطای دسترسی اجرایی به اسکریپت و استخراج فایل‌سیستم کامل کالی لینوکس روی گوشی.",
            detailedStepsEn = listOf(
                "Make the script executable with 'chmod +x install-nethunter-termux'.",
                "Execute the installer and select '1' for Full NetHunter installation or 'nano' for minimalist.",
                "The installer will extract rootfs into PRoot container (~1.5GB compressed, ~3.5GB extracted).",
                "When prompted to delete the downloaded rootfs archive, choose 'y' to save internal disk space."
            ),
            detailedStepsFa = listOf(
                "مجوز اجرا را با chmod +x صادر نمایید.",
                "اسکریپت را اجرا کرده و گزینه 1 (نصب کامل) یا nano را انتخاب کنید.",
                "فایل‌های سیستم‌عامل در فضای امن PRoot استخراج می‌شوند.",
                "در پایان برای آزادسازی حافظه، حذف فایل فشرده روت‌اف‌اس را تایید کنید (y)."
            ),
            commands = listOf("chmod +x install-nethunter-termux && ./install-nethunter-termux"),
            warningEn = "Do NOT put Termux in the background during rootfs extraction (takes 5-15 mins).",
            warningFa = "در حین استخراج فایل‌ها، ترموکس را نبندید و در پس‌زمینه رها نکنید (بین ۵ تا ۱۵ دقیقه زمان می‌برد).",
            tag = "Step 4"
        ),
        NetHunterGuideItem(
            id = "inst_5_launch",
            stepNumber = 5,
            category = NetHunterCategory.INSTALLATION,
            titleEn = "Launching Kali CLI Shell (nh / nh -r)",
            titleFa = "ورود به محیط خط فرمان کالی (کاربر عادی یا روت)",
            summaryEn = "Start your first authentic Kali GNU/Linux Rolling terminal session.",
            summaryFa = "آغاز اولین نشست ترمینال واقعی کالی لینوکس بر روی گوشی هوشمند.",
            detailedStepsEn = listOf(
                "Type 'nh' in Termux to enter the Kali Linux shell as unprivileged user 'kali'.",
                "Type 'nh -r' to enter as superuser 'root' (UID 0 in PRoot).",
                "Update Kali repositories with 'apt update && apt upgrade'."
            ),
            detailedStepsFa = listOf(
                "با تایپ عبارت 'nh' به عنوان کاربر استاندارد kali وارد لینوکس شوید.",
                "با تایپ عبارت 'nh -r' به عنوان کاربر ریشه و مدیر سیستم وارد شوید.",
                "دستور apt update را برای بهینه‌سازی مخازن بسته‌ها اجرا کنید."
            ),
            commands = listOf("nh", "nh -r"),
            tipsEn = listOf("Type 'exit' to return back to Termux environment at any time."),
            tipsFa = listOf("برای بازگشت به محیط ترموکس در هر زمان دستور exit را وارد کنید."),
            tag = "Step 5"
        ),

        // --- 2. CONFIGURATION GUIDES ---
        NetHunterGuideItem(
            id = "cfg_1_kex",
            stepNumber = 1,
            category = NetHunterCategory.CONFIGURATION,
            titleEn = "NetHunter KeX (XFCE GUI Desktop)",
            titleFa = "راه‌اندازی محیط دسکتاپ گرافیکی (NetHunter KeX)",
            summaryEn = "Run a full graphical desktop environment (XFCE4) accessible via VNC on Android.",
            summaryFa = "اجرای محیط گرافیکی دسکتاپ XFCE4 با دسترسی آسان از طریق اپلیکیشن NetHunter KeX.",
            detailedStepsEn = listOf(
                "Inside the Kali shell, set a secure VNC password using 'nethunter kex passwd'.",
                "Launch the KeX graphical server using 'nethunter kex &'.",
                "Install NetHunter KeX app from Kali Store or F-Droid.",
                "In NetHunter KeX app, connect to 'localhost:1' (Port 5901) with your password."
            ),
            detailedStepsFa = listOf(
                "در محیط شل کالی، رمز عبور اتصال گرافیکی را با nethunter kex passwd تنظیم کنید.",
                "سرور گرافیکی را با nethunter kex & در پس‌زمینه اجرا کنید.",
                "اپلیکیشن NetHunter KeX را باز کرده و با پورت 5901 به localhost متصل شوید."
            ),
            commands = listOf("nethunter kex passwd", "nethunter kex &", "nethunter kex stop"),
            tipsEn = listOf("Use 'nethunter kex stop' when finished to save battery and RAM."),
            tipsFa = listOf("پس از اتمام کار، با nethunter kex stop سرور را خاموش کنید تا باتری مصرف نشود."),
            tag = "GUI Desktop"
        ),
        NetHunterGuideItem(
            id = "cfg_2_audio",
            stepNumber = 2,
            category = NetHunterCategory.CONFIGURATION,
            titleEn = "Audio & Sound Server Support (PulseAudio)",
            titleFa = "پیکربندی صدا و سرور PulseAudio",
            summaryEn = "Forward audio streams from Kali Linux apps directly through Android speaker.",
            summaryFa = "انتقال صدای ابزارها و ویدیوهای کالی به بلندگوهای تلفن همراه با سرور PulseAudio.",
            detailedStepsEn = listOf(
                "In Termux, install 'pulseaudio' package.",
                "Start pulseaudio with TCP module: 'pulseaudio --start --load=\"module-native-protocol-tcp auth-ip-acl=127.0.0.1 auth-anonymous=1\" --exit-idle-time=-1'.",
                "In Kali NetHunter, configure environment variable: 'export PULSE_SERVER=127.0.0.1'."
            ),
            detailedStepsFa = listOf(
                "در ترموکس پکیج pulseaudio را نصب کنید.",
                "سرور صدا را با ماژول TCP محلی فعال‌سازی کنید.",
                "در کالی متغیر PULSE_SERVER را به 127.0.0.1 تنظیم کنید."
            ),
            commands = listOf(
                "pkg install pulseaudio -y",
                "pulseaudio --start --load=\"module-native-protocol-tcp auth-ip-acl=127.0.0.1 auth-anonymous=1\" --exit-idle-time=-1"
            ),
            tag = "Audio"
        ),
        NetHunterGuideItem(
            id = "cfg_3_metasploit",
            stepNumber = 3,
            category = NetHunterCategory.CONFIGURATION,
            titleEn = "Metasploit & PostgreSQL Database Setup",
            titleFa = "پیکربندی دیتابیس متاسپلویت (msfdb & PostgreSQL)",
            summaryEn = "Initialize PostgreSQL database cache for lightning-fast Metasploit module searches.",
            summaryFa = "راه‌اندازی پایگاه‌داده محلی PostgreSQL برای جستجوی فوق‌العاده سریع اکسپلویت‌ها در متاسپلویت.",
            detailedStepsEn = listOf(
                "Start PostgreSQL service: 'service postgresql start'.",
                "Initialize Metasploit database: 'msfdb init'.",
                "Launch msfconsole and verify database connection with 'db_status'."
            ),
            detailedStepsFa = listOf(
                "سرویس پایگاه‌داده را روشن کنید: service postgresql start",
                "دیتابیس متاسپلویت را با msfdb init بسازید.",
                "در کنسول msfconsole با دستور db_status وضعیت اتصال دیتابیس را بررسی کنید."
            ),
            commands = listOf("service postgresql start", "msfdb init", "msfconsole -q"),
            tipsEn = listOf("A connected database speeds up module search from 20s down to 0.1s!"),
            tipsFa = listOf("اتصال دیتابیس سرعت جستجوی اکسپلویت‌ها را از ۲۰ ثانیه به ۰.۱ ثانیه کاهش می‌دهد!"),
            tag = "Database"
        ),
        NetHunterGuideItem(
            id = "cfg_4_usb_hid",
            stepNumber = 4,
            category = NetHunterCategory.CONFIGURATION,
            titleEn = "DuckHunter & BadUSB Keyboard Attack Setup",
            titleFa = "حملات صفحه‌کلید خودکار و بد یواس‌بی (DuckHunter)",
            summaryEn = "Configure Android device to act as an automated USB Rubber Ducky keyboard.",
            summaryFa = "تبدیل گوشی به سخت‌افزار حمله تزریق سریع کلیدهای کیبورد (USB Rubber Ducky).",
            detailedStepsEn = listOf(
                "Requires rooted device with USB Gadget HID support or Kali NetHunter kernel.",
                "Open NetHunter App -> DuckHunter -> Select keyboard layout.",
                "Convert DuckyScript (.txt) to hid payload.",
                "Connect phone to target PC via USB cable and press 'Attack'."
            ),
            detailedStepsFa = listOf(
                "نیازمند دستگاه روت شده با درایور HID یا کرنل رسمی نت‌هانتر.",
                "از منوی DuckHunter اسکریپت‌های مورد نظر خود را بارگذاری کنید.",
                "گوشی را با کابل تایپ‌سی به رایانه متصل کرده و دکمه حمله را بزنید."
            ),
            commands = listOf("cat /dev/hidg0", "echo \"HELLO WORLD\" > /dev/hidg0"),
            warningEn = "Test only on authorized machines under your explicit security testing scope.",
            warningFa = "فقط و فقط روی سیستم‌های تحت مجوز ممیزی امنیتی خود آزمایش کنید.",
            tag = "HID / USB"
        ),

        // --- 3. KERNEL MANAGEMENT GUIDES ---
        NetHunterGuideItem(
            id = "krnl_1_overview",
            stepNumber = 1,
            category = NetHunterCategory.KERNEL_MANAGEMENT,
            titleEn = "NetHunter Kernel Architecture: Rootless vs Rooted",
            titleFa = "معماری کرنل نت‌هانتر: تفاوت روتلس و کرنل سفارشی",
            summaryEn = "Understand the capabilities and hardware limitations across NetHunter editions.",
            summaryFa = "بررسی تفاوت‌ها و قابلیت‌های نسخه بدون روت (Rootless) در برابر نسخه با کرنل اختصاصی.",
            detailedStepsEn = listOf(
                "Rootless (PRoot): Runs without root. Supports terminal tools, Nmap, Metasploit, Python, KeX desktop. Does NOT support raw Wi-Fi monitor mode or raw HID.",
                "Rooted (Magisk / KernelSU): Runs with raw hardware access. Supports chroot, packet sniffing on local interfaces, raw sockets.",
                "Full NetHunter Kernel: Custom Linux kernel patched with mac80211 injection, external USB Wi-Fi drivers, HID gadget, and Bluetooth HCI."
            ),
            detailedStepsFa = listOf(
                "نسخه روتلس (PRoot): بدون نیاز به روت اجرا می‌شود، از اکثر ابزارهای شبکه، اسکن، متاسپلویت و دسکتاپ پشتیبانی می‌کند اما به چیپ وای‌فای داخلی برای مانیتور مود دسترسی ندارد.",
                "نسخه با کرنل اختصاصی نت‌هانتر: تمامی محدودیت‌ها را برداشته و حالت مانیتور مود، تزریق پکت و کنترل مستقیم USB را فعال می‌سازد."
            ),
            commands = listOf("uname -r", "cat /proc/version"),
            tag = "Architecture"
        ),
        NetHunterGuideItem(
            id = "krnl_2_wifi_drivers",
            stepNumber = 2,
            category = NetHunterCategory.KERNEL_MANAGEMENT,
            titleEn = "External Wi-Fi Drivers & Packet Injection",
            titleFa = "درایورهای کارت شبکه اکسترنال و مانیتورینگ وای‌فای",
            summaryEn = "Connect and enable USB wireless adapters (Atheros AR9271, RTL8812AU, RT3070) via OTG.",
            summaryFa = "اتصال کارت‌های شبکه آلفا و چیپست‌های TP-Link از طریق کابل OTG و فعال‌سازی مانیتور مود.",
            detailedStepsEn = listOf(
                "Connect USB Wi-Fi card using OTG adapter to your Android phone.",
                "Verify kernel detected the USB device: 'lsusb'.",
                "Check network wireless interface: 'ip link' or 'iwconfig'.",
                "Put adapter into monitor mode: 'airmon-ng start wlan1'.",
                "Test packet injection: 'aireplay-ng --test wlan1mon'."
            ),
            detailedStepsFa = listOf(
                "کارت شبکه وایرلس را با مبدل OTG به گوشی متصل نمایید.",
                "با دستور lsusb شناسایی سخت‌افزار را بررسی کنید.",
                "با دستور iwconfig وضعیت کارت را چک کنید.",
                "با دستور airmon-ng start wlan1 کارت را وارد حالت مانیتور مود کنید.",
                "تزریق پکت را با دستور aireplay-ng --test wlan1mon آزمایش کنید."
            ),
            commands = listOf(
                "lsusb",
                "iwconfig",
                "airmon-ng start wlan1",
                "aireplay-ng --test wlan1mon"
            ),
            tipsEn = listOf("Recommended chipsets: Atheros AR9271, Ralink RT3070, Realtek RTL8812AU (Dual-band)."),
            tipsFa = listOf("بهترین چیپست‌های سازگار: Atheros AR9271 و Realtek RTL8812AU هستند."),
            tag = "Wi-Fi Injection"
        ),
        NetHunterGuideItem(
            id = "krnl_3_flashing",
            stepNumber = 3,
            category = NetHunterCategory.KERNEL_MANAGEMENT,
            titleEn = "Kernel Flashing via TWRP or Magisk / KernelSU",
            titleFa = "نحوه فلش کرنل نت‌هانتر از طریق TWRP یا Magisk",
            summaryEn = "Safely flash NetHunter AnyKernel3 zip on supported devices (OnePlus, Nexus, Xiaomi).",
            summaryFa = "مراحل نصب و فلش بسته فشرده AnyKernel3 روی دستگاه‌های پشتیبانی‌شده.",
            detailedStepsEn = listOf(
                "Backup your current 'boot' and 'dtbo' partitions in TWRP recovery before flashing any kernel.",
                "Download device-specific NetHunter AnyKernel3 zip package from stats.nethunter.com.",
                "Reboot into TWRP Recovery -> Install -> Select AnyKernel3.zip -> Swipe to flash.",
                "Wipe Dalvik/Cache and reboot to system.",
                "Verify new kernel: Open Kali Mobile and check 'uname -a' includes 'kali' or 'nethunter'."
            ),
            detailedStepsFa = listOf(
                "حتماً قبل از فلش، از پارتیشن Boot و DTBO در ریکاوری TWRP بکاپ بگیرید.",
                "فایل زیپ AnyKernel3 اختصاصی گوشی خود را دانلود کنید.",
                "وارد محیط TWRP شده و فایل را فلش کنید.",
                "گوشی را ریبوت کرده و با دستور uname -a نسخه کرنل جدید را بررسی کنید."
            ),
            commands = listOf("getprop ro.product.device", "uname -a"),
            warningEn = "Flashing an incompatible kernel can soft-brick your device. Always have a stock boot.img backup.",
            warningFa = "فلش کردن کرنل ناسازگار می‌تواند دستگاه را در چرخه بوت‌لوپ قرار دهد. همیشه بکاپ داشته باشید.",
            tag = "TWRP / Flash"
        ),
        NetHunterGuideItem(
            id = "krnl_4_bluetooth",
            stepNumber = 4,
            category = NetHunterCategory.KERNEL_MANAGEMENT,
            titleEn = "Bluetooth HCI & Spoofing Subsystem",
            titleFa = "مدیریت بلوتوث و ابزارهای شنود HCI",
            summaryEn = "Configure internal and USB Bluetooth dongles for BLE packet capture and spoofing.",
            summaryFa = "پیکربندی بلوتوث داخلی یا دانگل USB برای پکت کپچر و شنود فرکانس‌های BLE.",
            detailedStepsEn = listOf(
                "Check active Bluetooth controller: 'hciconfig'.",
                "Bring interface up: 'hciconfig hci0 up'.",
                "Scan for surrounding BLE advertising packets: 'hcitool lescan'.",
                "Sniff Bluetooth traffic using 'btmon'."
            ),
            detailedStepsFa = listOf(
                "کنترلر بلوتوث را با hciconfig بررسی کنید.",
                "اینترفیس را با hciconfig hci0 up روشن کنید.",
                "پکت‌های مجاور را با hcitool lescan پویش نمایید.",
                "ترافیک بلادرنگ را با btmon تحلیل کنید."
            ),
            commands = listOf("hciconfig", "hciconfig hci0 up", "hcitool lescan", "btmon"),
            tag = "Bluetooth"
        )
    )

    // Legacy compatibility for simple step list
    val rootlessSteps: List<NetHunterStep> = guideItems
        .filter { it.category == NetHunterCategory.INSTALLATION }
        .map {
            NetHunterStep(
                stepNumber = it.stepNumber,
                titleEn = it.titleEn,
                titleFa = it.titleFa,
                descriptionEn = it.summaryEn,
                descriptionFa = it.summaryFa,
                commandToCopy = it.commands.firstOrNull(),
                tipEn = it.tipsEn.firstOrNull(),
                tipFa = it.tipsFa.firstOrNull()
            )
        }
}
