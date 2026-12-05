package com.myexpenseslite.data.maintenance

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.repository.CategoryRepository
import com.myexpenseslite.ui.components.CategorySymbols
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class SymbolCategoryRepository(initial: List<Category>) : CategoryRepository {
    val categories = initial.toMutableList()
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0L) + 1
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
    override suspend fun delete(category: Category) { categories.removeAll { it.id == category.id } }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CategorySymbolMigrationTest {

    private lateinit var preferences: UserPreferencesRepository

    @Before
    fun setUp() {
        preferences = UserPreferencesRepository(ApplicationProvider.getApplicationContext<Context>())
        preferences.categorySymbolVersion = 0
    }

    @Test
    fun `migrates emoji, keeps known keys, canonicalizes and fills null icons`() = runTest {
        val repo = SymbolCategoryRepository(
            listOf(
                Category(id = 1, name = "Food", icon = "🍔"),
                Category(id = 2, name = "Housing", icon = "Home"),
                Category(id = 3, name = "Pizza", icon = "🍕"),
                Category(id = 4, name = "Transport", icon = null),
                Category(id = 5, name = "Coffee", icon = "localcafe"),
                Category(id = 6, name = "Snacks", icon = "🍿"),
                Category(id = 7, name = "Dining", icon = "🍽️"),
            ),
        )
        val migration = CategorySymbolMigration(repo, preferences)

        migration.migrateIfNeeded()

        val byId = repo.categories.associateBy { it.id }
        assertEquals("Restaurant", byId[1]?.icon)
        assertEquals("Home", byId[2]?.icon)
        assertEquals("LocalPizza", byId[3]?.icon)
        assertEquals("DirectionsCar", byId[4]?.icon)
        assertEquals("LocalCafe", byId[5]?.icon)
        assertEquals("Label", byId[6]?.icon)
        assertEquals("Restaurant", byId[7]?.icon)
        assertEquals(4, preferences.categorySymbolVersion)
    }

    @Test
    fun `migration is idempotent`() = runTest {
        val repo = SymbolCategoryRepository(listOf(Category(id = 1, name = "Food", icon = "🍔")))
        val migration = CategorySymbolMigration(repo, preferences)

        migration.migrateIfNeeded()
        val snapshot = repo.categories.toList()
        migration.migrateIfNeeded()

        assertEquals(snapshot, repo.categories)
        assertTrue(snapshot.single().icon == "Restaurant")
    }

    @Test
    fun `all legacy emoji targets resolve to real symbols`() {
        val unresolved = CategorySymbolMigration.legacyEmoji.filterValues {
            !CategorySymbols.contains(it)
        }
        assertTrue("unresolved legacy targets: $unresolved", unresolved.isEmpty())
    }

    @Test
    fun `every default category icon resolves to a real symbol`() {
        val unresolved = Category.defaultIconsByName.filterValues {
            !CategorySymbols.contains(it)
        }
        assertTrue("unresolved defaults: $unresolved", unresolved.isEmpty())
    }
}
