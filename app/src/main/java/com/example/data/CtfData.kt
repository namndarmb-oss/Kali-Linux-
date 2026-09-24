package com.example.data

import com.example.model.CtfChallenge

object CtfData {
    val challenges: List<CtfChallenge> = listOf(
        CtfChallenge(
            id = "crypto_b64",
            titleEn = "Base64 Mystery",
            titleFa = "راز Base64",
            category = "Cryptography",
            points = 50,
            difficultyEn = "Easy",
            difficultyFa = "آسان",
            questionEn = "Decode this string to find the secret flag: 'S2FsaXtnMG9kX2ozYl9oYWNrM3J9'",
            questionFa = "این رشته رمزگذاری شده را رمزگشایی کنید تا پرچم مخفی را بیابید: 'S2FsaXtnMG9kX2ozYl9oYWNrM3J9'",
            hintEn = "Use the Crypto tab or run 'echo <string> | base64 -d' in the terminal.",
            hintFa = "از تب رمزنگاری برنامه یا دستور base64 در ترمینال استفاده کنید.",
            answer = "Kali{g0od_j3b_hack3r}"
        ),
        CtfChallenge(
            id = "crypto_rot13",
            titleEn = "Caesar's Secret (ROT13)",
            titleFa = "رمز باستانی سزار (ROT13)",
            category = "Cryptography",
            points = 75,
            difficultyEn = "Easy",
            difficultyFa = "آسان",
            questionEn = "Decode this ROT13 ciphertext: 'Xnyv{ebg13_vf_abg_rapelcgvba}'",
            questionFa = "این متن کد شده به روش سزار (ROT13) را دیکود کنید: 'Xnyv{ebg13_vf_abg_rapelcgvba}'",
            hintEn = "Each letter is shifted by 13 positions in the Latin alphabet.",
            hintFa = "هر حرف ۱۳ کاراکتر به جلو شیفت پیدا کرده است. در تب ابزار رمزنگاری قابل حل است.",
            answer = "Kali{rot13_is_not_encryption}"
        ),
        CtfChallenge(
            id = "crypto_hex",
            titleEn = "Hexadecimal Stream",
            titleFa = "جریان هگزادسیمال",
            category = "Encoding",
            points = 100,
            difficultyEn = "Medium",
            difficultyFa = "متوسط",
            questionEn = "Convert this Hex stream to plain text: '4b616c697b6e657468756e7465725f726f636b737d'",
            questionFa = "این بایت‌های هگز را به متن ساده تبدیل کنید: '4b616c697b6e657468756e7465725f726f636b737d'",
            hintEn = "4B is ASCII 75 ('K'). Decode pairs of two hex chars.",
            hintFa = "جفت‌های دو کاراکتری هگز نشان‌دهنده کدهای اسکی هستند.",
            answer = "Kali{nethunter_rocks}"
        ),
        CtfChallenge(
            id = "net_port",
            titleEn = "Default SSH Port",
            titleFa = "پورت استاندارد SSH",
            category = "Networking",
            points = 50,
            difficultyEn = "Easy",
            difficultyFa = "آسان",
            questionEn = "What is the standard IANA TCP port number for Secure Shell (SSH)?",
            questionFa = "شماره پورت پیش‌فرض و استاندارد پروتکل امن SSH چیست؟",
            hintEn = "It comes right after Telnet (23) in standard assignments.",
            hintFa = "یک عدد دو رقمی قبل از پورت ۲۳ است.",
            answer = "22"
        ),
        CtfChallenge(
            id = "linux_cmd",
            titleEn = "Root User ID",
            titleFa = "شناسه کاربری روت (UID)",
            category = "Linux System",
            points = 75,
            difficultyEn = "Easy",
            difficultyFa = "آسان",
            questionEn = "In Linux / Unix systems, what is the numerical User ID (UID) of the root superuser?",
            questionFa = "در سیستم‌عامل لینوکس و کالی، شناسه کاربری عددی (UID) کاربر root برابر چند است؟",
            hintEn = "Run 'id' or check /etc/passwd in Linux.",
            hintFa = "اولین عدد در سیستم اعداد حسابی است.",
            answer = "0"
        ),
        CtfChallenge(
            id = "hash_crack",
            titleEn = "MD5 Hash Recovery",
            titleFa = "شکستن هش MD5",
            category = "Password Cracking",
            points = 120,
            difficultyEn = "Medium",
            difficultyFa = "متوسط",
            questionEn = "Find the original plaintext of this MD5 hash: '5f4dcc3b5aa765d61d8327deb882cf99'",
            questionFa = "متن اصلی این هش MD5 را کشف کنید: '5f4dcc3b5aa765d61d8327deb882cf99'",
            hintEn = "It is one of the most common words in English used for authentication.",
            hintFa = "یکی از رایج‌ترین واژه‌های انگلیسی برای ورود به سامانه‌هاست (password).",
            answer = "password"
        )
    )
}
