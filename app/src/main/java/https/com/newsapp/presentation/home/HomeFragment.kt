package https.com.newsapp.presentation.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import https.com.newsapp.R
import https.com.newsapp.core.SessionManager
import https.com.newsapp.core.RetrofitInstance
import https.com.newsapp.data.repository.ProductRepositoryImpl
import https.com.newsapp.databinding.FragmentHomeBinding
import https.com.newsapp.domain.usecase.GetProductsUseCase
import https.com.newsapp.presentation.home.adapter.ProductAdapter


/**
 * Главный экран приложения после авторизации.
 * Отображает список продуктов с пагинацией и кнопку выхода в Toolbar.
 */
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var productAdapter: ProductAdapter

    // Инициализация ViewModel через Factory
    private val viewModel: HomeViewModel by viewModels {
        val repository = ProductRepositoryImpl(RetrofitInstance.productApi)
        val useCase = GetProductsUseCase(repository)
        val sessionManager = SessionManager(requireContext())
        HomeViewModelFactory(useCase, sessionManager)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        setupRecyclerView()
        setupObservers()
        setupListeners()
    }

    /**
     * Настраивает Toolbar с приветствием и кнопкой выхода.
     */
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
     * Настраивает RecyclerView для отображения списка продуктов.
     */
    private fun setupRecyclerView() {
        // Создаем adapter с обработчиком клика
        productAdapter = ProductAdapter { product ->
            // При клике на продукт переходим на экран деталей
            navigateToProductDetail(product.id)
        }

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = productAdapter

            // Добавляем слушателя для пагинации
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)

                    val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                    val visibleItemCount = layoutManager.childCount
                    val totalItemCount = layoutManager.itemCount
                    val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

                    // Загружаем следующую страницу когда достигли конца списка
                    if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount && firstVisibleItemPosition >= 0 && viewModel.canLoadMore()) {
                        viewModel.loadMoreProducts()
                    }
                }
            })
        }
    }

    /**
     * Настраивает наблюдателей за LiveData из ViewModel.
     */
    private fun setupObservers() {
        // Наблюдаем за именем пользователя
        viewModel.username.observe(viewLifecycleOwner) { username ->
            binding.toolbar.title = "Welcome, $username!"
        }

        // Наблюдаем за списком продуктов
        viewModel.products.observe(viewLifecycleOwner) { products ->
            productAdapter.submitList(products)

            // Показываем/скрываем пустое состояние
            binding.tvEmpty.visibility = if (products.isEmpty()) View.VISIBLE else View.GONE
        }

        // Наблюдаем за состоянием загрузки
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.swipeRefresh.isRefreshing = false
        }

        // Наблюдаем за состоянием загрузки следующей страницы
        viewModel.isLoadingMore.observe(viewLifecycleOwner) { isLoadingMore ->
            binding.progressBarBottom.visibility = if (isLoadingMore) View.VISIBLE else View.GONE
        }

        // Наблюдаем за ошибками
        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            showError(message)
        }
    }

    /**
     * Настраивает слушателей для UI элементов.
     */
    private fun setupListeners() {
// Pull-to-refresh
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadProducts()
        }
    }

    /**
     * Переходит на экран детальной информации о продукте.
     *
     * @param productId ID продукта
     */
    private fun navigateToProductDetail(productId: Int) {
        val action = HomeFragmentDirections.actionHomeFragmentToProductDetailFragment(productId)
        findNavController().navigate(action)
    }

    /**
     * Показывает сообщение об ошибке.
     */
    private fun showError(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }

    /**
     * Выполняет выход из системы.
     */
    private fun performLogout() {
        viewModel.logout()
        findNavController().navigate(R.id.action_homeFragment_to_loginFragment)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}