package io.github.romanvht.byedpi.utility

/** Redact MTProto keys (32+ hex digits, including dd/ee prefixes) and URL secrets. */
object LogRedactor {
    private val secretField = Regex("""(?i)(\bsecret\s*[:=]\s*)([0-9a-f]{32,})""")
    private val longHex = Regex("""(?i)(?<![0-9a-f])[0-9a-f]{32,}(?![0-9a-f])""")

    fun redact(text: String): String {
        return longHex.replace(secretField.replace(text) { match ->
            match.groupValues[1] + "[REDACTED]"
        }, "[REDACTED]")
    }
}
