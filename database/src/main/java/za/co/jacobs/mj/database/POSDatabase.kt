package za.co.jacobs.mj.database

import androidx.room.Database
import androidx.room.RoomDatabase
import za.co.jacobs.mj.database.dao.CategoryDao
import za.co.jacobs.mj.database.dao.OrderDao
import za.co.jacobs.mj.database.dao.ProductDao
import za.co.jacobs.mj.database.dao.StoreDao
import za.co.jacobs.mj.database.dao.UserDao
import za.co.jacobs.mj.database.model.Category
import za.co.jacobs.mj.database.model.Order
import za.co.jacobs.mj.database.model.OrderDetails
import za.co.jacobs.mj.database.model.Product
import za.co.jacobs.mj.database.model.ProductDetail
import za.co.jacobs.mj.database.model.Store
import za.co.jacobs.mj.database.model.StoreDetails
import za.co.jacobs.mj.database.model.User

/**
 * The single Room database for the offline-first POS app. It owns every table and exposes one DAO
 * per aggregate. Built once and provided as a singleton by Hilt (see `di/DatabaseModule`).
 *
 * Schema [version] is 1; the schema is still pre-release, so callers use
 * `fallbackToDestructiveMigration()` instead of writing migrations. Bump the version and add a real
 * migration once the app ships and there is on-device data worth preserving.
 */
@Database(
    entities = [
        User::class,
        Store::class,
        StoreDetails::class,
        Category::class,
        Product::class,
        ProductDetail::class,
        Order::class,
        OrderDetails::class,
    ],
    version = 1,
    exportSchema = false
)
abstract class POSDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun storeDao(): StoreDao
    abstract fun categoryDao(): CategoryDao
    abstract fun productDao(): ProductDao
    abstract fun orderDao(): OrderDao

    companion object {
        /** File name of the on-device SQLite database. */
        const val DATABASE_NAME = "pos.db"
    }
}
