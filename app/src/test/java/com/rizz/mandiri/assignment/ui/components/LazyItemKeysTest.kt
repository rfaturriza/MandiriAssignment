package com.rizz.mandiri.assignment.ui.components

import org.junit.Assert.assertNotEquals
import org.junit.Test

class LazyItemKeysTest {

    @Test
    fun `uniqueItemKey keeps duplicate ids distinct across positions`() {
        val first = uniqueItemKey("122", 0)
        val second = uniqueItemKey("122", 1)

        assertNotEquals(first, second)
    }
}
