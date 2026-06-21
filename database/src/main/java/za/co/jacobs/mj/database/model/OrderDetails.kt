package za.co.jacobs.mj.database.model

import androidx.room.*

/**
 * A single line item within an [Order]: which [Product] was sold, how many and at what price.
 *
 * The product name and unit price are snapshotted here so the order remains a faithful historical
 * record even if the product is later renamed, repriced or deleted.
 *
 * @property idOrderDetails Auto-generated surrogate primary key (0 = "let Room assign one").
 * @property idOrder    Foreign key to the owning [Order]; deleting the order removes its lines.
 * @property idProduct  Foreign key to the [Product] that was sold.
 * @property name       Snapshot of the product name at sale time.
 * @property priceSell  Snapshot of the unit selling price at sale time.
 * @property totalPrice Line total (`priceSell * qty`).
 * @property qty        Quantity sold on this line.
 * @property createdAt  Creation timestamp in epoch milliseconds.
 */
@Entity(
    tableName = "order_detail",
    foreignKeys = [
        ForeignKey(
            entity = Order::class,
            parentColumns = ["idOrder"],
            childColumns = ["idOrder"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Product::class,
            parentColumns = ["idProduct"],
            childColumns = ["idProduct"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("idOrder"), Index("idProduct")]
)
data class OrderDetails(
    @PrimaryKey(autoGenerate = true)
    val idOrderDetails: Int = 0,
    val idOrder: String,
    val idProduct: String,
    val name: String,
    val priceSell: Double,
    val totalPrice: Double,
    val qty: Int,
    val createdAt: Long = System.currentTimeMillis()
)
