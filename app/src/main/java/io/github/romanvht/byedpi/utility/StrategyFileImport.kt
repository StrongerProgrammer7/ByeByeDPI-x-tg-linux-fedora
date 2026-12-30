package io.github.romanvht.byedpi.utility

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.IOException

/** Keep only the document explicitly selected by the user, in private storage. */
object StrategyFileImport {
    private const val MAX_BYTES = 16L * 1024 * 1024

    fun copy(context: Context, uri: Uri): File {
        require(uri.scheme == "content")
        val dir = File(context.filesDir, "strategy-files")
        if (!dir.isDirectory && !dir.mkdirs()) throw IOException("Could not create strategy directory")
        val destination = File.createTempFile("strategy-", ".dat", dir)
        try {
            val input = context.contentResolver.openInputStream(uri)
                ?: throw IOException("Cannot open selected document")
            input.use { source ->
                destination.outputStream().use { output ->
                    val buffer = ByteArray(8192)
                    var total = 0L
                    while (true) {
                        val count = source.read(buffer)
                        if (count < 0) break
                        total += count
                        if (total > MAX_BYTES) throw IOException("Strategy file exceeds size limit")
                        output.write(buffer, 0, count)
                    }
                }
            }
            return destination
        } catch (e: Exception) {
            destination.delete()
            throw e
        }
    }
}
