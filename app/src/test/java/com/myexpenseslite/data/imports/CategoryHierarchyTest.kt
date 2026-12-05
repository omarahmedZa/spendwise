package com.myexpenseslite.data.imports

import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

private class FakeCategoryRepository(initial: List<Category> = emptyList()) : CategoryRepository {
    private val state = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0L) + 1

    override fun observeCategories(): Flow<List<Category>> = state
    override fun observeCategory(id: Long): Flow<Category?> = flowOf(state.value.firstOrNull { it.id == id })
    override fun observeAncestorChain(id: Long): Flow<List<Category>> = flowOf(emptyList())
    override fun observeSubtreeCategoryIds(id: Long): Flow<Set<Long>> = flowOf(emptySet())

    override suspend fun upsert(category: Category): Long {
        val id = if (category.id == 0L) nextId++ else category.id
        state.value = state.value.filterNot { it.id == id } + category.copy(id = id)
        return id
    }

    override suspend fun delete(category: Category) {
        state.value = state.value.filterNot { it.id == category.id }
    }

    fun current(): List<Category> = state.value
}

class CategoryHierarchyTest {

    @Test
    fun `creates a parent and child`() = runTest {
        val repo = FakeCategoryRepository()
        val hierarchy = CategoryHierarchy(repo)

        val leafId = hierarchy.ensure("Food > Restaurant")

        val categories = repo.current()
        assertEquals(2, categories.size)
        val parent = categories.single { it.name == "Food" }
        val child = categories.single { it.name == "Restaurant" }
        assertEquals(parent.id, child.parentId)
        assertEquals(child.id, leafId)
    }

    @Test
    fun `reuses an existing parent and child`() = runTest {
        val repo = FakeCategoryRepository()
        val hierarchy = CategoryHierarchy(repo)

        val first = hierarchy.ensure("Food > Restaurant")
        val second = hierarchy.ensure("Food > Restaurant")

        assertEquals(first, second)
        assertEquals(2, repo.current().size)
    }

    @Test
    fun `creates a new parent for another path`() = runTest {
        val repo = FakeCategoryRepository()
        val hierarchy = CategoryHierarchy(repo)

        hierarchy.ensure("Food > Restaurant")
        hierarchy.ensure("Car > Fuel")

        val names = repo.current().map { it.name }.toSet()
        assertEquals(setOf("Food", "Restaurant", "Car", "Fuel"), names)
    }

    @Test
    fun `single segment reuses a top level category`() = runTest {
        val food = Category(id = 5L, name = "Food")
        val repo = FakeCategoryRepository(listOf(food))
        val hierarchy = CategoryHierarchy(repo)

        assertEquals(5L, hierarchy.ensure("Food"))
        assertEquals(1, repo.current().size)
    }

    @Test
    fun `same leaf under different parents stays distinct`() = runTest {
        val repo = FakeCategoryRepository()
        val hierarchy = CategoryHierarchy(repo)

        val foodOther = hierarchy.ensure("Food > Other")
        val carOther = hierarchy.ensure("Car > Other")

        assertNotEquals(foodOther, carOther)
        val others = repo.current().filter { it.name == "Other" }
        assertEquals(2, others.size)
        assertEquals(2, others.map { it.parentId }.toSet().size)
    }

    @Test
    fun `blank category returns null`() = runTest {
        val repo = FakeCategoryRepository()
        val hierarchy = CategoryHierarchy(repo)

        assertEquals(null, hierarchy.ensure("  "))
        assertEquals(0, repo.current().size)
    }
}
