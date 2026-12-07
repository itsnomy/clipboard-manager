package com.pocketdev.clipboard_manager.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Patterns

object UrlDetector {

    private val extraUrlRegex = Regex(
        """(?:https?://|www\.)[^\s<>"{}|\\^`\[\]]+""",
        RegexOption.IGNORE_CASE
    )

    fun extractUrls(vararg texts: String): List<String> {
        val combined = texts.filter { it.isNotBlank() }.joinToString("\n")
        if (combined.isBlank()) return emptyList()

        val found = LinkedHashSet<String>()
        val matcher = Patterns.WEB_URL.matcher(combined)
        while (matcher.find()) {
            val raw = matcher.group()?.trim()?.trimEnd('.', ',', ';', ')', ']', '>', '!', '?') ?: continue
            // Require either explicit scheme, www., or a dot with valid TLD characters
            if (raw.startsWith("http://", ignoreCase = true) ||
                raw.startsWith("https://", ignoreCase = true) ||
                raw.startsWith("www.", ignoreCase = true) ||
                (raw.contains('.') && !raw.contains('@') && raw.substringAfterLast('.').length in 2..12)
            ) {
                found.add(normalizeUrl(raw))
            }
        }
        extraUrlRegex.findAll(combined).forEach { m ->
            val raw = m.value.trimEnd('.', ',', ';', ')', ']', '>', '!', '?')
            found.add(normalizeUrl(raw))
        }
        return found.toList()
    }

    fun normalizeUrl(url: String): String {
        val trimmed = url.trim()
        return if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        ) {
            trimmed
        } else {
            "https://$trimmed"
        }
    }

    fun extractDomain(url: String): String {
        return try {
            val host = Uri.parse(normalizeUrl(url)).host
            host?.removePrefix("www.") ?: url
        } catch (_: Exception) {
            url
        }
    }

    fun openUrl(context: Context, url: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalizeUrl(url))).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
