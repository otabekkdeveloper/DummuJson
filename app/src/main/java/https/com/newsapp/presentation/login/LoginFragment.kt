package https.com.newsapp.presentation.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import https.com.newsapp.R
import https.com.newsapp.core.SessionManager
import https.com.newsapp.core.RetrofitInstance
import https.com.newsapp.data.repository.LoginRepositoryImpl
import https.com.newsapp.databinding.FragmentLoginBinding
import https.com.newsapp.domain.usecase.LoginUseCase

/**
 * Экран авторизации пользователя.
 * Содержит поля для ввода username и password, кнопку входа.
 */
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    // Инициализация ViewModel через Factory
    private val viewModel: LoginViewModel by viewModels {
        val repository = LoginRepositoryImpl(RetrofitInstance.authApi)
        val useCase = LoginUseCase(repository)
        val sessionManager = SessionManager(requireContext())
        LoginViewModelFactory(useCase, sessionManager)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupObservers()
        setupListeners()
    }

    /**
     * Настраивает слушателей для UI элементов.
     */
    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            performLogin()
        }
    }

    /**
     * Настраивает наблюдателей за LiveData из ViewModel.
     */
    private fun setupObservers() {
        // Наблюдаем за состоянием загрузки
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            updateLoadingState(isLoading)
        }

        // Наблюдаем за результатом авторизации
        viewModel.loginResult.observe(viewLifecycleOwner) { result ->
            handleLoginResult(result)
        }

        // Наблюдаем за сообщениями об ошибках
        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            showError(message)
        }
    }

    /**
     * Выполняет попытку входа в систему.
     * Получает данные из полей ввода и передает их в ViewModel.
     */
    private fun performLogin() {
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        viewModel.login(username, password)
    }

    /**
     * Обновляет UI в зависимости от состояния загрузки.
     *
     * @param isLoading true - показать индикатор загрузки, false - скрыть
     */
    private fun updateLoadingState(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnLogin.isEnabled = !isLoading
        binding.etUsername.isEnabled = !isLoading
        binding.etPassword.isEnabled = !isLoading
    }

    /**
     * Обрабатывает результат попытки авторизации.
     *
     * @param result результат операции (успех или ошибка)
     */
    private fun handleLoginResult(result: Result<*>) {
        if (result.isSuccess) {
            showSuccess()
            navigateToHome()
        } else {
            val errorMsg = result.exceptionOrNull()?.message ?: "Login failed"
            showError(errorMsg)
        }
    }

    /**
     * Показывает сообщение об успешной авторизации.
     */
    private fun showSuccess() {
        Toast.makeText(
            requireContext(),
            "Login successful!",
            Toast.LENGTH_SHORT
        ).show()
    }

    /**
     * Показывает сообщение об ошибке.
     *
     * @param message текст ошибки
     */
    private fun showError(message: String) {
        Toast.makeText(
            requireContext(),
            message,
            Toast.LENGTH_LONG
        ).show()
    }

    /**
     * Переходит на главный экран после успешной авторизации.
     */
    private fun navigateToHome() {
        findNavController().navigate(
            R.id.action_loginFragment_to_homeFragment
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}