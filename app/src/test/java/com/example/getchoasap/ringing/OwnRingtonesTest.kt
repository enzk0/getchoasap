package com.example.getchoasap.ringing

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.IOException
import java.io.InputStream

class OwnRingtonesTest {
    @get:Rule
    val temporary = TemporaryFolder()
    private val ringtones by lazy { OwnRingtones(temporary.root.resolve("ringtones")) }
    private val song = byteArrayOf(1, 2, 3)

    @Test
    fun aCopyHasTheSameContentAndKeepsItsName() {
        val copy = ringtones.add("my-song.mp3", song.inputStream())
        assertArrayEquals(song, copy.readBytes())
        assertEquals("my-song", OwnRingtones.nameOf(copy.name))
    }

    @Test
    fun twoSongsWithOneNameStayApart() {
        assertNotEquals(ringtones.add("a.mp3", song.inputStream()), ringtones.add("a.mp3", song.inputStream()))
    }

    @Test
    fun aNameCannotLeaveTheFolder() {
        val copy = ringtones.add("../../a.mp3", song.inputStream())
        assertEquals(temporary.root.resolve("ringtones"), copy.parentFile)
    }

    @Test
    fun aFailedCopyLeavesNothingBehind() {
        val broken = object : InputStream() {
            override fun read(): Int = throw IOException("gone")
        }
        assertTrue(runCatching { ringtones.add("a.mp3", broken) }.isFailure)
        assertEquals(0, temporary.root.resolve("ringtones").listFiles()!!.size)
    }

    @Test
    fun unusedCopiesAreDeleted() {
        val used = ringtones.add("used.mp3", song.inputStream())
        val unused = ringtones.add("unused.mp3", song.inputStream())
        ringtones.deleteUnused(setOf(used.name))
        assertTrue(used.exists())
        assertFalse(unused.exists())
    }
}
