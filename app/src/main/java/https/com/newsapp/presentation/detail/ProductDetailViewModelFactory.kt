package https.com.newsapp.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import https.com.newsapp.domain.usecase.GetProductDetailUseCase

class ProductDetailViewModelFactory(
    private val getProductDetailUseCase: GetProductDetailUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProductDetailViewModel::class.java)) {
            return ProductDetailViewModel(getProductDetailUseCase) as T
        }

        throw IllegalArgumentException("Unknown View Model class: ${modelClass.name}")
    }
}