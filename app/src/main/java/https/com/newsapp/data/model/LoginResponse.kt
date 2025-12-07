package https.com.newsapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * Модель ответа после успешной авторизации.
 * Содержит данные авторизованного пользователя и токен доступа.
 *
 * @property id ID пользователя
 * @property username имя пользователя
 * @property email email пользователя
 * @property firstName имя
 * @property lastName фамилия
 * @property gender пол
 * @property image ссылка на изображение профиля
 * @property accessToken JWT токен для доступа к защищенным ресурсам
 * @property refreshToken токен для обновления accessToken
 */
data class LoginResponse(
    @SerializedName("id")
    val id: Int,

    @SerializedName("username")
    val username: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("firstName")
    val firstName: String,

    @SerializedName("lastName")
    val lastName: String,

    @SerializedName("gender")
    val gender: String,

    @SerializedName("image")
    val image: String,

    @SerializedName("accessToken")
    val accessToken: String,

    @SerializedName("refreshToken")
    val refreshToken: String
)