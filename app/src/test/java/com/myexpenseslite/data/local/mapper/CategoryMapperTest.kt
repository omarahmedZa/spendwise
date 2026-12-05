package com.myexpenseslite.data.local.mapper

import com.myexpenseslite.data.local.entity.CategoryEntity
import com.myexpenseslite.domain.model.Category
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CategoryMapperTest {

    @Test
    fun `maps icon between entity and domain`() {
        val entity = CategoryEntity(id = 1L, name = "Food", parentId = null, isArchived = false, icon = "Restaurant")
        val domain = entity.toDomain()

        assertEquals("Restaurant", domain.icon)
        assertEquals(entity, domain.toEntity())
    }

    @Test
    fun `maps null icon by default`() {
        val entity = CategoryEntity(id = 2L, name = "Misc")
        val domain = entity.toDomain()

        assertNull(domain.icon)
        assertNull(domain.toEntity().icon)
    }
}