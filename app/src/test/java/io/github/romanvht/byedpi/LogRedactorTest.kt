package io.github.romanvht.byedpi

import io.github.romanvht.byedpi.utility.LogRedactor
import org.junit.Assert.assertEquals
import org.junit.Test

class LogRedactorTest {
    @Test fun redactProxySecretAndPreserveDiagnostics() {
        val secret = "0123456789abcdef".repeat(2)
        assertEquals("tg://proxy?secret=[REDACTED]&port=1082", LogRedactor.redact("tg://proxy?secret=dd$secret&port=1082"))
        assertEquals("key: [REDACTED]", LogRedactor.redact("key: $secret"))
        assertEquals("listening 127.0.0.1:1082", LogRedactor.redact("listening 127.0.0.1:1082"))
    }
}
