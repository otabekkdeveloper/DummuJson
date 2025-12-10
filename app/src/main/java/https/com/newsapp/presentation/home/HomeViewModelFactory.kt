package https.com.newsapp.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import https.com.newsapp.core.SessionManager
import https.com.newsapp.domain.usecase.GetProductsUseCase

/**
 * Фабрика для создания HomeViewModel с зависимостями.
 *
 * @property getProductsUseCase use case для загрузки продуктов
 * @property sessionManager менеджер сессии
 */
class HomeViewModelFactory(
    private val getProductsUseCase: GetProductsUseCase,
    private val sessionManager: SessionManager
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            return HomeViewModel(getProductsUseCase, sessionManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}