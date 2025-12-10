// LoginViewModelFactory.kt
package https.com.newsapp.presentation.login
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import https.com.newsapp.core.SessionManager
import https.com.newsapp.domain.usecase.LoginUseCase

/**
 * Фабрика для создания LoginViewModel с зависимостями.
 * Необходима для передачи параметров в конструктор ViewModel.
 *
 * @property loginUseCase use case для авторизации
 * @property sessionManager менеджер сессии пользователя
 */
class LoginViewModelFactory(
    private val loginUseCase: LoginUseCase,
    private val sessionManager: SessionManager
) : ViewModelProvider.Factory {

    /**
     * Создает экземпляр ViewModel.
     *
     * @param modelClass класс создаваемой ViewModel
     * @return экземпляр LoginViewModel
     * @throws IllegalArgumentException если modelClass не является LoginViewModel
     */
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            return LoginViewModel(loginUseCase, sessionManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}