package com.myexpenseslite.data.maintenance

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class RepairCategoryRepository(initial: List<Category>) : CategoryRepository {
    val categories = initial.toMutableList()
    var nextId = (initial.maxOfOrNull { it.id } ?: 0L) + 1
    val reassignments = mutableListOf<Pair<Long, Long>>()

    override fun observeCategories(): Flow<List<Category>> = MutableStateFlow(categories.toList())
    override fun observeCategory(id: Long): Flow<Category?> = flowOf(categories.firstOrNull { it.id == id })
    override fun observeAncestorChain(id: Long): Flow<List<Category>> = flowOf(emptyList())
    override fun observeSubtreeCategoryIds(id: Long): Flow<Set<Long>> = flowOf(emptySet())

    override suspend fun upsert(category: Category): Long {
        val id = if (category.id == 0L) nextId++ else category.id
        categories.removeAll { it.id == id }
        categories += category.copy(id = id)
        return id
    }

    override suspend fun delete(category: Category) {
        categories.removeAll { it.id == category.id }
    }

    override suspend fun reassignReferences(fromId: Long, toId: Long) {
        reassignments += fromId to toId
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CategoryHierarchyRepairTest {

    private lateinit var preferences: UserPreferencesRepository

    @Before
    fun setUp() {
        preferences = UserPreferencesRepository(ApplicationProvider.getApplicationContext<Context>())
        preferences.categoryRepairVersion = 0
    }

    @Test
    fun `splits a flat path into a parent and child`() = runTest {
        val repo = RepairCategoryRepository(
            listOf(Category(id = 10L, name = "Food > Restaurant")),
        )
        val repair = CategoryHierarchyRepair(repo, preferences)

        assertTrue(repair.repair(force = true))

        val food = repo.categories.single { it.name == "Food" }
        val restaurant = repo.categories.single { it.name == "Restaurant" }
        assertEquals(food.id, restaurant.parentId)
        assertEquals(10L, restaurant.id)
        assertNull(repo.categories.firstOrNull { it.name == "Food > Restaurant" })
    }

    @Test
    fun `merges into an existing leaf and keeps references`() = runTest {
        val repo = RepairCategoryRepository(
            listOf(
                Category(id = 1L, name = "Food"),
                Category(id = 2L, name = "Restaurant", parentId = 1L),
                Category(id = 10L, name = "Food > Restaurant"),
            ),
        )
        val repair = CategoryHierarchyRepair(repo, preferences)

        assertTrue(repair.repair(force = true))

        assertEquals(listOf(10L to 2L), repo.reassignments)
        assertNull(repo.categories.firstOrNull { it.id == 10L })
    }

    @Test
    fun `breaks a pre-existing parent cycle`() = runTest {
        val repo = RepairCategoryRepository(
            listOf(
                Category(id = 1L, name = "A", parentId = 2L),
                Category(id = 2L, name = "B", parentId = 1L),
            ),
        )
        val repair = CategoryHierarchyRepair(repo, preferences)

        repair.repairIfNeeded()

        val byId = repo.categories.associateBy { it.id }
        assertTrue(byId.getValue(1L).parentId == null || byId.getValue(2L).parentId == null)
    }

    @Test
    fun `branches hanging off a cycle are not detached`() = runTest {
        val repo = RepairCategoryRepository(
            listOf(
                Category(id = 1L, name = "A", parentId = 2L),
                Category(id = 2L, name = "B", parentId = 1L),
                Category(id = 3L, name = "D", parentId = 1L),
            ),
        )
        val repair = CategoryHierarchyRepair(repo, preferences)

        repair.repairIfNeeded()

        val byId = repo.categories.associateBy { it.id }
        assertEquals(1L, byId.getValue(3L).parentId)
    }

    @Test
    fun `repair is idempotent and records the version`() = runTest {
        val repo = RepairCategoryRepository(
            listOf(
                Category(id = 1L, name = "Food"),
                Category(id = 10L, name = "Food > Restaurant"),
            ),
        )
        val repair = CategoryHierarchyRepair(repo, preferences)

        assertTrue(repair.repairIfNeeded())
        assertEquals(2, preferences.categoryRepairVersion)
        val snapshot = repo.categories.toList()

        assertFalse(repair.repairIfNeeded())
        assertEquals(snapshot, repo.categories)
    }
}
