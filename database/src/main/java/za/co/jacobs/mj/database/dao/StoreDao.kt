package za.co.jacobs.mj.database.dao

import androidx.room.*
import kotlinx.coroutines.flow.*
import za.co.jacobs.mj.database.model.Store
import za.co.jacobs.mj.database.model.StoreDetails

/**
 * Room DAO for the `store` and `store_detail` tables.
 *
 * Reads return cold [Flow]s that re-emit on change; writes are `suspend`.
 */
@Dao
interface StoreDao {

    /** Inserts (or replaces) a store header. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStore(store: Store)

    /** Inserts (or replaces) the extended details for a store. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStoreDetails(storeDetails: StoreDetails)

    /** Observes every store owned by [username], newest first. */
    @Query("select * from store where username = :username order by createdAt desc")
    fun getStoresForUser(username: String): Flow<List<Store>>

    /** Returns the store with [idStore], or `null` if it does not exist. */
    @Query("select * from store where idStore = :idStore limit 1")
    suspend fun getStoreById(idStore: String): Store?

    /** Observes the extended details for [idStore] (`null` until details are saved). */
    @Query("select * from store_detail where idStore = :idStore limit 1")
    fun getStoreDetails(idStore: String): Flow<StoreDetails?>

    /** Deletes a store (its details, categories and products cascade away via foreign keys). */
    @Query("delete from store where idStore = :idStore")
    suspend fun deleteStore(idStore: String)
}
