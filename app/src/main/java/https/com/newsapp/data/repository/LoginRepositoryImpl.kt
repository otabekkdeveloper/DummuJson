package https.com.newsapp.data.repository

import https.com.newsapp.data.api.AuthApi
import https.com.newsapp.data.model.LoginRequest
import https.com.newsapp.domain.repository.LoginRepository
import https.com.newsapp.data.model.LoginResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Реализация репозитория для работы с авторизацией.
 * Инкапсулирует логику взаимодействия с API.
 *
 * @property authApi API интерфейс для выполнения запросов
 */
class LoginRepositoryImpl(
    private val authApi: AuthApi
) : LoginRepository {

    /**
     * Выполняет вход пользователя в систему.
     * Отправляет POST запрос на сервер с учетными данными.
     *
     * @param username имя пользователя
     * @param password пароль
     * @return Result с LoginResponse в случае успеха или Exception при ошибке
     */
    override suspend fun login(
        username: String,
        password: String
    ): Result<LoginResponse> = withContext(Dispatchers.IO) {
        try {
            // Создаем объект запроса
            val loginRequest = LoginRequest(
                username = username,
                password = password,
            )

            // Выполняем запрос к API
            val response = authApi.login(loginRequest)

            // Проверяем успешность ответа
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                // Обрабатываем ошибку от сервера
                val errorMessage = when (response.code()) {
                    400 -> "Invalid credentials"
                    401 -> "Unauthorized access"
                    404 -> "User not found"
                    500 -> "Server error"
                    else -> "Login failed: ${response.message()}"
                }
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            // Обрабатываем сетевые и другие ошибки
            Result.failure(e)
        }
    }
}