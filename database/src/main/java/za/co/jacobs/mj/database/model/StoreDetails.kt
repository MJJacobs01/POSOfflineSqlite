package za.co.jacobs.mj.database.model

import androidx.room.*
import androidx.room.ColumnInfo.Companion.BLOB

/**
 * Extended, optional attributes for a [Store] (its address, map location, blurb and photo).
 *
 * Kept separate from [Store] so the frequently-listed store header stays small while the heavy
 * [image] BLOB is loaded only when a store's detail page is opened.
 *
 * @property idStoreDetail Auto-generated surrogate primary key (0 = "let Room assign one").
 * @property idStore   Foreign key to the owning [Store]; deleting the store removes its details.
 * @property name      Display name of the store on its detail page.
 * @property address   Free-text postal address.
 * @property latitude  Map latitude, stored as text to preserve the original schema.
 * @property longitude Map longitude, stored as text to preserve the original schema.
 * @property description Marketing / notes blurb.
 * @property image     Store photo as raw bytes (SQLite BLOB).
 */
@Entity(
    tableName = "store_detail",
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
data class StoreDetails(
    @PrimaryKey(autoGenerate = true)
    val idStoreDetail: Int = 0,
    val idStore: String,
    val name: String,
    val address: String,
    val latitude: String,
    val longitude: String,
    val description: String,
    @ColumnInfo(typeAffinity = BLOB)
    val image: ByteArray
) {
    //  ByteArray uses reference equality by default; compare by content so two details with the
    //  same image (and identity) are treated as equal.
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as StoreDetails

        if (idStoreDetail != other.idStoreDetail) return false
        if (idStore != other.idStore) return false
        return image.contentEquals(other.image)
    }

    override fun hashCode(): Int {
        var result = idStoreDetail
        result = 31 * result + idStore.hashCode()
        result = 31 * result + image.contentHashCode()
        return result
    }
}
