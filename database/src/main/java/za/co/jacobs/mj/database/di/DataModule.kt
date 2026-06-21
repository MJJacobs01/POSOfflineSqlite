package za.co.jacobs.mj.database.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import za.co.jacobs.mj.database.repository.AuthRepository
import za.co.jacobs.mj.database.repository.CategoryRepository
import za.co.jacobs.mj.database.repository.OfflineFirstAuthRepository
import za.co.jacobs.mj.database.repository.OfflineFirstCategoryRepository
import za.co.jacobs.mj.database.repository.OfflineFirstOrderRepository
import za.co.jacobs.mj.database.repository.OfflineFirstProductRepository
import za.co.jacobs.mj.database.repository.OfflineFirstStoreRepository
import za.co.jacobs.mj.database.repository.OrderRepository
import za.co.jacobs.mj.database.repository.ProductRepository
import za.co.jacobs.mj.database.repository.StoreRepository
import javax.inject.Singleton

/**
 * Hilt module binding each repository interface to its offline-first implementation.
 *
 * Uses `@Binds` (zero-overhead) since these are plain interface→implementation links; the
 * implementations are `@Inject`-constructed from DAOs provided by [DatabaseModule].
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: OfflineFirstAuthRepository): AuthRepository

    @Binds
    @Singleton
    abstract fun bindStoreRepository(impl: OfflineFirstStoreRepository): StoreRepository

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(impl: OfflineFirstCategoryRepository): CategoryRepository

    @Binds
    @Singleton
    abstract fun bindProductRepository(impl: OfflineFirstProductRepository): ProductRepository

    @Binds
    @Singleton
    abstract fun bindOrderRepository(impl: OfflineFirstOrderRepository): OrderRepository
}
