package za.co.jacobs.mj.database.repository

import kotlinx.coroutines.flow.Flow
import za.co.jacobs.mj.database.dao.OrderDao
import za.co.jacobs.mj.database.model.Order
import za.co.jacobs.mj.database.model.OrderDetails
import javax.inject.Inject

/**
 * One line of a checkout before it is persisted – the user's current cart entry.
 *
 * @property idProduct the product being sold.
 * @property name      product name snapshot.
 * @property priceSell unit selling price.
 * @property qty       quantity of this product in the cart.
 */
data class CartItem(
    val idProduct: String,
    val name: String,
    val priceSell: Double,
    val qty: Int,
)

/**
 * Read/write access to customer [Order]s and their line items.
 *
 * Reads return [Flow]s that re-emit on change; writes are `suspend`.
 */
interface OrderRepository {

    /** Observes all orders, newest first. */
    fun getAllOrders(): Flow<List<Order>>

    /** Observes the line items belonging to [idOrder]. */
    fun getOrderDetails(idOrder: String): Flow<List<OrderDetails>>

    /**
     * Persists a completed checkout (header + lines) atomically.
     *
     * @param username  the owner placing the order, used to mint the order id.
     * @param buyerName the customer's name.
     * @param items     the cart contents; must not be empty.
     * @return the id of the created order.
     */
    suspend fun placeOrder(username: String, buyerName: String, items: List<CartItem>): String
}

/** Offline-first [OrderRepository] backed by Room's [OrderDao]. */
class OfflineFirstOrderRepository @Inject constructor(
    private val orderDao: OrderDao,
) : OrderRepository {

    override fun getAllOrders(): Flow<List<Order>> = orderDao.getAllOrders()

    override fun getOrderDetails(idOrder: String): Flow<List<OrderDetails>> =
        orderDao.getOrderDetails(idOrder)

    override suspend fun placeOrder(
        username: String,
        buyerName: String,
        items: List<CartItem>,
    ): String {
        val idOrder = "${username}_${System.currentTimeMillis()}"
        val order = Order(idOrder = idOrder, buyerName = buyerName, status = "done")
        val lines = items.map { item ->
            OrderDetails(
                idOrder = idOrder,
                idProduct = item.idProduct,
                name = item.name,
                priceSell = item.priceSell,
                totalPrice = item.priceSell * item.qty,
                qty = item.qty,
            )
        }
        orderDao.placeOrder(order, lines)
        return idOrder
    }
}
