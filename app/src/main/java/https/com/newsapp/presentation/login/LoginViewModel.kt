// LoginViewModel.kt (улучшенная версия)
package https.com.newsapp.presentation.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import https.com.newsapp.core.SessionManager
import https.com.newsapp.data.model.LoginResponse
import https.com.newsapp.domain.usecase.LoginUseCase
import kotlinx.coroutines.launch

/**
 * ViewModel для экрана авторизации.
 * Управляет состоянием UI и бизнес-логикой входа в систему.
 *
 * @property loginUseCase use case для выполнения авторизации
 * @property sessionManager менеджер для сохранения данных сессии
 */
class LoginViewModel(
    private val loginUseCase: LoginUseCase,
    private val sessionManager: SessionManager
) : ViewModel() {

    // LiveData для состояния загрузки
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    // LiveData для результата авторизации
    private val _loginResult = MutableLiveData<Result<LoginResponse>>()
    val loginResult: LiveData<Result<LoginResponse>> = _loginResult

    // LiveData для сообщений об ошибках
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    /**
     * Выполняет авторизацию пользователя.
     * Запускает корутину для асинхронного выполнения запроса.
     *
     * @param username имя пользователя
     * @param password пароль
     */
    fun login(username: String, password: String) {
        // Валидация на уровне UI
        if (username.isBlank() || password.isBlank()) {
            _errorMessage.value = "Please fill in all fields"
            return
        }

        // Показываем индикатор загрузки
        _isLoading.value = true

        viewModelScope.launch {
            try {
                // Вызываем use case
                val result = loginUseCase(username, password)

                // Обрабатываем результат
                if (result.isSuccess) {
                    val loginResponse = result.getOrNull()
                    loginResponse?.let {
                        // Сохраняем данные в SessionManager
                        saveUserSession(it)
                    }
                }

                // Отправляем результат во View
                _loginResult.value = result

            } catch (e: Exception) {
                // Обрабатываем исключения
                _loginResult.value = Result.failure(e)
                _errorMessage.value = e.message ?: "Unknown error occurred"
            } finally {
                // Скрываем индикатор загрузки
                _isLoading.value = false
            }
        }
    }

    /**
     * Сохраняет данные пользователя в SessionManager.
     *
     * @param response ответ от сервера с данными пользователя
     */
    private fun saveUserSession(response: LoginResponse) {
        sessionManager.saveUserSession(
            token = response.accessToken,
            userId = response.id,
            username = response.username,
            email = response.email,
            firstName = response.firstName,
            lastName = response.lastName,
            userImage = response.image

        )
    }
}