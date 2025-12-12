package https.com.newsapp.presentation.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import https.com.newsapp.R
import https.com.newsapp.core.RetrofitInstance
import https.com.newsapp.core.SessionManager
import https.com.newsapp.data.repository.ProductRepositoryImpl
import https.com.newsapp.databinding.FragmentHomeBinding
import https.com.newsapp.domain.usecase.GetProductsUseCase
import https.com.newsapp.domain.usecase.SearchProductsUseCase
import https.com.newsapp.presentation.home.adapter.ProductAdapter

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var productAdapter: ProductAdapter

    private val viewModel: HomeViewModel by viewModels {
        val repository = ProductRepositoryImpl(RetrofitInstance.productApi)
        val getProductsUseCase = GetProductsUseCase(repository)
        val searchProductsUseCase = SearchProductsUseCase(repository)
        val sessionManager = SessionManager(requireContext())
        HomeViewModelFactory(getProductsUseCase, searchProductsUseCase, sessionManager)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        setupSearchView()
        setupRecyclerView()
        setupObservers()
        setupListeners()
    }

    private fun setupToolbar() {
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_logout -> {
                    performLogout()
                    true
                }
                else -> false
            }
        }
    }

    /**
     * Настраивает SearchView для поиска продуктов.
     */
    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let {
                    if (it.isNotBlank()) {
                        viewModel.searchProducts(it)
                    }
                }
                // Скрываем клавиатуру
                binding.searchView.clearFocus()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                // Можно добавить живой поиск (search as you type)
                // Но для экономии запросов лучше искать только по Enter/Submit
                return true
            }
        })

        // Кнопка очистки поиска
        binding.searchView.setOnCloseListener {
            viewModel.clearSearch()
            false
        }
    }

    private fun setupRecyclerView() {
        productAdapter = ProductAdapter { product ->
            navigateToProductDetail(product.id)
        }

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = productAdapter

            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)

                    val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                    val visibleItemCount = layoutManager.childCount
                    val totalItemCount = layoutManager.itemCount
                    val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

                    if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount
                        && firstVisibleItemPosition >= 0
                        && viewModel.canLoadMore()) {
                        viewModel.loadMoreProducts()
                    }
                }
            })
        }
    }

    private fun setupObservers() {
        viewModel.username.observe(viewLifecycleOwner) { username ->
            binding.toolbar.title = "Welcome, $username!"
        }

        viewModel.products.observe(viewLifecycleOwner) { products ->
            productAdapter.submitList(products)
            binding.tvEmpty.visibility = if (products.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.swipeRefresh.isRefreshing = false
        }

        viewModel.isLoadingMore.observe(viewLifecycleOwner) { isLoadingMore ->
            binding.progressBarBottom.visibility = if (isLoadingMore) View.VISIBLE else View.GONE
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            showError(message)
        }

        // Показываем/скрываем индикатор режима поиска
        viewModel.isSearchMode.observe(viewLifecycleOwner) { isSearchMode ->
            // Можно добавить визуальный индикатор что мы в режиме поиска
            if (isSearchMode) {
                binding.tvEmpty.text = "No products found"
            } else {
                binding.tvEmpty.text = "No products available"
            }
        }
    }

    private fun setupListeners() {
        binding.swipeRefresh.setOnRefreshListener {
            // Если поиск активен - очищаем его
            if (viewModel.isSearchMode.value == true) {
                binding.searchView.setQuery("", false)
                viewModel.clearSearch()
            } else {
                viewModel.loadProducts()
            }
        }
    }

    private fun navigateToProductDetail(productId: Int) {
        val action = HomeFragmentDirections.actionHomeFragmentToProductDetailFragment(productId)
        findNavController().navigate(action)
    }

    private fun showError(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }

    private fun performLogout() {
        viewModel.logout()
        findNavController().navigate(R.id.action_homeFragment_to_loginFragment)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}