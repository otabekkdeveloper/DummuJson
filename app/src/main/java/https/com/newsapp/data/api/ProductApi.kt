package https.com.newsapp.data.api

import https.com.newsapp.data.model.Product
import https.com.newsapp.data.model.ProductResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * API интерфейс для работы с продуктами.
 * Определяет endpoints для получения списка товаров.
 */
interface ProductApi {

    /**
     * Получает список продуктов с пагинацией.
     *
     * @param limit количество продуктов на странице
     * @param skip количество пропускаемых продуктов (для пагинации)
     * @param select поля для выборки (через запятую)
     * @return Response со списком продуктов и метаданными пагинации
     */
    @GET("products")
    suspend fun getProducts(
        @Query("limit") limit: Int = 10,
        @Query("skip") skip: Int = 0,
        @Query("select") select: String = "title,price,thumbnail,rating,stock,brand,category"
    ): Response<ProductResponse>

    /**
     * Получает полную информацию о конкретном продукте по ID.
     *
     * @param productId ID продукта
     * @return Response с полными данными продукта
     */
    @GET("products/{id}")
    suspend fun getProductById(
        @Path("id") productId: Int
    ): Response<Product>


}