package https.com.newsapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * Модель данных продукта.
 * Представляет товар из API.
 */
data class Product(
    @SerializedName("id")
    val id: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("description")
    val description: String? = null,

    @SerializedName("category")
    val category: String? = null,

    @SerializedName("price")
    val price: Double,

    @SerializedName("discountPercentage")
    val discountPercentage: Double? = null,

    @SerializedName("rating")
    val rating: Double? = null,

    @SerializedName("stock")
    val stock: Int? = null,

    @SerializedName("brand")
    val brand: String? = null,

    @SerializedName("thumbnail")
    val thumbnail: String? = null,

    @SerializedName("images")
    val images: List<String>? = null
)