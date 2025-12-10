package https.com.newsapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * Полная модель данных продукта.
 * Содержит всю информацию о товаре включая отзывы, размеры и метаданные.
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

    @SerializedName("tags")
    val tags: List<String>? = null,

    @SerializedName("brand")
    val brand: String? = null,

    @SerializedName("sku")
    val sku: String? = null,

    @SerializedName("weight")
    val weight: Int? = null,

    @SerializedName("dimensions")
    val dimensions: Dimensions? = null,

    @SerializedName("warrantyInformation")
    val warrantyInformation: String? = null,

    @SerializedName("shippingInformation")
    val shippingInformation: String? = null,

    @SerializedName("availabilityStatus")
    val availabilityStatus: String? = null,

    @SerializedName("reviews")
    val reviews: List<Review>? = null,

    @SerializedName("returnPolicy")
    val returnPolicy: String? = null,

    @SerializedName("minimumOrderQuantity")
    val minimumOrderQuantity: Int? = null,

    @SerializedName("meta")
    val meta: Meta? = null,

    @SerializedName("thumbnail")
    val thumbnail: String? = null,

    @SerializedName("images")
    val images: List<String>? = null
)

/**
 * Размеры продукта
 */
data class Dimensions(
    @SerializedName("width")
    val width: Double,

    @SerializedName("height")
    val height: Double,

    @SerializedName("depth")
    val depth: Double
)

/**
 * Отзыв о продукте
 */
data class Review(
    @SerializedName("rating")
    val rating: Int,

    @SerializedName("comment")
    val comment: String,

    @SerializedName("date")
    val date: String,

    @SerializedName("reviewerName")
    val reviewerName: String,

    @SerializedName("reviewerEmail")
    val reviewerEmail: String
)

/**
 * Метаданные продукта
 */
data class Meta(
    @SerializedName("createdAt")
    val createdAt: String,

    @SerializedName("updatedAt")
    val updatedAt: String,

    @SerializedName("barcode")
    val barcode: String,

    @SerializedName("qrCode")
    val qrCode: String
)