package com.myexpenseslite.presentation.category

import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.repository.CategoryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CategoriesViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `onIconChange updates icon input and save persists icon`() = runTest(dispatcher) {
        val repo = FakeCategoryRepository()
        val vm = CategoriesViewModel(repo)
        advanceUntilIdle()

        vm.onNameChange("Food")
        vm.onIconChange("🍔")
        vm.onSave()
        advanceUntilIdle()

        assertEquals(1, repo.categories.size)
        assertEquals("🍔", repo.categories.single().icon)
        assertNull(vm.uiState.value.iconInput)
    }

    @Test
    fun `startEdit loads icon and save can clear it`() = runTest(dispatcher) {
        val repo = FakeCategoryRepository(
            initialCategories = listOf(Category(id = 1L, name = "Food", icon = "🍔"))
        )
        val vm = CategoriesViewModel(repo)
        advanceUntilIdle()

        vm.startEdit(repo.categories.single())
        assertEquals("🍔", vm.uiState.value.iconInput)

        vm.onIconChange(null)
        vm.onSave()
        advanceUntilIdle()

        assertEquals(null, repo.categories.single().icon)
    }

    private class FakeCategoryRepository(
        initialCategories: List<Category> = emptyList(),
    ) : CategoryRepository {
        val categories = initialCategories.toMutableList()
        private val flow = MutableStateFlow(categories.toList())
        private var nextId = (categories.maxOfOrNull { it.id } ?: 0L) + 1L

        override fun observeCategories(): Flow<List<Category>> = flow

        override fun observeCategory(id: Long): Flow<Category?> = flow.map { list -> list.firstOrNull { it.id == id } }

        override fun observeAncestorChain(id: Long): Flow<List<Category>> = flow.map { emptyList() }

        override fun observeSubtreeCategoryIds(id: Long): Flow<Set<Long>> = flow.map { setOf(id) }

        override suspend fun upsert(category: Category): Long {
            val id = if (category.id == 0L) nextId++ else category.id
            val record = category.copy(id = id)
            val idx = categories.indexOfFirst { it.id == id }
            if (idx >= 0) categories[idx] = record else categories.add(record)
            flow.value = categories.toList()
            return id
        }

        override suspend fun delete(category: Category) {
            categories.removeAll { it.id == category.id }
            flow.value = categories.toList()
        }
    }
}