package za.co.jacobs.mj.database.dao

import androidx.room.*
import kotlinx.coroutines.flow.*
import za.co.jacobs.mj.database.model.Order
import za.co.jacobs.mj.database.model.OrderDetails

/**
 * Room DAO for the `pos_order` and `order_detail` tables.
 *
 * Reads return cold [Flow]s that re-emit on change; writes are `suspend`.
 */
@Dao
interface OrderDao {

    /**
     * Persists an order header together with all of its line items in a single transaction, so a
     * partially-written order can never be observed.
     */
    @Transaction
    suspend fun placeOrder(order: Order, lines: List<OrderDetails>) {
        insertOrder(order)
        insertOrderDetails(lines)
    }

    /** Inserts (or replaces) an order header. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: Order)

    /** Inserts (or replaces) a batch of order line items. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderDetails(lines: List<OrderDetails>)

    /** Observes all orders, newest first. */
    @Query("select * from pos_order order by createdAt desc")
    fun getAllOrders(): Flow<List<Order>>

    /** Observes the line items belonging to [idOrder]. */
    @Query("select * from order_detail where idOrder = :idOrder order by idOrderDetails asc")
    fun getOrderDetails(idOrder: String): Flow<List<OrderDetails>>
}
