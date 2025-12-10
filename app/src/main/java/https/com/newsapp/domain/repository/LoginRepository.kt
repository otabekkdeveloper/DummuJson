package https.com.newsapp.domain.repository

import https.com.newsapp.data.model.LoginResponse

/**
 * Интерфейс репозитория для авторизации.
 * Определяет контракт для работы с данными авторизации.
 * Domain layer не зависит от деталей реализации (API, БД и т.д.)
 */
interface LoginRepository {

    /**
     * Выполняет авторизацию пользователя.
     *
     * @param username имя пользователя
     * @param password пароль
     * @return Result с данными пользователя или ошибкой
     */
    suspend fun login(username: String, password: String): Result<LoginResponse>
}