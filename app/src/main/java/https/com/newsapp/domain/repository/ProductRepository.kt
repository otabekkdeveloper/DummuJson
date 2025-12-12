package https.com.newsapp.domain.repository

import https.com.newsapp.data.model.Product
import https.com.newsapp.data.model.ProductResponse


/**
 * Интерфейс репозитория для работы с продуктами.
 */
interface ProductRepository {

    /**
     * Получает список продуктов с пагинацией.
     */
    suspend fun getProducts(limit: Int, skip: Int): Result<ProductResponse>

    /**
     * Получает детальную информацию о продукте.
     */
    suspend fun getProductById(productId: Int): Result<Product>

    /**
     * Поиск продуктов по запросу.
     */
    suspend fun searchProducts(query: String, limit: Int, skip: Int): Result<ProductResponse>

}