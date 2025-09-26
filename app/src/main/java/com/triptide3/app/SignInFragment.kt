// app/src/main/java/com/triptide3/app/ui/auth/SignInFragment.kt
package com.triptide3.app

import android.os.Bundle
import android.util.Patterns
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.triptide3.app.data.SessionManager
import com.triptide3.app.databinding.SignInBinding
import data.UserRepo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SignInFragment : Fragment(R.layout.sign_in) {

    private var _b: SignInBinding? = null
    private val b get() = _b!!
    private lateinit var repo: UserRepo

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _b = SignInBinding.bind(view)
        repo = UserRepo(requireContext())

        // "Sign UP" link -> go to signup
        b.signinsmall.setOnClickListener {
            findNavController().navigate(R.id.signUpFragment)
        }

        // Optional: Forgot password (local UX only)
        b.fogotpswd.setOnClickListener {
            snack("This is an offline app—please create a new account if you forgot the password.")
        }

        // Primary sign-in action
        b.signinbtn.setOnClickListener {
            val email = b.editsignupEmail.text?.toString()?.trim().orEmpty()
            val pwd = b.editTextTextPassword2.text?.toString().orEmpty()

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                snack("Enter a valid email"); return@setOnClickListener
            }
            if (pwd.length < 8) {
                snack("Password must be at least 8 characters"); return@setOnClickListener
            }

            b.signinbtn.isEnabled = false
            viewLifecycleOwner.lifecycleScope.launch {
                val user = withContext(Dispatchers.IO) {
                    repo.login(email, pwd)   // returns User? (null if invalid)
                }
                if (user != null) {
                    snack("Welcome, ${user.name}!")
                    findNavController().navigate(R.id.homeFragment)
                    SessionManager(requireContext()).saveUser(user.id, user.name, user.email)

                } else {
                    snack("Invalid email or password")
                    b.signinbtn.isEnabled = true
                }
            }
        }
    }

    private fun snack(msg: String) =
        Snackbar.make(requireView(), msg, Snackbar.LENGTH_LONG).show()

    override fun onDestroyView() {
        _b = null
        super.onDestroyView()
    }
}
