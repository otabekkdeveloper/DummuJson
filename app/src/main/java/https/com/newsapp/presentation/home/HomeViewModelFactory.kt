package https.com.newsapp.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import https.com.newsapp.core.SessionManager
import https.com.newsapp.domain.usecase.GetProductsUseCase
import https.com.newsapp.domain.usecase.SearchProductsUseCase

/**
 * Фабрика для создания HomeViewModel с зависимостями.
 */
class HomeViewModelFactory(
    private val getProductsUseCase: GetProductsUseCase,
    private val searchProductsUseCase: SearchProductsUseCase,
    private val sessionManager: SessionManager
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            return HomeViewModel(getProductsUseCase, searchProductsUseCase, sessionManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}