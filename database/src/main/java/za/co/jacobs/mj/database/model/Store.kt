package za.co.jacobs.mj.database.model

import androidx.room.*

/**
 * A point-of-sale store owned by a [User]. One owner may have many stores.
 *
 * Restores the original schema's owner link via [username] (a foreign key to [User]); deleting the
 * owner cascades to their stores. Richer attributes (address, geo-location, photo) live in the
 * companion [StoreDetails] row so the lightweight [Store] header can be listed cheaply.
 *
 * @property idStore   Natural primary key, typically generated from `username + timestamp`.
 * @property username  Foreign key to the owning [User].
 * @property storeName Human-readable store name shown in lists.
 * @property createdAt Creation timestamp in epoch milliseconds.
 */
@Entity(
    tableName = "store",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["username"],
            childColumns = ["username"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("username")]
)
data class Store(
    @PrimaryKey(autoGenerate = false)
    val idStore: String,
    val username: String,
    val storeName: String,
    val createdAt: Long = System.currentTimeMillis()
)
