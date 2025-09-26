// app/src/main/java/com/triptide3/app/data/UserRepo.kt
package data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteConstraintException
import android.util.Patterns
import com.triptide3.app.data.UserContract.UserEntry
import java.security.MessageDigest
import java.util.Locale

/**
 * Simple SQLite repository for local users.
 * - CREATE: createUser(...)
 * - READ:   getUserByEmail(...), getUserById(...), login(...)
 * - UPDATE: updateName(...), changePassword(...)
 * - DELETE: deleteUser(...)
 * - Extra:  emailExists(...)
 *
 * Passwords are stored as SHA-256 hashes (no salts).
 * For production with a server backend, use bcrypt/Argon2 + salts.
 */
data class User(
    val id: Long,
    val name: String,
    val email: String,
    val createdAt: Long
)

class UserRepo(context: Context) {

    private val dbHelper = UserDbHelper(context.applicationContext)

    // ----------------------------
    // CREATE
    // ----------------------------
    /**
     * CREATE user account.
     * @return inserted rowId (>0) on success, or -1 on failure (invalid input or email exists).
     */
    fun createUser(name: String, email: String, rawPassword: String): Long {
        val trimmedName = name.trim()
        val trimmedEmail = email.trim().lowercase(Locale.US)

        // Basic validation
        if (trimmedName.isEmpty()) return -1L
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) return -1L
        if (rawPassword.length < 8) return -1L

        val values = ContentValues().apply {
            put(UserEntry.COLUMN_NAME, trimmedName)
            put(UserEntry.COLUMN_EMAIL, trimmedEmail)
            put(UserEntry.COLUMN_PASSWORD_HASH, sha256(rawPassword))
            put(UserEntry.COLUMN_CREATED_AT, System.currentTimeMillis())
        }

