package za.co.jacobs.mj.database.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import za.co.jacobs.mj.database.POSDatabase
import za.co.jacobs.mj.database.dao.CategoryDao
import za.co.jacobs.mj.database.dao.OrderDao
import za.co.jacobs.mj.database.dao.ProductDao
import za.co.jacobs.mj.database.dao.StoreDao
import za.co.jacobs.mj.database.dao.UserDao
import javax.inject.Singleton

/**
 * Hilt module providing the constructed infrastructure of the data layer: the Room database, each
 * DAO, and the Preferences DataStore. All bindings are application-scoped singletons.
 *
 * Uses `@Provides` (not `@Binds`) because these objects are assembled (Room builder / DataStore
 * factory) rather than simple interface→implementation bindings.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /** The single Room database instance. Destructive migration is fine while pre-release. */
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): POSDatabase =
        Room.databaseBuilder(context, POSDatabase::class.java, POSDatabase.DATABASE_NAME)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun provideUserDao(db: POSDatabase): UserDao = db.userDao()

    @Provides
    fun provideStoreDao(db: POSDatabase): StoreDao = db.storeDao()

    @Provides
    fun provideCategoryDao(db: POSDatabase): CategoryDao = db.categoryDao()

    @Provides
    fun provideProductDao(db: POSDatabase): ProductDao = db.productDao()

    @Provides
    fun provideOrderDao(db: POSDatabase): OrderDao = db.orderDao()

    /** Preferences DataStore backing the session/selected-store storage. */
    @Provides
    @Singleton
    fun providePreferencesDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create {
            context.preferencesDataStoreFile("pos_user_prefs")
        }
}
