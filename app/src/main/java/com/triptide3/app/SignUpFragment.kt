// app/src/main/java/com/triptide3/app/ui/auth/SignUpFragment.kt
package com.triptide3.app

import android.os.Bundle
import android.util.Patterns
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.triptide3.app.databinding.SignupBinding
import androidx.navigation.fragment.findNavController
import data.UserRepo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Uses layout: res/layout/signup.xml
 * Requires: viewBinding enabled and UserRepo (SQLite).
 */
class SignUpFragment : Fragment(R.layout.signup) {

    private var _b: SignupBinding? = null
    private val b get() = _b!!
    private lateinit var repo: UserRepo

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _b = SignupBinding.bind(view)
        repo = UserRepo(requireContext())

        // "Sign in" link
        b.signinsmall.setOnClickListener {
            findNavController().navigate(R.id.signInFragment)
        }

        // Primary button (Sign Up)
        b.signupbtn.setOnClickListener {
            val name = b.regname.text?.toString()?.trim().orEmpty()
            val email = b.editsignupEmail.text?.toString()?.trim().orEmpty()
            val pwd = b.editTextTextPassword2.text?.toString().orEmpty()

            // Basic validation
            when {
                name.isEmpty() -> { snack("Please enter your name"); return@setOnClickListener }
                !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                    snack("Please enter a valid email"); return@setOnClickListener
                }
                pwd.length < 8 -> { snack("Password must be at least 8 characters"); return@setOnClickListener }
            }

            // Disable to avoid double taps
            b.signupbtn.isEnabled = false

            viewLifecycleOwner.lifecycleScope.launch {
                val rowId = withContext(Dispatchers.IO) {
                    repo.createUser(name, email, pwd) // returns >0 on success, -1 on failure
                }

                if (rowId > 0L) {
                    snack("Account created!")
                    // Navigate to Home (adjust destination id to yours)
                    findNavController().navigate(R.id.homeFragment)
                } else {
                    // Either email exists or input invalid (repo enforces unique email)
                    snack("Sign up failed (email may already exist or input invalid).")
                    b.signupbtn.isEnabled = true
                }
            }
        }
    }

    private fun snack(msg: String) {
        Snackbar.make(requireView(), msg, Snackbar.LENGTH_LONG).show()
    }

    override fun onDestroyView() {
        _b = null
        super.onDestroyView()
    }
}
