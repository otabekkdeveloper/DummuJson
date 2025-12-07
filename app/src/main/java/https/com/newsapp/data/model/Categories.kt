package https.com.newsapp.data.model

import com.google.gson.annotations.SerializedName

data class Categories(

    @SerializedName("slug")
    val slug : String,

    @SerializedName("name")
    val name: String,

    @SerializedName("url")
    val url: String

)