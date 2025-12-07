package https.com.newsapp.presentation

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import https.com.newsapp.R
import https.com.newsapp.databinding.ActivityMainBinding

/**
 * Главная Activity приложения.
 * Управляет навигацией между фрагментами.
 * Стартовый экран - SplashFragment.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Настройка Navigation Component
        setupNavigation()
    }

    /**
     * Инициализирует Navigation Controller.
     * Начальный граф навигации устанавливается автоматически
     * с SplashFragment как стартовым экраном.
     */
    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController
    }

    /**
     * Обрабатывает нажатие кнопки "Назад".
     * Делегирует обработку Navigation Controller.
     */
    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}