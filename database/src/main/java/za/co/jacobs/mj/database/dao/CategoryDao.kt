package za.co.jacobs.mj.database.dao

import androidx.room.*
import kotlinx.coroutines.flow.*
import za.co.jacobs.mj.database.model.Category

/**
 * Created by MJ Jacobs on 2024/02/11 at 12:09
 *
 * Room DAO for the `category` table. Reads return cold [Flow]s that re-emit on every change to the
 * underlying table; writes are `suspend` and must be called from a coroutine.
 */
@Dao
interface CategoryDao {

    /** Inserts a category, replacing any existing row with the same primary key. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: Category)

    /**
     * Deletes the category with the given id.
     *
     * Uses an explicit `@Query` rather than `@Delete` so it can take the id directly (the previous
     * `@Delete fun(String)` was invalid – `@Delete` requires an entity instance).
     */
    @Query("delete from category where idCategory = :idCategory")
    suspend fun deleteCategory(idCategory: String)

    /** Observes every category for [idStore], alphabetically by name. */
    @Query("select * from category where idStore = :idStore order by name asc")
    fun getCategoriesForStore(idStore: String): Flow<List<Category>>

    /** Observes all categories across every store, alphabetically by name. */
    @Query("select * from category order by name asc")
    fun getAllCategories(): Flow<List<Category>>
}
