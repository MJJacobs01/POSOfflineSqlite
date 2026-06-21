package za.co.jacobs.mj.database.model

import androidx.room.*
import androidx.room.ColumnInfo.Companion.BLOB

/**
 * Extended attributes for a [Product]: its name, buy/sell prices, stock quantity and photo.
 *
 * @property idProductDetail Auto-generated surrogate primary key (0 = "let Room assign one").
 * @property idProduct   Foreign key to the owning [Product]; deleting the product removes its detail.
 * @property name        Display name of the product.
 * @property priceBuy    Cost price (what the owner paid), in the app's currency units.
 * @property priceSell   Selling price shown to buyers, in the app's currency units.
 * @property qty         Stock quantity on hand.
 * @property description Free-text product description.
 * @property image       Product photo as raw bytes (SQLite BLOB).
 */
@Entity(
    tableName = "product_detail",
    foreignKeys = [
        ForeignKey(
            entity = Product::class,
            parentColumns = ["idProduct"],
            childColumns = ["idProduct"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("idProduct")]
)
data class ProductDetail(
    @PrimaryKey(autoGenerate = true)
    val idProductDetail: Long = 0,
    val idProduct: String,
    val name: String,
    val priceBuy: Double,
    val priceSell: Double,
    val qty: Int,
    val description: String,
    @ColumnInfo(typeAffinity = BLOB)
    val image: ByteArray
) {
    //  Compare the image BLOB by content (ByteArray is reference-equal by default).
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as ProductDetail

        if (idProductDetail != other.idProductDetail) return false
        if (idProduct != other.idProduct) return false
        return image.contentEquals(other.image)
    }

    override fun hashCode(): Int {
        var result = idProductDetail.hashCode()
        result = 31 * result + idProduct.hashCode()
        result = 31 * result + image.contentHashCode()
        return result
    }
}
