package com.example.data

/**
 * Represents an entry in the Gradle & Android Project architecture.
 */
data class GradleFileItem(
    val path: String,
    val category: GradleCategory,
    val titleEn: String,
    val titleFa: String,
    val descriptionEn: String,
    val descriptionFa: String,
    val isDirectory: Boolean = false,
    val isSensitiveOrIgnored: Boolean = false
)

enum class GradleCategory(val titleFa: String, val titleEn: String) {
    ROOT("ریشه پروژه (Project Root)", "Project Root"),
    GRADLE_DIR("پوشه ورپر و کاتالوگ (gradle/)", "gradle/ Directory"),
    BUILD_SRC("ماژول کد بیلد (buildSrc/)", "buildSrc/ Module"),
    MODULES("ماژول‌های پروژه (Modules)", "Project Modules"),
    OUTPUT_CACHE("پوشه‌های کش و خروجی", "Build & Output Caches"),
    GLOBAL_LINUX("فایل‌های سراسری در لینوکس (~/.gradle)", "Global Gradle (Linux)"),
    GLOBAL_WINDOWS("فایل‌های سراسری در ویندوز (C:\\Users)", "Global Gradle (Windows)")
}

object GradleStructureData {

    val allItems: List<GradleFileItem> = listOf(
        // 1. Root
        GradleFileItem(
            path = "settings.gradle.kts",
            category = GradleCategory.ROOT,
            titleEn = "Settings Script (Kotlin DSL)",
            titleFa = "اسکریپت تنظیمات ریشه (Kotlin DSL)",
            descriptionEn = "Defines the project root name, included modules, and plugin/dependency repository management blocks.",
            descriptionFa = "تعریف نام ریشه پروژه، ماژول‌های فعال (include) و مدیریت مخازن پلاگین‌ها و وابستگی‌ها (dependencyResolutionManagement)."
        ),
        GradleFileItem(
            path = "settings.gradle",
            category = GradleCategory.ROOT,
            titleEn = "Settings Script (Groovy DSL)",
            titleFa = "اسکریپت تنظیمات ریشه (Groovy DSL)",
            descriptionEn = "Legacy Groovy-based project configuration and module declaration script.",
            descriptionFa = "نگارش کلاسیک Groovy برای تنظیمات اولیه و افزودن ماژول‌ها به بیلد گرادل."
        ),
        GradleFileItem(
            path = "build.gradle.kts",
            category = GradleCategory.ROOT,
            titleEn = "Root Build Script (Kotlin DSL)",
            titleFa = "اسکریپت بیلد اصلی پروژه (Kotlin DSL)",
            descriptionEn = "Defines top-level build plugins, common configuration, and clean tasks applied across all subprojects.",
            descriptionFa = "کانفیگ سطح بالای پروژه، ثبت پلاگین‌های اصلی (AGP، کاتلین، Compose) و تسک‌های مشترک مانند clean."
        ),
        GradleFileItem(
            path = "build.gradle",
            category = GradleCategory.ROOT,
            titleEn = "Root Build Script (Groovy DSL)",
            titleFa = "اسکریپت بیلد اصلی پروژه (Groovy DSL)",
            descriptionEn = "Groovy-syntax root build configuration for legacy Gradle setups.",
            descriptionFa = "پیکربندی سطح ریشه بیلد به زبان Groovy در پروژه‌های قبلی اندروید."
        ),
        GradleFileItem(
            path = "gradle.properties",
            category = GradleCategory.ROOT,
            titleEn = "Project Gradle Properties",
            titleFa = "تنظیمات اختصاصی پروژه (gradle.properties)",
            descriptionEn = "JVM memory allocations (-Xmx), configuration caching, Kotlin parallel compilation, and AndroidX flags.",
            descriptionFa = "تنظیمات JVM گرادل، حافظه رم (-Xmx4096m)، کش موازی کامپایل کاتلین و فلگ‌های android.useAndroidX."
        ),
        GradleFileItem(
            path = "local.properties",
            category = GradleCategory.ROOT,
            titleEn = "Local SDK / NDK Paths",
            titleFa = "مسیرهای محلی SDK و کلیدها (local.properties)",
            descriptionEn = "Contains developer-specific paths like sdk.dir and ndk.dir. Never committed to version control.",
            descriptionFa = "آدرس دایرکتوری محلی Android SDK و NDK روی سیستم کاربر. هرگز نباید در Git کامیت شود (در .gitignore قرار می‌گیرد).",
            isSensitiveOrIgnored = true
        ),
        GradleFileItem(
            path = "gradlew",
            category = GradleCategory.ROOT,
            titleEn = "Gradle Wrapper Shell Script",
            titleFa = "اسکریپت شل ورپر گرادل (لینوکس / مک)",
            descriptionEn = "Executable bash shell script to invoke Gradle Wrapper on Linux, macOS, and Unix systems without pre-installing Gradle.",
            descriptionFa = "اسکریپت اجرایی شل برای لینوکس و مک جهت دانلود و اجرای نسخه دقیق گرادل بدون نیاز به نصب دستی."
        ),
        GradleFileItem(
            path = "gradlew.bat",
            category = GradleCategory.ROOT,
            titleEn = "Gradle Wrapper Batch Script",
            titleFa = "اسکریپت بچ ورپر گرادل (ویندوز)",
            descriptionEn = "Windows command-line batch script to invoke Gradle Wrapper from cmd.exe or PowerShell.",
            descriptionFa = "اسکریپت اجرایی Batch برای محیط ویندوز (CMD / PowerShell) جهت بیلد پروژه با ورپر گرادل."
        ),

        // 2. gradle/ Directory
        GradleFileItem(
            path = "gradle/wrapper/gradle-wrapper.jar",
            category = GradleCategory.GRADLE_DIR,
            titleEn = "Gradle Wrapper Binary Loader",
            titleFa = "لودر باینری ورپر گرادل",
            descriptionEn = "Lightweight JAR containing the code responsible for downloading, verifying, and booting the specified Gradle distribution.",
            descriptionFa = "فایل باینری JAR سبک که وظیفه دانلود، اعتبارسنجی و لود کردن موتور اصلی گرادل را بر عهده دارد."
        ),
        GradleFileItem(
            path = "gradle/wrapper/gradle-wrapper.properties",
            category = GradleCategory.GRADLE_DIR,
            titleEn = "Wrapper Properties & Version",
            titleFa = "تنظیمات نسخه ورپر (gradle-wrapper.properties)",
            descriptionEn = "Defines the exact Gradle distribution URL (distributionUrl) and distribution base path used by gradlew.",
            descriptionFa = "آدرس دقیق دانلود نسخه گرادل (مانند gradle-8.7-bin.zip) و مسیر ذخیره‌سازی محلی آن."
        ),
        GradleFileItem(
            path = "gradle/libs.versions.toml",
            category = GradleCategory.GRADLE_DIR,
            titleEn = "Gradle Version Catalog",
            titleFa = "کاتالوگ متمرکز نسخه‌ها (libs.versions.toml)",
            descriptionEn = "Modern standard for centralizing dependency versions, libraries, bundles, and plugins with type-safe accessors.",
            descriptionFa = "استاندارد مدرن گوگل و گرادل برای متمرکزسازی نسخه‌ها، کتابخانه‌ها، باندل‌ها و پلاگین‌ها با دسترسی تایپ‌سیف."
        ),
        GradleFileItem(
            path = "gradle/verification-metadata.xml",
            category = GradleCategory.GRADLE_DIR,
            titleEn = "Dependency Verification Metadata",
            titleFa = "فراداده اعتبارسنجی وابستگی‌ها (تأمین امنیت)",
            descriptionEn = "Cryptographic checksums and PGP signatures guarding against supply-chain attacks and tampered artifacts.",
            descriptionFa = "چک‌سام‌ها و امضاهای دیجیتال PGP برای جلوگیری از حملات زنجیره تأمین و تزریق کتابخانه‌های مخرب."
        ),
        GradleFileItem(
            path = "gradle/verification-keyring.keys",
            category = GradleCategory.GRADLE_DIR,
            titleEn = "PGP Public Keyring",
            titleFa = "حلقه کلیدهای عمومی PGP",
            descriptionEn = "ASCII-armored keyring containing trusted public keys used to verify artifact signatures during compilation.",
            descriptionFa = "کلیدهای معتبر عمومی PGP برای اعتبارسنجی هویت توسعه‌دهندگان کتابخانه‌های دانلود شده."
        ),
        GradleFileItem(
            path = "gradle/verification-keyring.gpg",
            category = GradleCategory.GRADLE_DIR,
            titleEn = "PGP Binary Keyring",
            titleFa = "کلیدهای باینری اعتبارسنجی (GPG)",
            descriptionEn = "Binary GPG keyring representation for cryptographic validation of downloaded dependencies.",
            descriptionFa = "نسخه باینری GPG برای تایید رمزنگاری‌شده امضاهای دیجیتال پکیج‌ها."
        ),
        GradleFileItem(
            path = "gradle/configuration-cache/",
            category = GradleCategory.GRADLE_DIR,
            titleEn = "Configuration Cache Metadata",
            titleFa = "کش فاز پیکربندی گرادل",
            descriptionEn = "Stores serialized configuration graphs to skip the configuration phase on incremental builds.",
            descriptionFa = "ذخیره گراف سریالایز شده فاز کانفیگ جهت عبور سریع از فاز پیکربندی در بیلدهای بعدی.",
            isDirectory = true
        ),
        GradleFileItem(
            path = "gradle/checksums/",
            category = GradleCategory.GRADLE_DIR,
            titleEn = "Gradle Checksum Cache",
            titleFa = "پوشه کش چک‌سام‌های داخلی گرادل",
            descriptionEn = "Internal checksum storage for rapid validation of wrapper assets and distribution integrity.",
            descriptionFa = "کش چک‌سام‌های داخلی گرادل برای بررسی یکپارچگی سریع فایل‌های سیستمی.",
            isDirectory = true
        ),

        // 3. buildSrc
        GradleFileItem(
            path = "buildSrc/settings.gradle.kts",
            category = GradleCategory.BUILD_SRC,
            titleEn = "buildSrc Settings Script",
            titleFa = "تنظیمات ماژول buildSrc",
            descriptionEn = "Settings file specifically for compiling the buildSrc module before main project evaluation.",
            descriptionFa = "فایل تنظیمات اختصاصی جهت کامپایل اولیه کدهای کمکی ماژول buildSrc قبل از بیلد اصلی پروژه."
        ),
        GradleFileItem(
            path = "buildSrc/settings.gradle",
            category = GradleCategory.BUILD_SRC,
            titleEn = "buildSrc Settings (Groovy)",
            titleFa = "تنظیمات ماژول buildSrc (Groovy)",
            descriptionEn = "Groovy-syntax settings file for the buildSrc compilation container.",
            descriptionFa = "فایل تنظیمات بیلدسورس با دستور زبان Groovy."
        ),
        GradleFileItem(
            path = "buildSrc/build.gradle.kts",
            category = GradleCategory.BUILD_SRC,
            titleEn = "buildSrc Build Logic (Kotlin DSL)",
            titleFa = "اسکریپت بیلد ماژول buildSrc (Kotlin)",
            descriptionEn = "Build script declaring plugins and dependencies (like Kotlin or Gradle plugins) needed inside buildSrc.",
            descriptionFa = "تعریف وابستگی‌ها و پلاگین‌های لازم برای کامپایل منطق اختصاصی و پلاگین‌های سفارشی شما."
        ),
        GradleFileItem(
            path = "buildSrc/build.gradle",
            category = GradleCategory.BUILD_SRC,
            titleEn = "buildSrc Build Logic (Groovy)",
            titleFa = "اسکریپت بیلد ماژول buildSrc (Groovy)",
            descriptionEn = "Groovy build configuration for the buildSrc project.",
            descriptionFa = "پیکربندی بیلد بیلدسورس با زبان Groovy."
        ),
        GradleFileItem(
            path = "buildSrc/src/main/kotlin/",
            category = GradleCategory.BUILD_SRC,
            titleEn = "buildSrc Kotlin Source Code",
            titleFa = "کدهای سفارشی کاتلین بیلدسورس",
            descriptionEn = "Kotlin source files containing custom Gradle plugins, build tasks, and build logic shared across modules.",
            descriptionFa = "کدهای کاتلین شامل پلاگین‌های سفارشی بیلد، تسک‌های شخصی‌سازی شده و ثابت‌های بیلد.",
            isDirectory = true
        ),
        GradleFileItem(
            path = "buildSrc/src/main/groovy/",
            category = GradleCategory.BUILD_SRC,
            titleEn = "buildSrc Groovy Source Code",
            titleFa = "کدهای سفارشی گرووی بیلدسورس",
            descriptionEn = "Groovy source files for legacy custom plugins or build helper classes.",
            descriptionFa = "کدهای گرووی برای پلاگین‌ها یا کلاس‌های کمکی بیلد در پروژه‌های قدیمی‌تر.",
            isDirectory = true
        ),

        // 4. Modules
        GradleFileItem(
            path = "app/build.gradle.kts",
            category = GradleCategory.MODULES,
            titleEn = "Main App Module Build Script",
            titleFa = "کانفیگ ماژول اصلی برنامه (app/build.gradle.kts)",
            descriptionEn = "Configures applicationId, compileSdk, minSdk, targetSdk, dependencies, signingConfigs, and build types.",
            descriptionFa = "تنظیم شناسه برنامه (applicationId)، نسخه‌های SDK، کتابخانه‌ها، گواهی امضا و انواع بیلد (Debug / Release)."
        ),
        GradleFileItem(
            path = "app/build.gradle",
            category = GradleCategory.MODULES,
            titleEn = "Main App Module Build Script (Groovy)",
            titleFa = "کانفیگ ماژول اصلی به زبان Groovy",
            descriptionEn = "Traditional Groovy build script for the primary Android application module.",
            descriptionFa = "اسکریپت سنتی ماژول اندروید با دستور زبان Groovy."
        ),
        GradleFileItem(
            path = "module1/build.gradle.kts",
            category = GradleCategory.MODULES,
            titleEn = "Sub-Module 1 (Kotlin DSL)",
            titleFa = "ماژول فرعی ۱ (Kotlin DSL)",
            descriptionEn = "Independent feature or library module build configuration using Kotlin DSL.",
            descriptionFa = "پیکربندی ماژول اختصاصی فیچر یا کتابخانه فرعی ۱ با کاتلین DSL."
        ),
        GradleFileItem(
            path = "module1/build.gradle",
            category = GradleCategory.MODULES,
            titleEn = "Sub-Module 1 (Groovy)",
            titleFa = "ماژول فرعی ۱ (Groovy)",
            descriptionEn = "Groovy build configuration for module 1.",
            descriptionFa = "پیکربندی ماژول فرعی ۱ با دستور زبان Groovy."
        ),
        GradleFileItem(
            path = "module2/build.gradle.kts",
            category = GradleCategory.MODULES,
            titleEn = "Sub-Module 2 (Kotlin DSL)",
            titleFa = "ماژول فرعی ۲ (Kotlin DSL)",
            descriptionEn = "Independent feature or library module build configuration using Kotlin DSL.",
            descriptionFa = "پیکربندی ماژول اختصاصی فیچر یا کتابخانه فرعی ۲ با کاتلین DSL."
        ),
        GradleFileItem(
            path = "module2/build.gradle",
            category = GradleCategory.MODULES,
            titleEn = "Sub-Module 2 (Groovy)",
            titleFa = "ماژول فرعی ۲ (Groovy)",
            descriptionEn = "Groovy build configuration for module 2.",
            descriptionFa = "پیکربندی ماژول فرعی ۲ با دستور زبان Groovy."
        ),

        // 5. Output and Cache Folders
        GradleFileItem(
            path = ".gradle/",
            category = GradleCategory.OUTPUT_CACHE,
            titleEn = "Project Gradle Internal Cache",
            titleFa = "کش داخلی گرادل پروژه (.gradle/)",
            descriptionEn = "Stores local project incremental task execution caches, file hashes, and build logs. Added to .gitignore.",
            descriptionFa = "محل ذخیره کش تسک‌های افزایشی، هش فایل‌ها و لاگ‌های داخلی پروژه. در .gitignore قرار می‌گیرد.",
            isDirectory = true,
            isSensitiveOrIgnored = true
        ),
        GradleFileItem(
            path = "build/",
            category = GradleCategory.OUTPUT_CACHE,
            titleEn = "Root Build Output Directory",
            titleFa = "پوشه خروجی بیلد ریشه (build/)",
            descriptionEn = "Contains temporary intermediates generated during root project tasks. Cleaned via `./gradlew clean`.",
            descriptionFa = "محل نگهداری فایل‌های موقت تولید شده توسط گرادل سطح ریشه. با دستور clean کاملاً پاک می‌شود.",
            isDirectory = true,
            isSensitiveOrIgnored = true
        ),
        GradleFileItem(
            path = "app/build/",
            category = GradleCategory.OUTPUT_CACHE,
            titleEn = "App Module Build Output",
            titleFa = "پوشه خروجی ماژول برنامه (app/build/)",
            descriptionEn = "Contains compiled classes, DEX files, APKs, AAB bundles, resource tables, and lint reports.",
            descriptionFa = "حاوی کلاس‌های کامپایل شده، کدهای DEX، فایل‌های خروجی نهایی APK و AAB و گزارش‌های Lint.",
            isDirectory = true,
            isSensitiveOrIgnored = true
        ),
        GradleFileItem(
            path = "module1/build/",
            category = GradleCategory.OUTPUT_CACHE,
            titleEn = "Module 1 Build Output",
            titleFa = "پوشه خروجی ماژول ۱ (module1/build/)",
            descriptionEn = "Output artifacts and intermediates for module 1.",
            descriptionFa = "آرتیفکت‌ها و فایل‌های موقت کامپایل ماژول ۱.",
            isDirectory = true,
            isSensitiveOrIgnored = true
        ),
        GradleFileItem(
            path = "module2/build/",
            category = GradleCategory.OUTPUT_CACHE,
            titleEn = "Module 2 Build Output",
            titleFa = "پوشه خروجی ماژول ۲ (module2/build/)",
            descriptionEn = "Output artifacts and intermediates for module 2.",
            descriptionFa = "آرتیفکت‌ها و فایل‌های موقت کامپایل ماژول ۲.",
            isDirectory = true,
            isSensitiveOrIgnored = true
        ),

        // 6. Global Linux
        GradleFileItem(
            path = "~/.gradle/gradle.properties",
            category = GradleCategory.GLOBAL_LINUX,
            titleEn = "Global Gradle Properties (Linux)",
            titleFa = "تنظیمات سراسری گرادل در لینوکس",
            descriptionEn = "Global settings applied to all Gradle projects run by the user. Frequently used for proxy, JVM memory, and credentials.",
            descriptionFa = "تنظیمات سراسری برای همه پروژه‌ها در لینوکس؛ محل قرار دادن پروکسی، تنظیمات رم و کلیدهای دسترسی خصوصی."
        ),
        GradleFileItem(
            path = "~/.gradle/init.gradle",
            category = GradleCategory.GLOBAL_LINUX,
            titleEn = "Global Init Script (Groovy)",
            titleFa = "اسکریپت اولیه سراسری (init.gradle)",
            descriptionEn = "Initialization script executed before any project build begins; can inject enterprise repositories or logging.",
            descriptionFa = "اسکریپت آغازین که قبل از شروع هر پروژه اجرا می‌شود؛ مناسب برای تزریق مخازن سازمانی یا لاگینگ سراسری."
        ),
        GradleFileItem(
            path = "~/.gradle/init.gradle.kts",
            category = GradleCategory.GLOBAL_LINUX,
            titleEn = "Global Init Script (Kotlin DSL)",
            titleFa = "اسکریپت اولیه سراسری به زبان کاتلین",
            descriptionEn = "Kotlin DSL version of the global initialization script.",
            descriptionFa = "نسخه کاتلین DSL اسکریپت اولیه سراسری سیستم."
        ),
        GradleFileItem(
            path = "~/.gradle/init.d/",
            category = GradleCategory.GLOBAL_LINUX,
            titleEn = "Global Initialization Scripts Directory",
            titleFa = "پوشه اسکریپت‌های اولیه سراسری (init.d/)",
            descriptionEn = "Contains multiple initialization scripts executed in alphabetical order before any build starts.",
            descriptionFa = "پوشه‌ای حاوی چندین اسکریپت اولیه که به ترتیب حروف الفبا قبل از اجرای پروژه‌ها لود می‌شوند.",
            isDirectory = true
        ),
        GradleFileItem(
            path = "~/.gradle/wrapper/dists/",
            category = GradleCategory.GLOBAL_LINUX,
            titleEn = "Downloaded Gradle Distributions Cache",
            titleFa = "کش فایل‌های زیپ و توزیع‌های گرادل",
            descriptionEn = "Stores downloaded Gradle zip distributions unpacked and shared across all projects.",
            descriptionFa = "محل ذخیره فایل‌های فشرده و اکسترکت شده نسخه‌های مختلف گرادل دانلود شده توسط Wrapper.",
            isDirectory = true
        ),
        GradleFileItem(
            path = "~/.gradle/caches/",
            category = GradleCategory.GLOBAL_LINUX,
            titleEn = "Global Dependency & Artifact Cache",
            titleFa = "کش سراسری کتابخانه‌ها و وابستگی‌ها",
            descriptionEn = "Massive global cache containing downloaded JAR/AAR dependencies from MavenCentral/Google, transform caches, and task output cache.",
            descriptionFa = "کش عظیم فایل‌های JAR و AAR دانلود شده از MavenCentral/Google، کدهای تبدیل‌شده و خروجی تسک‌ها.",
            isDirectory = true
        ),
        GradleFileItem(
            path = "~/.gradle/daemon/",
            category = GradleCategory.GLOBAL_LINUX,
            titleEn = "Gradle Daemon Logs & Registry",
            titleFa = "رجیستری و لاگ‌های دیمن گرادل",
            descriptionEn = "Tracks running background daemon processes, memory limits, and daemon execution logs.",
            descriptionFa = "لیست فرایندهای پس‌زمینه دیمن در حال اجرا، محدودیت‌های رم و لاگ‌های دیباگ عملکرد گرادل.",
            isDirectory = true
        ),
        GradleFileItem(
            path = "~/.gradle/native/",
            category = GradleCategory.GLOBAL_LINUX,
            titleEn = "Platform Native Binaries",
            titleFa = "کتابخانه‌های نیتیو سیستم‌عامل",
            descriptionEn = "Native C/C++ libraries used by Gradle for low-level file system watching and terminal interactions.",
            descriptionFa = "کتابخانه‌های نیتیو کامپایل شده برای مانیتورینگ فایل‌سیستم و تسریع تعاملات گرادل با سیستم‌عامل.",
            isDirectory = true
        ),

        // 7. Global Windows
        GradleFileItem(
            path = "C:\\Users\\<User>\\.gradle\\gradle.properties",
            category = GradleCategory.GLOBAL_WINDOWS,
            titleEn = "Global Gradle Properties (Windows)",
            titleFa = "تنظیمات سراسری گرادل در ویندوز",
            descriptionEn = "Windows user profile Gradle configuration file. Controls JVM arguments, proxy settings, and global flags.",
            descriptionFa = "فایل تنظیمات سراسری گرادل در پروفایل کاربر ویندوز جهت تنظیم پروکسی، حافظه رم و فلگ‌ها."
        ),
        GradleFileItem(
            path = "C:\\Users\\<User>\\.gradle\\init.gradle",
            category = GradleCategory.GLOBAL_WINDOWS,
            titleEn = "Global Windows Init Script (Groovy)",
            titleFa = "اسکریپت اولیه سراسری در ویندوز (Groovy)",
            descriptionEn = "Global pre-build script on Windows.",
            descriptionFa = "اسکریپت پیش‌اجرای سراسری در ویندوز با زبان گرووی."
        ),
        GradleFileItem(
            path = "C:\\Users\\<User>\\.gradle\\init.gradle.kts",
            category = GradleCategory.GLOBAL_WINDOWS,
            titleEn = "Global Windows Init Script (Kotlin)",
            titleFa = "اسکریپت اولیه سراسری در ویندوز (Kotlin)",
            descriptionEn = "Global pre-build script on Windows in Kotlin DSL.",
            descriptionFa = "اسکریپت پیش‌اجرای سراسری در ویندوز با نگارش کاتلین DSL."
        ),
        GradleFileItem(
            path = "C:\\Users\\<User>\\.gradle\\init.d\\",
            category = GradleCategory.GLOBAL_WINDOWS,
            titleEn = "Windows Init Scripts Directory",
            titleFa = "پوشه اسکریپت‌های اولیه در ویندوز",
            descriptionEn = "Directory containing Windows initialization scripts.",
            descriptionFa = "دایرکتوری اسکریپت‌های اولیه سراسری در سیستم‌عامل ویندوز.",
            isDirectory = true
        ),
        GradleFileItem(
            path = "C:\\Users\\<User>\\.gradle\\wrapper\\dists\\",
            category = GradleCategory.GLOBAL_WINDOWS,
            titleEn = "Windows Wrapper Distributions Cache",
            titleFa = "کش توزیع‌های دانلود شده ورپر در ویندوز",
            descriptionEn = "Shared location for Gradle zip distributions downloaded by gradlew.bat.",
            descriptionFa = "محل نگهداری فایل‌های توزیع گرادل دانلود شده با فایل gradlew.bat در ویندوز.",
            isDirectory = true
        ),
        GradleFileItem(
            path = "C:\\Users\\<User>\\.gradle\\caches\\",
            category = GradleCategory.GLOBAL_WINDOWS,
            titleEn = "Windows Dependency Cache",
            titleFa = "کش سراسری پکیج‌ها در ویندوز",
            descriptionEn = "Global repository of downloaded Maven dependencies on Windows.",
            descriptionFa = "کش سراسری کلیه کتابخانه‌ها و پلاگین‌های دانلود شده در سیستم ویندوز.",
            isDirectory = true
        ),
        GradleFileItem(
            path = "C:\\Users\\<User>\\.gradle\\daemon\\",
            category = GradleCategory.GLOBAL_WINDOWS,
            titleEn = "Windows Daemon Processes & Logs",
            titleFa = "فرایندها و لاگ‌های دیمن در ویندوز",
            descriptionEn = "Maintains lock files, process registries, and logs for background Gradle daemons on Windows.",
            descriptionFa = "فایل‌های قفل، رجیستری پروسه‌ها و لاگ‌های دیمن گرادل در سیستم ویندوز.",
            isDirectory = true
        )
    )
}
