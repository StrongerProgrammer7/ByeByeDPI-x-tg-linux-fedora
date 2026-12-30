package io.github.romanvht.byedpi.utility

import android.content.Context
import android.os.Build
import android.os.Environment
import java.io.File

object StorageUtils {
    fun getRoots(context: Context): List<File> {
        val roots = mutableListOf<File>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // The system picker handles shared documents. The fallback is scoped
            // to app-specific export folders, even if a legacy grant survives.
            for (directory in context.getExternalFilesDirs("exports")) {
                addRoot(roots, directory)
            }
            val privateExports = File(context.filesDir, "exports").apply { mkdirs() }
            addRoot(roots, privateExports)
            return roots
        } else {
            addRoot(roots, Environment.getExternalStorageDirectory())
            val externalDirectories = context.getExternalFilesDirs(null)
            for (directory in externalDirectories) {
                if (directory == null) continue

                val marker = "${File.separator}Android${File.separator}"
                val rootPath = directory.absolutePath.substringBefore(marker)
                addRoot(roots, File(rootPath))
            }
        }

        if (roots.isEmpty()) {
            addRoot(roots, Environment.getExternalStorageDirectory())
        }

        return roots
    }

    fun isInside(file: File, root: File): Boolean {
        return try {
            val filePath = file.canonicalPath
            val rootPath = root.canonicalPath
            filePath == rootPath || filePath.startsWith(rootPath + File.separator)
        } catch (_: Exception) {
            false
        }
    }

    private fun addRoot(roots: MutableList<File>, root: File?) {
        if (root == null || !root.exists() || !root.canRead()) return

        for (existingRoot in roots) {
            if (existingRoot.absolutePath == root.absolutePath) return
        }

        roots.add(root)
    }
}
