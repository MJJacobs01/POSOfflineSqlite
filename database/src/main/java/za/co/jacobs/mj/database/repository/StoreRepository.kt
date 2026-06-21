package za.co.jacobs.mj.database.repository

import kotlinx.coroutines.flow.Flow
import za.co.jacobs.mj.database.dao.StoreDao
import za.co.jacobs.mj.database.model.Store
import za.co.jacobs.mj.database.model.StoreDetails
import javax.inject.Inject

/**
 * Read/write access to a user's [Store]s and their [StoreDetails].
 *
 * Reads return [Flow]s that re-emit whenever the underlying tables change; writes are `suspend`.
 */
interface StoreRepository {

    /** Observes every store owned by [username], newest first. */
    fun getStoresForUser(username: String): Flow<List<Store>>

    /** Observes the extended details for [idStore] (emits `null` until details exist). */
    fun getStoreDetails(idStore: String): Flow<StoreDetails?>

    /**
     * Creates a store header plus its details for [username].
     *
     * @return the id of the newly created store.
     */
    suspend fun createStore(
        username: String,
        storeName: String,
        address: String,
        latitude: String,
        longitude: String,
        description: String,
        image: ByteArray,
    ): String

    /** Deletes a store and (via foreign keys) everything that belongs to it. */
    suspend fun deleteStore(idStore: String)
}

/** Offline-first [StoreRepository] backed by Room's [StoreDao]. */
class OfflineFirstStoreRepository @Inject constructor(
    private val storeDao: StoreDao,
) : StoreRepository {

    override fun getStoresForUser(username: String): Flow<List<Store>> =
        storeDao.getStoresForUser(username)

    override fun getStoreDetails(idStore: String): Flow<StoreDetails?> =
        storeDao.getStoreDetails(idStore)

    override suspend fun createStore(
        username: String,
        storeName: String,
        address: String,
        latitude: String,
        longitude: String,
        description: String,
        image: ByteArray,
    ): String {
        //  Deterministic, collision-resistant natural key: owner + creation time.
        val idStore = "${username}_${System.currentTimeMillis()}"
        storeDao.insertStore(Store(idStore = idStore, username = username, storeName = storeName))
        storeDao.insertStoreDetails(
            StoreDetails(
                idStore = idStore,
                name = storeName,
                address = address,
                latitude = latitude,
                longitude = longitude,
                description = description,
                image = image,
            )
        )
        return idStore
    }

    override suspend fun deleteStore(idStore: String) = storeDao.deleteStore(idStore)
}
