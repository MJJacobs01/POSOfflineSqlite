package za.co.jacobs.mj.database.dao

import androidx.room.*
import kotlinx.coroutines.flow.*
import za.co.jacobs.mj.database.model.Product
import za.co.jacobs.mj.database.model.ProductDetail

/**
 * Room DAO for the `product` and `product_detail` tables.
 *
 * Reads return cold [Flow]s that re-emit on change; writes are `suspend`.
 */
@Dao
interface ProductDao {

    /** Inserts (or replaces) a product header. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product)

    /** Inserts (or replaces) the extended details for a product. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProductDetail(productDetail: ProductDetail)

    /** Observes every product in [idCategory], newest first. */
    @Query("select * from product where idCategory = :idCategory order by createdAt desc")
    fun getProductsForCategory(idCategory: String): Flow<List<Product>>

    /** Observes every product belonging to [idStore], newest first. */
    @Query("select * from product where idStore = :idStore order by createdAt desc")
    fun getProductsForStore(idStore: String): Flow<List<Product>>

    /** Observes the extended details for [idProduct] (`null` until details are saved). */
    @Query("select * from product_detail where idProduct = :idProduct limit 1")
    fun getProductDetail(idProduct: String): Flow<ProductDetail?>

    /**
     * Observes the displayable details (name, prices, qty, image) of every product in [idCategory],
     * by joining `product_detail` to `product`. Used by the catalogue list.
     */
    @Query(
        """
        select pd.* from product_detail pd
        inner join product p on pd.idProduct = p.idProduct
        where p.idCategory = :idCategory
        order by pd.name asc
        """
    )
    fun getProductDetailsForCategory(idCategory: String): Flow<List<ProductDetail>>

    /**
     * Observes the displayable details of every product in [idStore]. Used by the checkout screen
     * to populate the list of sellable items.
     */
    @Query(
        """
        select pd.* from product_detail pd
        inner join product p on pd.idProduct = p.idProduct
        where p.idStore = :idStore
        order by pd.name asc
        """
    )
    fun getProductDetailsForStore(idStore: String): Flow<List<ProductDetail>>

    /** Deletes a product (its detail and any order lines cascade away via foreign keys). */
    @Query("delete from product where idProduct = :idProduct")
    suspend fun deleteProduct(idProduct: String)
}
