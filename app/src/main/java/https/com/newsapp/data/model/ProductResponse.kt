package https.com.newsapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * Модель ответа API со списком продуктов.
 * Содержит список товаров и метаданные пагинации.
 */
data class ProductResponse(
    @SerializedName("products")
    val products: List<Product>,

    @SerializedName("total")
    val total: Int,

    @SerializedName("skip")
    val skip: Int,

    @SerializedName("limit")
    val limit: Int
)