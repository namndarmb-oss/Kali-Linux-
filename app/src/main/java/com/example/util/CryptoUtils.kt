package com.example.util

import android.util.Base64
import java.security.MessageDigest
import kotlin.math.log2
import kotlin.math.pow

object CryptoUtils {

    fun hash(input: String, algorithm: String): String {
        return try {
            val md = MessageDigest.getInstance(algorithm)
            val bytes = md.digest(input.toByteArray(Charsets.UTF_8))
            bytes.joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            "Error: ${e.localizedMessage}"
        }
    }

    fun identifyHash(hash: String): List<String> {
        val trimmed = hash.trim()
        val len = trimmed.length
        val isHex = trimmed.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }
        val results = mutableListOf<String>()

        if (trimmed.startsWith("$2a$") || trimmed.startsWith("$2b$") || trimmed.startsWith("$2y$")) {
            results.add("Bcrypt Blowfish (Unix/Web)")
        } else if (trimmed.startsWith("$6$")) {
            results.add("SHA-512 Crypt (Linux Shadow)")
        } else if (trimmed.startsWith("$1$")) {
            results.add("MD5 Crypt (Linux)")
        }

        if (isHex) {
            when (len) {
                32 -> {
                    results.add("MD5 (Message Digest 5)")
                    results.add("NTLM (Windows NT LAN Manager)")
                    results.add("MD4")
                }
                40 -> {
                    results.add("SHA-1 (Secure Hash Algorithm 1)")
                    results.add("MySQL 4.1+ (double SHA-1)")
                    results.add("RIPEMD-160")
                }
                56 -> {
                    results.add("SHA-224")
                }
                64 -> {
                    results.add("SHA-256 (SHA-2 Family)")
                    results.add("Keccak-256 / SHA-3-256")
                }
                96 -> {
                    results.add("SHA-384")
                }
                128 -> {
                    results.add("SHA-512 (SHA-2 Family)")
                    results.add("Whirlpool")
                }
            }
        }
        if (results.isEmpty()) {
            results.add("Unknown hash format (Length: $len chars)")
        }
        return results
    }

    fun toBase64(input: String): String {
        return try {
            Base64.encodeToString(input.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        } catch (e: Exception) {
            "Error: ${e.localizedMessage}"
        }
    }

    fun fromBase64(input: String): String {
        return try {
            String(Base64.decode(input.trim(), Base64.DEFAULT), Charsets.UTF_8)
        } catch (e: Exception) {
            "Error: Invalid Base64 string"
        }
    }

    fun toHex(input: String): String {
        return input.toByteArray(Charsets.UTF_8).joinToString("") { "%02x".format(it) }
    }

    fun fromHex(input: String): String {
        return try {
            val clean = input.replace(" ", "").replace("0x", "").trim()
            if (clean.length % 2 != 0) return "Error: Hex length must be even"
            val bytes = ByteArray(clean.length / 2)
            for (i in clean.indices step 2) {
                bytes[i / 2] = clean.substring(i, i + 2).toInt(16).toByte()
            }
            String(bytes, Charsets.UTF_8)
        } catch (e: Exception) {
            "Error: Invalid Hex format"
        }
    }

    fun rot13(input: String): String {
        val result = StringBuilder()
        for (c in input) {
            when (c) {
                in 'a'..'z' -> {
                    val shifted = ((c - 'a' + 13) % 26 + 'a'.code).toChar()
                    result.append(shifted)
                }
                in 'A'..'Z' -> {
                    val shifted = ((c - 'A' + 13) % 26 + 'A'.code).toChar()
                    result.append(shifted)
                }
                else -> result.append(c)
            }
        }
        return result.toString()
    }

    fun calculateEntropy(password: String): Triple<Double, String, String> {
        if (password.isEmpty()) return Triple(0.0, "Very Weak", "Instant")

        var poolSize = 0
        if (password.any { it.isLowerCase() }) poolSize += 26
        if (password.any { it.isUpperCase() }) poolSize += 26
        if (password.any { it.isDigit() }) poolSize += 10
        if (password.any { !it.isLetterOrDigit() }) poolSize += 33

        if (poolSize == 0) poolSize = 26

        val entropy = password.length * log2(poolSize.toDouble())

        val strength = when {
            entropy < 28 -> "Very Weak (بسیار ضعیف)"
            entropy < 36 -> "Weak (ضعیف)"
            entropy < 60 -> "Moderate (متوسط)"
            entropy < 80 -> "Strong (قوی)"
            else -> "Very Strong / Military Grade (بسیار قوی)"
        }

        val combinations = poolSize.toDouble().pow(password.length.toDouble())
        val ratePerSec = 10_000_000_000.0 // 10 billion hashes/sec on modern GPU cluster
        val seconds = combinations / ratePerSec

        val timeStr = when {
            seconds < 1 -> "Instant (کمتر از ۱ ثانیه)"
            seconds < 60 -> "${seconds.toInt()} seconds (چند ثانیه)"
            seconds < 3600 -> "${(seconds / 60).toInt()} minutes (چند دقیقه)"
            seconds < 86400 -> "${(seconds / 3600).toInt()} hours (چند ساعت)"
            seconds < 31536000 -> "${(seconds / 86400).toInt()} days (چند روز)"
            seconds < 3153600000 -> "${(seconds / 31536000).toInt()} years (چند سال)"
            else -> "Centuries / Uncrackable (چندین قرن)"
        }

        return Triple(entropy, strength, timeStr)
    }

    fun generateWordlist(charset: String, minLen: Int, maxLen: Int, limit: Int = 50): List<String> {
        val chars = charset.ifEmpty { "abc123" }
        val results = mutableListOf<String>()

        fun backtrack(current: String, targetLen: Int) {
            if (results.size >= limit) return
            if (current.length == targetLen) {
                results.add(current)
                return
            }
            for (ch in chars) {
                if (results.size >= limit) break
                backtrack(current + ch, targetLen)
            }
        }

        for (len in minLen.coerceAtLeast(1)..maxLen.coerceAtMost(6)) {
            backtrack("", len)
            if (results.size >= limit) break
        }
        return results
    }
}
