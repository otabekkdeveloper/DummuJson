package https.com.newsapp.presentation.splashScreen


import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import https.com.newsapp.R
import https.com.newsapp.core.SessionManager
import https.com.newsapp.databinding.FragmentSplashScreenBinding

/**
 * Splash экран приложения.
 * Показывает ProgressBar и проверяет статус авторизации.
 * Через 2 секунды перенаправляет на HomeFragment (если авторизован)
 * или LoginFragment (если не авторизован).
 */
class SplashFragment : Fragment() {

    private var _binding: FragmentSplashScreenBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager

    // Задержка перед переходом (в миллисекундах)
    private val splashDelay = 2000L

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSplashScreenBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Инициализация SessionManager
        sessionManager = SessionManager(requireContext())

        // Проверка авторизации после задержки
        checkAuthenticationStatus()
    }

    /**
     * Проверяет статус авторизации пользователя.
     * Если пользователь авторизован - переходит на HomeFragment,
     * иначе - на LoginFragment.
     */
    private fun checkAuthenticationStatus() {
        Handler(Looper.getMainLooper()).postDelayed({
            if (isAdded) {
                navigateToNextScreen()
            }
        }, splashDelay)
    }

    /**
     * Выполняет навигацию на следующий экран
     * в зависимости от статуса авторизации.
     */
    private fun navigateToNextScreen() {
        val destination = if (sessionManager.isLoggedIn()) {
            // Пользователь авторизован - переходим на главный экран
            R.id.action_splashFragment_to_homeFragment
        } else {
            // Пользователь не авторизован - переходим на экран входа
            R.id.action_splashFragment_to_loginFragment
        }

        findNavController().navigate(destination)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}