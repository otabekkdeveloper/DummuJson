package https.com.newsapp.presentation.detail

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import https.com.newsapp.core.RetrofitInstance
import https.com.newsapp.data.repository.ProductRepositoryImpl
import https.com.newsapp.databinding.FragmentProductDetailBinding
import https.com.newsapp.domain.usecase.GetProductDetailUseCase
import https.com.newsapp.presentation.detail.adapter.ReviewAdapter

class ProductDetailFragment : Fragment() {

    private val TAG = "ProductDetailFragment"

    private var _binding: FragmentProductDetailBinding? = null
    private val binding get() = _binding!!

    private val args: ProductDetailFragmentArgs by navArgs()

    private lateinit var reviewAdapter: ReviewAdapter

    private val viewModel: ProductDetailViewModel by viewModels {
        val repository = ProductRepositoryImpl(RetrofitInstance.productApi)
        val useCase = GetProductDetailUseCase(repository)
        ProductDetailViewModelFactory(useCase)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        Log.d(TAG, "onCreateView")
        _binding = FragmentProductDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(TAG, "onViewCreated with productId: ${args.productId}")

        setupToolbar()
        setupRecyclerView()
        setupObservers()

        viewModel.loadProductDetail(args.productId)
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupRecyclerView() {
        reviewAdapter = ReviewAdapter()
        binding.rvReviews.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = reviewAdapter
        }
    }

    private fun setupObservers() {
        Log.d(TAG, "Setting up observers")

        // Наблюдаем за продуктом
        viewModel.product.observe(viewLifecycleOwner) { product ->
            Log.d(TAG, "Product LiveData changed: ${product.title}")
            displayProductDetails(product)
        }

        // Наблюдаем за состоянием загрузки
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            Log.d(TAG, "isLoading changed: $isLoading")
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.scrollView.visibility = if (isLoading) View.GONE else View.VISIBLE
        }

        // Наблюдаем за ошибками
        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            Log.e(TAG, "Error message: $message")
            showError(message)
        }
    }

    private fun displayProductDetails(product: https.com.newsapp.data.model.Product) {
        Log.d(TAG, "displayProductDetails called")

        with(binding) {
            toolbar.title = product.title
            tvTitle.text = product.title
            tvDescription.text = product.description ?: "No description available"
            tvPrice.text = "$${product.price}"

            Log.d(TAG, "Basic info set: ${product.title}, $${product.price}")

            product.brand?.let {
                tvBrand.text = "Brand: $it"
                tvBrand.visibility = View.VISIBLE
                Log.d(TAG, "Brand set: $it")
            }

            product.category?.let {
                tvCategory.text = "Category: $it"
                tvCategory.visibility = View.VISIBLE
            }

            product.rating?.let {
                tvRating.text = "⭐ $it / 5.0"
                tvRating.visibility = View.VISIBLE
            }

            product.stock?.let {
                tvStock.text = "Stock: $it units"
                tvStock.visibility = View.VISIBLE
            }

            product.sku?.let {
                tvSku.text = "SKU: $it"
                tvSku.visibility = View.VISIBLE
            }

            product.weight?.let {
                tvWeight.text = "Weight: $it kg"
                tvWeight.visibility = View.VISIBLE
            }

            product.dimensions?.let { dim ->
                tvDimensions.text = "Dimensions: ${dim.width} x ${dim.height} x ${dim.depth} cm"
                tvDimensions.visibility = View.VISIBLE
            }

            product.discountPercentage?.let {
                tvDiscount.text = "Discount: ${it}%"
                tvDiscount.visibility = View.VISIBLE
            }

            product.warrantyInformation?.let {
                tvWarranty.text = "Warranty: $it"
                tvWarranty.visibility = View.VISIBLE
            }

            product.shippingInformation?.let {
                tvShipping.text = "Shipping: $it"
                tvShipping.visibility = View.VISIBLE
            }

            product.returnPolicy?.let {
                tvReturnPolicy.text = "Return Policy: $it"
                tvReturnPolicy.visibility = View.VISIBLE
            }

            product.availabilityStatus?.let {
                tvAvailability.text = "Availability: $it"
                tvAvailability.visibility = View.VISIBLE
            }

            product.minimumOrderQuantity?.let {
                tvMinOrder.text = "Minimum Order: $it units"
                tvMinOrder.visibility = View.VISIBLE
            }

            product.tags?.let { tags ->
                if (tags.isNotEmpty()) {
                    tvTags.text = "Tags: ${tags.joinToString(", ")}"
                    tvTags.visibility = View.VISIBLE
                }
            }

            product.reviews?.let { reviews ->
                Log.d(TAG, "Reviews count: ${reviews.size}")
                if (reviews.isNotEmpty()) {
                    tvReviewsTitle.visibility = View.VISIBLE
                    rvReviews.visibility = View.VISIBLE
                    reviewAdapter.submitList(reviews)
                } else {
                    tvReviewsTitle.visibility = View.GONE
                    rvReviews.visibility = View.GONE
                }
            }
        }

        Log.d(TAG, "displayProductDetails completed")
    }

    private fun showError(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        Log.d(TAG, "onDestroyView")
        _binding = null
    }
}