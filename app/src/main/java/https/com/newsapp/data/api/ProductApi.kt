package https.com.newsapp.data.api

import https.com.newsapp.data.model.Product
import https.com.newsapp.data.model.ProductResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * API интерфейс для работы с продуктами.
 */
interface ProductApi {

    /**
     * Получает список продуктов с пагинацией.
     */
    @GET("products")
    suspend fun getProducts(
        @Query("limit") limit: Int = 10,
        @Query("skip") skip: Int = 0,
        @Query("select") select: String = "title,price,thumbnail,rating,stock,brand,category"
    ): Response<ProductResponse>

    /**
     * Получает полную информацию о конкретном продукте по ID.
     */
    @GET("products/{id}")
    suspend fun getProductById(
        @Path("id") productId: Int
    ): Response<Product>

    /**
     * Поиск продуктов по запросу.
     *
     * @param query поисковый запрос
     * @param limit количество результатов
     * @param skip смещение для пагинации
     * @return Response со списком найденных продуктов
     */
    @GET("products/search")
    suspend fun searchProducts(
        @Query("q") query: String,
        @Query("limit") limit: Int = 10,
        @Query("skip") skip: Int = 0
    ): Response<ProductResponse>
}