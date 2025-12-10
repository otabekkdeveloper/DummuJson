package https.com.newsapp.domain.usecase

import https.com.newsapp.data.model.LoginResponse
import https.com.newsapp.domain.repository.LoginRepository

/**
 * Use Case для выполнения авторизации пользователя.
 * Инкапсулирует бизнес-логику входа в систему.
 * Следует принципу Single Responsibility - отвечает только за логику авторизации.
 *
 * @property repository репозиторий для работы с данными авторизации
 */
class LoginUseCase(
    private val repository: LoginRepository
) {

    /**
     * Выполняет авторизацию пользователя.
     * Валидирует входные данные и вызывает метод репозитория.
     *
     * @param username имя пользователя
     * @param password пароль
     * @return Result с LoginResponse при успехе или Exception при ошибке
     */
    suspend operator fun invoke(
        username: String,
        password: String
    ): Result<LoginResponse> {
        // Валидация входных данных
        if (username.isBlank()) {
            return Result.failure(Exception("Username cannot be empty"))
        }

        if (password.isBlank()) {
            return Result.failure(Exception("Password cannot be empty"))
        }

        // Делегируем выполнение репозиторию
        return repository.login(username, password)
    }
}