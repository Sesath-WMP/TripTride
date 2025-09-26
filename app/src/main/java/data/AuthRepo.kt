package data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await


class AuthRepo(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val users = db.collection("users")

    suspend fun signUp(name: String, email: String, password: String) = runCatching {
        val cred = auth.createUserWithEmailAndPassword(email, password).await()
        val uid = cred.user!!.uid
        val profile = UserProfile(uid = uid, name = name, email = email)
        users.document(uid).set(profile).await()
        profile
    }

    suspend fun signIn(email: String, password: String) = runCatching {
        val cred = auth.signInWithEmailAndPassword(email, password).await()
        val uid = cred.user!!.uid
        users.document(uid).get().await().toObject(UserProfile::class.java)!!
    }

    fun currentUid(): String? = auth.currentUser?.uid

    suspend fun getMyProfile(): UserProfile? = currentUid()?.let { uid ->
        users.document(uid).get().await().toObject(UserProfile::class.java)
    }

    suspend fun updateName(newName: String) = runCatching {
        val uid = currentUid() ?: error("Not signed in")
        users.document(uid).update("name", newName).await()
    }

    fun signOut() = auth.signOut()
}
