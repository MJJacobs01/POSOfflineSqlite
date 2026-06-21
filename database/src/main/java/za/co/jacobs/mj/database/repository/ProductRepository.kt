package za.co.jacobs.mj.database.repository

import kotlinx.coroutines.flow.Flow
import za.co.jacobs.mj.database.dao.ProductDao
import za.co.jacobs.mj.database.model.Product
import za.co.jacobs.mj.database.model.ProductDetail
import javax.inject.Inject

/**
 * Read/write access to [Product]s and their [ProductDetail]s.
 *
 * Reads return [Flow]s that re-emit on change; writes are `suspend`.
 */
interface ProductRepository {

    /** Observes the products in [idCategory], newest first. */
    fun getProductsForCategory(idCategory: String): Flow<List<Product>>

    /** Observes the extended details for [idProduct] (emits `null` until details exist). */
    fun getProductDetail(idProduct: String): Flow<ProductDetail?>

    /** Observes the displayable details of every product in [idCategory]. */
    fun getProductDetailsForCategory(idCategory: String): Flow<List<ProductDetail>>

    /** Observes the displayable details of every product in [idStore]. */
    fun getProductDetailsForStore(idStore: String): Flow<List<ProductDetail>>

    /**
     * Creates a product (header + detail) in [idCategory] of [idStore].
     *
     * @return the id of the newly created product.
     */
    suspend fun addProduct(
        idStore: String,
        idCategory: String,
        name: String,
        priceBuy: Double,
        priceSell: Double,
        qty: Int,
        description: String,
        image: ByteArray,
    ): String

    /** Deletes the product with [idProduct] (its detail and order lines cascade away). */
    suspend fun deleteProduct(idProduct: String)
}

/** Offline-first [ProductRepository] backed by Room's [ProductDao]. */
class OfflineFirstProductRepository @Inject constructor(
    private val productDao: ProductDao,
) : ProductRepository {

    override fun getProductsForCategory(idCategory: String): Flow<List<Product>> =
        productDao.getProductsForCategory(idCategory)

    override fun getProductDetail(idProduct: String): Flow<ProductDetail?> =
        productDao.getProductDetail(idProduct)

    override fun getProductDetailsForCategory(idCategory: String): Flow<List<ProductDetail>> =
        productDao.getProductDetailsForCategory(idCategory)

    override fun getProductDetailsForStore(idStore: String): Flow<List<ProductDetail>> =
        productDao.getProductDetailsForStore(idStore)

    override suspend fun addProduct(
        idStore: String,
        idCategory: String,
        name: String,
        priceBuy: Double,
        priceSell: Double,
        qty: Int,
        description: String,
        image: ByteArray,
    ): String {
        val idProduct = "${idStore}_prod_${System.currentTimeMillis()}"
        productDao.insertProduct(
            Product(idProduct = idProduct, idCategory = idCategory, idStore = idStore)
        )
        productDao.insertProductDetail(
            ProductDetail(
                idProduct = idProduct,
                name = name,
                priceBuy = priceBuy,
                priceSell = priceSell,
                qty = qty,
                description = description,
                image = image,
            )
        )
        return idProduct
    }

    override suspend fun deleteProduct(idProduct: String) = productDao.deleteProduct(idProduct)
}
