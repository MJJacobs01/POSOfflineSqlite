package za.co.jacobs.mj.database.model

import androidx.room.*

/**
 * A product header belonging to a [Category] within a [Store].
 *
 * The pricing, quantity and photo live in the companion [ProductDetail] row. [idCategory] is a
 * [String] so it matches [Category.idCategory] (the original schema had a type mismatch here).
 *
 * @property idProduct  Natural primary key, typically generated from `store + timestamp`.
 * @property idCategory Foreign key to the owning [Category].
 * @property idStore    Foreign key to the owning [Store] (denormalised for store-wide queries).
 * @property createdAt  Creation timestamp in epoch milliseconds.
 */
@Entity(
    tableName = "product",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = ["idCategory"],
            childColumns = ["idCategory"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Store::class,
            parentColumns = ["idStore"],
            childColumns = ["idStore"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("idCategory"), Index("idStore")]
)
data class Product(
    @PrimaryKey(autoGenerate = false)
    val idProduct: String,
    val idCategory: String,
    val idStore: String,
    val createdAt: Long = System.currentTimeMillis()
)
