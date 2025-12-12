package https.com.newsapp.domain.usecase

import https.com.newsapp.data.model.ProductResponse
import https.com.newsapp.domain.repository.ProductRepository

/**
 * Use Case для поиска продуктов.
 *
 * @property repository репозиторий для работы с продуктами
 */
class SearchProductsUseCase(
    private val repository: ProductRepository
) {

    /**
     * Выполняет поиск продуктов.
     *
     * @param query поисковый запрос
     * @param limit количество результатов
     * @param skip смещение для пагинации
     * @return Result с ProductResponse при успехе или Exception при ошибке
     */
    suspend operator fun invoke(
        query: String,
        limit: Int = 10,
        skip: Int = 0
    ): Result<ProductResponse> {
        // Валидация
        if (query.isBlank()) {
            return Result.failure(Exception("Search query cannot be empty"))
        }

        if (limit <= 0) {
            return Result.failure(Exception("Limit must be greater than 0"))
        }

        if (skip < 0) {
            return Result.failure(Exception("Skip must be non-negative"))
        }

        return repository.searchProducts(query, limit, skip)
    }
}