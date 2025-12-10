package https.com.newsapp.data.api

import https.com.newsapp.data.model.LoginRequest
import https.com.newsapp.data.model.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * API интерфейс для авторизации пользователей.
 * Выполняет POST запрос на DummyJSON API.
 */
interface AuthApi {

    /**
     * Выполняет вход пользователя.
     *
     * POST https://dummyjson.com/auth/login
     */
    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>


    @POST("products/categories")
    suspend fun getAllCategories()
}