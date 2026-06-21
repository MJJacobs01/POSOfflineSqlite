package za.co.jacobs.mj.database.model

import androidx.room.*

/**
 * The header of a customer order (a single checkout). Its line items live in [OrderDetails].
 *
 * Mapped to the table `pos_order` because `order` is a reserved SQL keyword.
 *
 * @property idOrder   Natural primary key, generated from `user + timestamp`.
 * @property buyerName Name of the buyer for this order.
 * @property status    Fulfilment status, e.g. `"done"` or `"not done"`.
 * @property createdAt Creation timestamp in epoch milliseconds.
 */
@Entity(tableName = "pos_order")
data class Order(
    @PrimaryKey(autoGenerate = false)
    val idOrder: String,     //  generate from user+timestamp
    val buyerName: String,
    val status: String,      //  done, not done
    val createdAt: Long = System.currentTimeMillis()
)
