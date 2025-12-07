package https.com.newsapp.domain.usecase

import https.com.newsapp.data.model.ProductResponse
import https.com.newsapp.domain.repository.ProductRepository

/**
 * Use Case для получения списка продуктов.
 * Инкапсулирует бизнес-логику загрузки товаров с пагинацией.
 *
 * @property repository репозиторий для работы с продуктами
 */
class GetProductsUseCase(
    private val repository: ProductRepository
) {

    /**
     * Выполняет загрузку продуктов.
     *
     * @param limit количество продуктов для загрузки
     * @param skip смещение для пагинации
     * @return Result с ProductResponse при успехе или Exception при ошибке
     */
    suspend operator fun invoke(
        limit: Int = 10,
        skip: Int = 0
    ): Result<ProductResponse> {
        // Валидация параметров
        if (limit <= 0) {
            return Result.failure(Exception("Limit must be greater than 0"))
        }

        if (skip < 0) {
            return Result.failure(Exception("Skip must be non-negative"))
        }

        return repository.getProducts(limit, skip)
    }
}