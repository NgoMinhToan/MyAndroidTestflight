package dev.minhtoan.mytestflight.navigation

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WindowLayoutTest {

    @Test
    fun `phone shows two panes only when held sideways`() {
        assertFalse(windowLayoutFor(width = 400.dp, height = 860.dp).twoPane)
        assertTrue(windowLayoutFor(width = 860.dp, height = 400.dp).twoPane)
        assertTrue(windowLayoutFor(width = 640.dp, height = 360.dp).twoPane)
    }

    @Test
    fun `medium portrait window keeps one pane and a large one gets two`() {
        assertFalse(windowLayoutFor(width = 700.dp, height = 1000.dp).twoPane)
        assertTrue(windowLayoutFor(width = 900.dp, height = 1280.dp).twoPane)
    }

    @Test
    fun `half of a landscape phone is too narrow for two panes`() {
        assertFalse(windowLayoutFor(width = 425.dp, height = 400.dp).twoPane)
    }

    @Test
    fun `headers shrink only in short windows`() {
        assertTrue(windowLayoutFor(width = 860.dp, height = 400.dp).compactHeight)
        assertFalse(windowLayoutFor(width = 1280.dp, height = 800.dp).compactHeight)
    }

    @Test
    fun `list pane stays between readable limits`() {
        assertEquals(280.dp, windowLayoutFor(width = 640.dp, height = 360.dp).listPaneWidth)
        assertEquals(400.dp, windowLayoutFor(width = 1600.dp, height = 900.dp).listPaneWidth)
    }
}
