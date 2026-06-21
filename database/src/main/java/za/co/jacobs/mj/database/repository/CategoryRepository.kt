package za.co.jacobs.mj.database.repository

import kotlinx.coroutines.flow.Flow
import za.co.jacobs.mj.database.dao.CategoryDao
import za.co.jacobs.mj.database.model.Category
import javax.inject.Inject

/**
 * Read/write access to the [Category]s within a store.
 *
 * Reads return [Flow]s that re-emit on change; writes are `suspend`.
 */
interface CategoryRepository {

    /** Observes the categories of [idStore], alphabetically by name. */
    fun getCategoriesForStore(idStore: String): Flow<List<Category>>

    /**
     * Creates a category named [name] in [idStore].
     *
     * @return the id of the newly created category.
     */
    suspend fun addCategory(idStore: String, name: String): String

    /** Deletes the category with [idCategory] (its products cascade away via foreign keys). */
    suspend fun deleteCategory(idCategory: String)
}

/** Offline-first [CategoryRepository] backed by Room's [CategoryDao]. */
class OfflineFirstCategoryRepository @Inject constructor(
    private val categoryDao: CategoryDao,
) : CategoryRepository {

    override fun getCategoriesForStore(idStore: String): Flow<List<Category>> =
        categoryDao.getCategoriesForStore(idStore)

    override suspend fun addCategory(idStore: String, name: String): String {
        val idCategory = "${idStore}_cat_${System.currentTimeMillis()}"
        categoryDao.insertCategory(Category(idCategory = idCategory, idStore = idStore, name = name))
        return idCategory
    }

    override suspend fun deleteCategory(idCategory: String) =
        categoryDao.deleteCategory(idCategory)
}
