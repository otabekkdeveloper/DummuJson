package https.com.newsapp.data.repository

import https.com.newsapp.data.api.ProductApi
import https.com.newsapp.data.model.Product
import https.com.newsapp.data.model.ProductResponse
import https.com.newsapp.domain.repository.ProductRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Реализация репозитория для работы с продуктами.
 * Инкапсулирует логику взаимодействия с Product API.
 *
 * @property productApi API интерфейс для выполнения запросов
 */
class ProductRepositoryImpl(
    private val productApi: ProductApi
) : ProductRepository {

    /**
     * Получает список продуктов с сервера.
     *
     * @param limit количество продуктов для загрузки
     * @param skip количество продуктов для пропуска (offset для пагинации)
     * @return Result с ProductResponse или Exception при ошибке
     */
    override suspend fun getProducts(
        limit: Int,
        skip: Int
    ): Result<ProductResponse> = withContext(Dispatchers.IO) {
        try {
            val response = productApi.getProducts(limit = limit, skip = skip)

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorMessage = when (response.code()) {
                    404 -> "Products not found"
                    500 -> "Server error"
                    else -> "Failed to load products: ${response.message()}"
                }
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Получает детальную информацию о продукте по ID.
     *
     * @param productId ID продукта
     * @return Result с полными данными Product или Exception
     */
    override suspend fun getProductById(
        productId: Int
    ): Result<Product> = withContext(Dispatchers.IO) {
        try {
            val response = productApi.getProductById(productId)

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorMessage = when (response.code()) {
                    404 -> "Product not found"
                    500 -> "Server error"
                    else -> "Failed to load product: ${response.message()}"
                }
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun searchProducts(
        query: String,
        limit: Int,
        skip: Int
    ): Result<ProductResponse> = withContext(Dispatchers.IO) {
        try {
            val response = productApi.searchProducts(query = query, limit = limit, skip = skip)

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorMessage = when (response.code()) {
                    404 -> "No products found"
                    500 -> "Server error"
                    else -> "Failed to search products: ${response.message()}"
                }
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

}