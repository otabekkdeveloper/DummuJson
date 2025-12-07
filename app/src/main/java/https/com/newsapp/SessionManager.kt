package https.com.newsapp

import android.R
import android.content.Context
import android.content.SharedPreferences

/**
 * Менеджер сессии пользователя.
 * Управляет сохранением и получением данных авторизации через SharedPreferences.
 *
 * @property context контекст приложения для доступа к SharedPreferences
 */
class SessionManager(context: Context) {

    // Имя файла SharedPreferences
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "user_session"

        // Ключи для хранения данных
        private const val KEY_TOKEN = "access_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USERNAME = "username"
        private const val KEY_EMAIL = "email"
        private const val KEY_FIRST_NAME = "first_name"
        private const val KEY_LAST_NAME = "last_name"
        private const val KEY_USER_IMAGE = "user_image"
    }

    /**
     * Сохраняет данные пользователя после успешной авторизации.
     *
     * @param token JWT токен доступа
     * @param userId ID пользователя
     * @param username имя пользователя
     * @param email email пользователя
     * @param firstName имя
     * @param lastName фамилия
     */
    fun saveUserSession(
        token: String,
        userId: Int,
        username: String,
        email: String,
        firstName: String,
        lastName: String,
        userImage: String
    ) {
        prefs.edit().apply {
            putString(KEY_TOKEN, token)
            putInt(KEY_USER_ID, userId)
            putString(KEY_USERNAME, username)
            putString(KEY_EMAIL, email)
            putString(KEY_FIRST_NAME, firstName)
            putString(KEY_LAST_NAME, lastName)
            putString(KEY_USER_IMAGE, userImage)
            apply()
        }
    }

    /**
     * Получает сохраненный токен доступа.
     *
     * @return токен или null если не найден
     */
    fun getToken(): String? {
        return prefs.getString(KEY_TOKEN, null)
    }

    /**
     * Получает ID пользователя.
     *
     * @return userId или -1 если не найден
     */
    fun getUserId(): Int {
        return prefs.getInt(KEY_USER_ID, -1)
    }

    /**
     * Получает имя пользователя.
     *
     * @return username или null если не найден
     */
    fun getUsername(): String? {
        return prefs.getString(KEY_USERNAME, null)
    }

    /**
     * Получает email пользователя.
     *
     * @return email или null если не найден
     */
    fun getEmail(): String? {
        return prefs.getString(KEY_EMAIL, null)
    }

    /**
     * Получает полное имя пользователя.
     *
     * @return строка "Имя Фамилия"
     */
    fun getFullName(): String {
        val firstName = prefs.getString(KEY_FIRST_NAME, "") ?: ""
        val lastName = prefs.getString(KEY_LAST_NAME, "") ?: ""
        return "$firstName $lastName".trim()
    }

    fun getUserImage(): String? {
        return prefs.getString(KEY_USER_IMAGE, null)
    }


    /**
     * Проверяет, авторизован ли пользователь.
     *
     * @return true если токен существует, иначе false
     */
    fun isLoggedIn(): Boolean {
        return !getToken().isNullOrEmpty()
    }

    /**
     * Очищает все данные сессии (выход из системы).
     */
    fun clearSession() {
        prefs.edit().clear().apply()
    }
}