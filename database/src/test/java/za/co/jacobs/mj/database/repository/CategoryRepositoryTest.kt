package za.co.jacobs.mj.database.repository

import app.cash.turbine.test
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import za.co.jacobs.mj.database.dao.CategoryDao
import za.co.jacobs.mj.database.model.Category

/**
 * In-memory fake [CategoryDao] backed by a [MutableStateFlow] so reads re-emit on every write,
 * mirroring Room's `Flow` semantics.
 */
private class FakeCategoryDao : CategoryDao {
    private val backing = MutableStateFlow<List<Category>>(emptyList())

    override suspend fun insertCategory(category: Category) =
        backing.update { list -> list.filterNot { it.idCategory == category.idCategory } + category }

    override suspend fun deleteCategory(idCategory: String) =
        backing.update { list -> list.filterNot { it.idCategory == idCategory } }

    override fun getCategoriesForStore(idStore: String): Flow<List<Category>> =
        backing.map { list -> list.filter { it.idStore == idStore }.sortedBy { it.name } }

    override fun getAllCategories(): Flow<List<Category>> = backing
}

/** Unit tests for [OfflineFirstCategoryRepository] using a fake DAO and Turbine. */
class CategoryRepositoryTest {

    private val repository = OfflineFirstCategoryRepository(FakeCategoryDao())

    @Test
    fun `added category is observed for its store only`() = runTest {
        repository.getCategoriesForStore("store-1").test {
            assertEquals(emptyList<Category>(), awaitItem()) // initial empty state

            repository.addCategory("store-1", "Drinks")
            val afterAdd = awaitItem()
            assertEquals(1, afterAdd.size)
            assertEquals("Drinks", afterAdd.first().name)

            //  A category in a different store must not leak into this store's stream. (The query
            //  re-emits on any table write, so we assert the re-emitted value is still store-1 only.)
            repository.addCategory("store-2", "Snacks")
            val afterOtherStore = awaitItem()
            assertEquals(1, afterOtherStore.size)
            assertEquals("Drinks", afterOtherStore.first().name)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `deleted category disappears from the stream`() = runTest {
        val id = repository.addCategory("store-1", "Drinks")
        repository.getCategoriesForStore("store-1").test {
            assertTrue(awaitItem().isNotEmpty())
            repository.deleteCategory(id)
            assertEquals(emptyList<Category>(), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
