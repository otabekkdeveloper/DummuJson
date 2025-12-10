package https.com.newsapp.presentation.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import https.com.newsapp.data.model.Product
import https.com.newsapp.domain.usecase.GetProductDetailUseCase
import kotlinx.coroutines.launch

class ProductDetailViewModel(
    private val getProductDetailUseCase: GetProductDetailUseCase
): ViewModel() {

    // Live data for product
    private val _product = MutableLiveData<Product>()
    val product: LiveData<Product> = _product

    //Live data for loading state
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading : LiveData<Boolean> = _isLoading

    //Live data for error
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage


    fun loadProductDetail(productId : Int){

        if (_isLoading.value == true) return

        _isLoading.value = true

        viewModelScope.launch {

            try {
                val result = getProductDetailUseCase(productId)

                if (result.isSuccess) {
                    _product.value = result.getOrNull()
                } else{
                    _errorMessage.value = result.exceptionOrNull()?.message
                        ?: "Failed to load product details"
                }
            } catch (e: Exception){
                _errorMessage.value = e.message ?: "Unknown error"
            } finally {
                _isLoading.value = false
            }




        }


    }


}