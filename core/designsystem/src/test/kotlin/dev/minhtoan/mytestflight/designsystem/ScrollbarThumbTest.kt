package dev.minhtoan.mytestflight.designsystem

import dev.minhtoan.mytestflight.designsystem.components.ScrollbarThumb
import dev.minhtoan.mytestflight.designsystem.components.scrollbarThumb
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScrollbarThumbTest {

    @Test
    fun `thumb covers the visible share and travels the whole track`() {
        assertEquals(ScrollbarThumb(0f, 200f, 2.5f), thumb(offset = 0, content = 1000))
        assertEquals(ScrollbarThumb(200f, 200f, 2.5f), thumb(offset = 500, content = 1000))
    }

    @Test
    fun `long content keeps a thumb that can still be grabbed`() {
        assertEquals(40f, thumb(offset = 0, content = 100_000)?.length)
    }

    @Test
    fun `content that fits has no thumb`() {
        assertNull(thumb(offset = 0, content = 500))
        assertNull(thumb(offset = 0, content = 505))
    }

    @Test
    fun `unknown sizes have no thumb`() {
        assertNull(thumb(offset = Int.MAX_VALUE, content = 1000))
        assertNull(thumb(offset = 0, content = Int.MAX_VALUE))
    }

    private fun thumb(offset: Int, content: Int) = scrollbarThumb(
        scrollOffset = offset,
        contentSize = content,
        viewportSize = 500,
        trackLength = 400f,
        minThumbLength = 40f,
        minScrollRange = 8f,
    )
}
