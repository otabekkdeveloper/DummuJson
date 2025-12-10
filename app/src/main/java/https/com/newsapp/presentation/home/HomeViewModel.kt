package https.com.newsapp.presentation.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import https.com.newsapp.core.SessionManager
import https.com.newsapp.data.model.Product
import https.com.newsapp.domain.usecase.GetProductsUseCase
import kotlinx.coroutines.launch

/**
 * ViewModel для главного экрана.
 * Управляет загрузкой и отображением списка продуктов с пагинацией.
 *
 * @property getProductsUseCase use case для загрузки продуктов
 * @property sessionManager менеджер сессии пользователя
 */
class HomeViewModel(
    private val getProductsUseCase: GetProductsUseCase,
    private val sessionManager: SessionManager
) : ViewModel() {

    // Количество продуктов на странице
    private val pageSize = 10

    // Текущее смещение для пагинации
    private var currentSkip = 0

    // Флаг: есть ли еще продукты для загрузки
    private var hasMoreProducts = true

    // LiveData для списка продуктов
    private val _products = MutableLiveData<List<Product>>(emptyList())
    val products: LiveData<List<Product>> = _products

    // LiveData для состояния загрузки
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    // LiveData для ошибок
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    // LiveData для состояния загрузки следующей страницы
    private val _isLoadingMore = MutableLiveData<Boolean>()
    val isLoadingMore: LiveData<Boolean> = _isLoadingMore

    // Информация о пользователе
    private val _username = MutableLiveData<String>()
    val username: LiveData<String> = _username

    init {
        loadUserInfo()
        loadProducts()
    }

    /**
     * Загружает информацию о текущем пользователе.
     */
    private fun loadUserInfo() {
        _username.value = sessionManager.getUsername() ?: "User"
    }

    /**
     * Загружает первую страницу продуктов.
     */
    fun loadProducts() {
        if (_isLoading.value == true) return

        _isLoading.value = true
        currentSkip = 0
        hasMoreProducts = true

        viewModelScope.launch {
            try {
                val result = getProductsUseCase(limit = pageSize, skip = currentSkip)

                if (result.isSuccess) {
                    val response = result.getOrNull()
                    response?.let {
                        _products.value = it.products
                        currentSkip += it.products.size
                        hasMoreProducts = currentSkip < it.total
                    }
                } else {
                    _errorMessage.value = result.exceptionOrNull()?.message
                        ?: "Failed to load products"
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Unknown error"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Загружает следующую страницу продуктов (для пагинации).
     */
    fun loadMoreProducts() {
        if (_isLoadingMore.value == true || !hasMoreProducts) return

        _isLoadingMore.value = true

        viewModelScope.launch {
            try {
                val result = getProductsUseCase(limit = pageSize, skip = currentSkip)

                if (result.isSuccess) {
                    val response = result.getOrNull()
                    response?.let {
                        val currentList = _products.value.orEmpty()
                        _products.value = currentList + it.products
                        currentSkip += it.products.size
                        hasMoreProducts = currentSkip < it.total
                    }
                } else {
                    _errorMessage.value = result.exceptionOrNull()?.message
                        ?: "Failed to load more products"
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Unknown error"
            } finally {
                _isLoadingMore.value = false
            }
        }
    }

    /**
     * Выполняет выход из системы.
     */
    fun logout() {
        sessionManager.clearSession()
    }

    /**
     * Проверяет, можно ли загрузить еще продукты.
     */
    fun canLoadMore(): Boolean = hasMoreProducts
}