        val db = dbHelper.writableDatabase
        return try {
            db.insertOrThrow(UserEntry.TABLE_NAME, null, values)
        } catch (e: SQLiteConstraintException) {
            // Likely UNIQUE(email) violation
            -1L
        } finally {
            db.close()
        }
    }

    // ----------------------------
    // READ
    // ----------------------------
    /**
     * READ: Fetch a user by email (without password hash).
     */
    fun getUserByEmail(email: String): User? {
        val db = dbHelper.readableDatabase
        val cols = arrayOf(
            UserEntry.COLUMN_ID,
            UserEntry.COLUMN_NAME,
            UserEntry.COLUMN_EMAIL,
            UserEntry.COLUMN_CREATED_AT
        )
        val sel = "${UserEntry.COLUMN_EMAIL} = ?"
        val args = arrayOf(email.trim().lowercase(Locale.US))

        val c: Cursor = db.query(
            UserEntry.TABLE_NAME,
            cols,
            sel, args,
            null, null, null,
            "1"
        )

        c.use {
            val user = if (it.moveToFirst()) {
                User(
                    id = it.getLong(it.getColumnIndexOrThrow(UserEntry.COLUMN_ID)),
                    name = it.getString(it.getColumnIndexOrThrow(UserEntry.COLUMN_NAME)),
                    email = it.getString(it.getColumnIndexOrThrow(UserEntry.COLUMN_EMAIL)),
                    createdAt = it.getLong(it.getColumnIndexOrThrow(UserEntry.COLUMN_CREATED_AT))
                )
            } else null
            db.close()
            return user
        }
    }

    /**
     * READ: Fetch a user by ID (handy for Edit Profile prefill).
     */
    fun getUserById(id: Long): User? {
        val db = dbHelper.readableDatabase
        val cols = arrayOf(
            UserEntry.COLUMN_ID,
            UserEntry.COLUMN_NAME,
            UserEntry.COLUMN_EMAIL,
            UserEntry.COLUMN_CREATED_AT
        )
        val c: Cursor = db.query(
            UserEntry.TABLE_NAME, cols,
            "${UserEntry.COLUMN_ID} = ?", arrayOf(id.toString()),
            null, null, null, "1"
        )
        c.use {
            val user = if (it.moveToFirst()) {
                User(
                    id = it.getLong(it.getColumnIndexOrThrow(UserEntry.COLUMN_ID)),
                    name = it.getString(it.getColumnIndexOrThrow(UserEntry.COLUMN_NAME)),
                    email = it.getString(it.getColumnIndexOrThrow(UserEntry.COLUMN_EMAIL)),
                    createdAt = it.getLong(it.getColumnIndexOrThrow(UserEntry.COLUMN_CREATED_AT))
                )
            } else null
            db.close()
            return user
        }
    }

    /**
     * READ (Login): Validate email + password and return the User if OK, else null.
     */
    fun login(email: String, rawPassword: String): User? {
        val db = dbHelper.readableDatabase
        val cols = arrayOf(
            UserEntry.COLUMN_ID,
            UserEntry.COLUMN_NAME,
            UserEntry.COLUMN_EMAIL,
            UserEntry.COLUMN_PASSWORD_HASH,
            UserEntry.COLUMN_CREATED_AT
        )
        val sel = "${UserEntry.COLUMN_EMAIL} = ?"
        val args = arrayOf(email.trim().lowercase(Locale.US))

        val c = db.query(
            UserEntry.TABLE_NAME,
            cols,
            sel, args,
            null, null, null,
            "1"
        )

        c.use {
            if (!it.moveToFirst()) {
                db.close()
                return null
            }
            val storedHash = it.getString(it.getColumnIndexOrThrow(UserEntry.COLUMN_PASSWORD_HASH))
            val ok = storedHash.equals(sha256(rawPassword), ignoreCase = true)
            val user = if (ok) {
                User(
                    id = it.getLong(it.getColumnIndexOrThrow(UserEntry.COLUMN_ID)),
                    name = it.getString(it.getColumnIndexOrThrow(UserEntry.COLUMN_NAME)),
                    email = it.getString(it.getColumnIndexOrThrow(UserEntry.COLUMN_EMAIL)),
                    createdAt = it.getLong(it.getColumnIndexOrThrow(UserEntry.COLUMN_CREATED_AT))
                )
            } else null
            db.close()
            return user
        }
    }

    /**
     * Utility: check if an email is already registered.
     */
    fun emailExists(email: String): Boolean {
        val db = dbHelper.readableDatabase
        val c = db.query(
            UserEntry.TABLE_NAME,
            arrayOf(UserEntry.COLUMN_ID),
            "${UserEntry.COLUMN_EMAIL} = ?",
            arrayOf(email.trim().lowercase(Locale.US)),
            null, null, null,
            "1"
        )
        c.use {
            val exists = it.moveToFirst()
            db.close()
            return exists
        }
    }

    // ----------------------------
    // UPDATE
    // ----------------------------
    /**
     * UPDATE: change only the display name.
     */
    fun updateName(userId: Long, newName: String): Boolean {
        val name = newName.trim()
        if (name.isEmpty()) return false

        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(UserEntry.COLUMN_NAME, name)
        }
        val rows = db.update(
            UserEntry.TABLE_NAME,
            values,
            "${UserEntry.COLUMN_ID} = ?",
            arrayOf(userId.toString())
        )
        db.close()
        return rows > 0
    }

    /**
     * UPDATE: change password (verifies current password first).
     */
    fun changePassword(userId: Long, currentRaw: String, newRaw: String): Boolean {
        if (newRaw.length < 8) return false

        // Read current hash
        val rdb = dbHelper.readableDatabase
        val cur = rdb.query(
            UserEntry.TABLE_NAME,
            arrayOf(UserEntry.COLUMN_PASSWORD_HASH),
            "${UserEntry.COLUMN_ID} = ?",
            arrayOf(userId.toString()),
            null, null, null, "1"
        )
        val currentOk = cur.use {
            if (!it.moveToFirst()) { rdb.close(); return false }
            val stored = it.getString(it.getColumnIndexOrThrow(UserEntry.COLUMN_PASSWORD_HASH))
            stored.equals(sha256(currentRaw), ignoreCase = true)
        }
        rdb.close()
        if (!currentOk) return false

        // Write new hash
        val wdb = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(UserEntry.COLUMN_PASSWORD_HASH, sha256(newRaw))
        }
        val rows = wdb.update(
            UserEntry.TABLE_NAME,
            values,
            "${UserEntry.COLUMN_ID} = ?",
            arrayOf(userId.toString())
        )
        wdb.close()
        return rows > 0
    }

    // ----------------------------
    // DELETE
    // ----------------------------
    /**
     * DELETE: permanently remove the user row.
     */
    fun deleteUser(userId: Long): Boolean {
        val db = dbHelper.writableDatabase
        val rows = db.delete(
            UserEntry.TABLE_NAME,
            "${UserEntry.COLUMN_ID} = ?",
            arrayOf(userId.toString())
        )
        db.close()
        return rows > 0
    }

    // ----------------------------
    // Helpers
    // ----------------------------
    private fun sha256(text: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val bytes = md.digest(text.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
