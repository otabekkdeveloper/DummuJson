package https.com.newsapp.domain.repository

import https.com.newsapp.data.model.ProductResponse


/**
 * Интерфейс репозитория для работы с продуктами.
 * Определяет контракт для получения данных о товарах.
 */
interface ProductRepository {

    /**
     * Получает список продуктов с пагинацией.
     *
     * @param limit количество продуктов на странице
     * @param skip количество пропускаемых продуктов
     * @return Result с данными продуктов или ошибкой
     */
    suspend fun getProducts(limit: Int, skip: Int): Result<ProductResponse>
}