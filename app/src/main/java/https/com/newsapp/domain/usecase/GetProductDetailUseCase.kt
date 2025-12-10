package https.com.newsapp.domain.usecase

import https.com.newsapp.data.model.Product
import https.com.newsapp.domain.repository.ProductRepository

class GetProductDetailUseCase(
    private val repository: ProductRepository
) {

    suspend operator fun invoke(productId : Int): Result<Product>{
        if(productId <= 0) {
            return Result.failure(Exception("Invalid product ID"))
        }
        return repository.getProductById(productId)
    }

}