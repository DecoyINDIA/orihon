package com.orihon.app.platform

import android.app.WallpaperManager.FLAG_LOCK
import android.app.WallpaperManager.FLAG_SYSTEM
import org.junit.Assert.assertEquals
import org.junit.Test

class WallpaperSurfaceTest {
    @Test
    fun explicitDestinationsDoNotChangeDuringUnlock() {
        assertEquals(WallpaperSurface.HOME, wallpaperSurfaceFor(false, FLAG_SYSTEM) { true })
        assertEquals(WallpaperSurface.LOCK_PAPER, wallpaperSurfaceFor(false, FLAG_LOCK) { false })
        assertEquals(WallpaperSurface.PREVIEW, wallpaperSurfaceFor(true, FLAG_LOCK) { true })
    }

    @Test
    fun sharedAndLegacyEnginesFollowKeyguard() {
        for (flags in listOf(0, FLAG_SYSTEM or FLAG_LOCK)) {
            assertEquals(WallpaperSurface.LOCK_PAPER, wallpaperSurfaceFor(false, flags) { true })
            assertEquals(WallpaperSurface.HOME, wallpaperSurfaceFor(false, flags) { false })
        }
    }
}
