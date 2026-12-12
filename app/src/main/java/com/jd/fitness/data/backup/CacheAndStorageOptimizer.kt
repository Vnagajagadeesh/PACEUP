package com.jd.fitness.data.backup

import android.content.Context
import java.io.File

object CacheAndStorageOptimizer {

    /**
     * Cleans only temporary scanner/image cache files in cacheDir older than maxAgeMs.
     * Never touches Room databases, DataStore, or user-exported backups.
     */
    fun cleanupTempCache(context: Context, maxAgeMs: Long = 24 * 60 * 60 * 1000L): Int {
        val cacheDir = context.cacheDir ?: return 0
        val cutoff = System.currentTimeMillis() - maxAgeMs
        var deletedCount = 0
        cacheDir.listFiles()?.forEach { file ->
            if (file.isFile && (file.name.endsWith(".jpg") || file.name.endsWith(".tmp")) && file.lastModified() < cutoff) {
                if (file.delete()) deletedCount++
            }
        }
        return deletedCount
    }

    fun getCacheSizeBytes(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }
}
