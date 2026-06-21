package za.co.jacobs.mj.database.model

import androidx.room.*

/**
 * A product category scoped to a single [Store] (e.g. "Drinks", "Snacks").
 *
 * @property idCategory Natural primary key for the category.
 * @property idStore    Foreign key to the owning [Store]; deleting the store removes its categories.
 * @property name       Display name of the category.
 * @property createdAt  Creation timestamp in epoch milliseconds.
 */
@Entity(
    tableName = "category",
    foreignKeys = [
        ForeignKey(
            entity = Store::class,
            parentColumns = ["idStore"],
            childColumns = ["idStore"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("idStore")]
)
data class Category(
    @PrimaryKey(autoGenerate = false)
    val idCategory: String,
    val idStore: String,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)
