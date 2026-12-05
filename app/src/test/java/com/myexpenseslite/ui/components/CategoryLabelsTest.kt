package com.myexpenseslite.ui.components

import com.myexpenseslite.domain.model.Category
import org.junit.Assert.assertEquals
import org.junit.Test

class CategoryLabelsTest {

    @Test
    fun `builds full paths for a three level tree`() {
        val labels = categoryLabels(
            listOf(
                Category(id = 1, name = "Food"),
                Category(id = 2, name = "Restaurant", parentId = 1),
                Category(id = 3, name = "Dinner", parentId = 2),
            ),
        )
        assertEquals("Food", labels[1])
        assertEquals("Food > Restaurant", labels[2])
        assertEquals("Food > Restaurant > Dinner", labels[3])
    }

    @Test
    fun `same leaf under different parents stays distinct`() {
        val labels = categoryLabels(
            listOf(
                Category(id = 1, name = "Food"),
                Category(id = 2, name = "Car"),
                Category(id = 3, name = "Other", parentId = 1),
                Category(id = 4, name = "Other", parentId = 2),
            ),
        )
        assertEquals("Food > Other", labels[3])
        assertEquals("Car > Other", labels[4])
    }

    @Test
    fun `orphan falls back to its own name`() {
        val labels = categoryLabels(listOf(Category(id = 7, name = "Orphan", parentId = 99)))
        assertEquals("Orphan", labels[7])
    }
}
