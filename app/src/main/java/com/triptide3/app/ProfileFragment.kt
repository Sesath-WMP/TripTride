// app/src/main/java/com/triptide3/app/ui/profile/ProfileFragment.kt
package com.triptide3.app

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.triptide3.app.data.SessionManager
import data.UserRepo
import com.triptide3.app.databinding.ProfileBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProfileFragment : Fragment(R.layout.profile) {

    private var _b: ProfileBinding? = null
    private val b get() = _b!!
    private lateinit var repo: UserRepo
    private lateinit var session: SessionManager

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _b = ProfileBinding.bind(view)

        b.editbtn.setOnClickListener {
            findNavController().navigate(R.id.editProfileFragment)
        }

        repo = UserRepo(requireContext())
        session = SessionManager(requireContext())

        // If not logged in, go to Sign In
        if (!session.isLoggedIn()) {
            findNavController().navigate(R.id.signInFragment)
            return
        }


        // Load and display current user
        val email = session.userEmail()!!
        viewLifecycleOwner.lifecycleScope.launch {
            val user = withContext(Dispatchers.IO) { repo.getUserByEmail(email) }
            if (user == null) {
                snack("User not found. Please sign in again.")
                session.clear()
                findNavController().navigate(R.id.signInFragment)
                return@launch
            }
            b.displayname.text = user.name
            b.displaymail.text = user.email
        }

        // Logout
        b.logoutbtn.setOnClickListener {
            session.clear()
            // Optional: clear back stack so user can’t return with back button
            findNavController().navigate(R.id.signInFragment)
        }
    }

    private fun snack(msg: String) =
        Snackbar.make(requireView(), msg, Snackbar.LENGTH_LONG).show()

    override fun onDestroyView() {
        _b = null
        super.onDestroyView()
    }
}
