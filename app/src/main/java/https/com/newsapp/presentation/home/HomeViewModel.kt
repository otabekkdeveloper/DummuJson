package https.com.newsapp.presentation.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import https.com.newsapp.core.SessionManager
import https.com.newsapp.data.model.Product
import https.com.newsapp.domain.usecase.GetProductsUseCase
import https.com.newsapp.domain.usecase.SearchProductsUseCase
import kotlinx.coroutines.launch

/**
 * ViewModel для главного экрана.
 * Управляет загрузкой, поиском и отображением списка продуктов.
 */
class HomeViewModel(
    private val getProductsUseCase: GetProductsUseCase,
    private val searchProductsUseCase: SearchProductsUseCase,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val pageSize = 10
    private var currentSkip = 0
    private var hasMoreProducts = true

    // Текущий поисковый запрос
    private var currentSearchQuery: String? = null

    // Флаг: режим поиска активен
    private val _isSearchMode = MutableLiveData<Boolean>(false)
    val isSearchMode: LiveData<Boolean> = _isSearchMode

    private val _products = MutableLiveData<List<Product>>(emptyList())
    val products: LiveData<List<Product>> = _products

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    private val _isLoadingMore = MutableLiveData<Boolean>()
    val isLoadingMore: LiveData<Boolean> = _isLoadingMore

    private val _username = MutableLiveData<String>()
    val username: LiveData<String> = _username

    init {
        loadUserInfo()
        loadProducts()
    }

    private fun loadUserInfo() {
        _username.value = sessionManager.getUsername() ?: "User"
    }

    /**
     * Загружает первую страницу продуктов (обычный режим).
     */
    fun loadProducts() {
        if (_isLoading.value == true) return

        // Выходим из режима поиска
        currentSearchQuery = null
        _isSearchMode.value = false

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
     * Выполняет поиск продуктов по запросу.
     *
     * @param query поисковый запрос
     */
    fun searchProducts(query: String) {
        if (query.isBlank()) {
            // Если запрос пустой - загружаем все продукты
            loadProducts()
            return
        }

        if (_isLoading.value == true) return

        // Входим в режим поиска
        currentSearchQuery = query
        _isSearchMode.value = true

        _isLoading.value = true
        currentSkip = 0
        hasMoreProducts = true

        viewModelScope.launch {
            try {
                val result = searchProductsUseCase(query = query, limit = pageSize, skip = currentSkip)

                if (result.isSuccess) {
                    val response = result.getOrNull()
                    response?.let {
                        _products.value = it.products
                        currentSkip += it.products.size
                        hasMoreProducts = currentSkip < it.total
                    }
                } else {
                    _errorMessage.value = result.exceptionOrNull()?.message
                        ?: "Failed to search products"
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Unknown error"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Загружает следующую страницу продуктов.
     * Работает как для обычного режима, так и для поиска.
     */
    fun loadMoreProducts() {
        if (_isLoadingMore.value == true || !hasMoreProducts) return

        _isLoadingMore.value = true

        viewModelScope.launch {
            try {
                val result = if (_isSearchMode.value == true && currentSearchQuery != null) {
                    // Режим поиска - загружаем больше результатов поиска
                    searchProductsUseCase(
                        query = currentSearchQuery!!,
                        limit = pageSize,
                        skip = currentSkip
                    )
                } else {
                    // Обычный режим - загружаем больше всех продуктов
                    getProductsUseCase(limit = pageSize, skip = currentSkip)
                }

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
     * Очищает поиск и возвращается к списку всех продуктов.
     */
    fun clearSearch() {
        currentSearchQuery = null
        _isSearchMode.value = false
        loadProducts()
    }

    fun logout() {
        sessionManager.clearSession()
    }

    fun canLoadMore(): Boolean = hasMoreProducts
}