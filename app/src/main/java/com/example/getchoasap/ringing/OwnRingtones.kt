package com.example.getchoasap.ringing

import java.io.File
import java.io.InputStream
import java.util.UUID

class OwnRingtones(private val folder: File) {
    fun add(name: String, content: InputStream): File {
        folder.mkdirs()
        val copy = folder.resolve("${UUID.randomUUID()}$SEPARATOR${File(name).name}")
        try {
            copy.outputStream().use { content.copyTo(it) }
        } catch (e: Exception) {
            copy.delete()
            throw e
        }
        return copy
    }

    fun deleteUnused(usedNames: Set<String>) {
        folder.listFiles().orEmpty().filter { it.name !in usedNames }.forEach { it.delete() }
    }

    companion object {
        private const val SEPARATOR = "_"

        fun nameOf(fileName: String): String = fileName.substringAfter(SEPARATOR).substringBeforeLast('.')
    }
}
