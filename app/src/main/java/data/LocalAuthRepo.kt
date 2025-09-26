package data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LocalAuthRepo(context: Context) {

    private val db = AppDatabase.get(context)
    private val users = db.userDao()
    private val prefs = context.getSharedPreferences("auth", Context.MODE_PRIVATE)

    private var currentId: Long
        get() = prefs.getLong("user_id", -1L)
        set(v) { prefs.edit().putLong("user_id", v).apply() }

    fun isLoggedIn(): Boolean = currentId > 0

    suspend fun currentUser(): UserEntity? = withContext(Dispatchers.IO) {
        if (!isLoggedIn()) null else users.findById(currentId)
    }

    fun signOut() { currentId = -1L }

    suspend fun signUp(name: String, email: String, password: String) = runCatching {
        require(name.isNotBlank()) { "Name required" }
        require(email.isNotBlank()) { "Email required" }
        require(password.length >= 8) { "Password must be 8+ chars" }

        withContext(Dispatchers.IO) {
            val exists = users.findByEmail(email)
            require(exists == null) { "Email already registered" }

            val salt = Crypto.generateSalt()
            val hash = Crypto.hashPassword(password, salt)
            val id = users.insert(UserEntity(
                email = email, name = name, salt = salt, passwordHash = hash
            ))
            val created = users.findById(id)!!
            currentId = created.id
            created
        }
    }

    suspend fun signIn(email: String, password: String) = runCatching {
        withContext(Dispatchers.IO) {
            val user = users.findByEmail(email) ?: error("User not found")
            val hash = Crypto.hashPassword(password, user.salt)
            require(hash == user.passwordHash) { "Invalid credentials" }
            currentId = user.id
            user
        }
    }
}
