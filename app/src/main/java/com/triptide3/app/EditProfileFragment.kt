// app/src/main/java/com/triptide3/app/EditProfileFragment.kt
package com.triptide3.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.triptide3.app.data.SessionManager
import data.UserRepo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EditProfileFragment : Fragment() {

    // ⛳️ CHANGE THIS to your actual edit-profile layout id
    // e.g., R.layout.edit_profile  or  R.layout.editprofile
    private val LAYOUT_ID = R.layout.editprofile

    private lateinit var repo: UserRepo
    private lateinit var session: SessionManager

    // Views from your XML:
    private lateinit var editDisplayName: TextInputEditText // id: editdisplayname
    private lateinit var editPassword1: EditText            // id: editPassword1
    private lateinit var editPassword2: EditText            // id: editPassword2
    private lateinit var deleteAccBtn: Button               // id: deleteacc
    private lateinit var doneText: View                     // id: profileeditdone (TextView)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(LAYOUT_ID, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Bind views
        editDisplayName = view.findViewById(R.id.editdisplayname)
        editPassword1   = view.findViewById(R.id.editPassword1)
        editPassword2   = view.findViewById(R.id.editPassword2)
        deleteAccBtn    = view.findViewById(R.id.deleteacc)
        doneText        = view.findViewById(R.id.profileeditdone)

        repo = UserRepo(requireContext())
        session = SessionManager(requireContext())

        // Guard: must be logged in
        if (!session.isLoggedIn()) {
            findNavController().popBackStack()
            return
        }

        // Prefill name
        val userId = session.userId()
        viewLifecycleOwner.lifecycleScope.launch {
            val user = withContext(Dispatchers.IO) { repo.getUserById(userId) }
            if (user == null) {
                snack("User not found. Please sign in again.")
                session.clear()
                findNavController().popBackStack()
                return@launch
            }
            editDisplayName.setText(user.name)
        }

        // Save (Done): update name and/or password
        doneText.setOnClickListener {
            val newName   = editDisplayName.text?.toString()?.trim().orEmpty()
            val currentPw = editPassword1.text?.toString().orEmpty()
            val newPw     = editPassword2.text?.toString().orEmpty()

            setEnabled(false)
            viewLifecycleOwner.lifecycleScope.launch {
                var changed = false

                if (newName.isNotEmpty()) {
                    val ok = withContext(Dispatchers.IO) { repo.updateName(userId, newName) }
                    if (ok) changed = true
                }

                if (currentPw.isNotEmpty() || newPw.isNotEmpty()) {
                    if (currentPw.isEmpty() || newPw.isEmpty()) {
                        snack("Enter both current and new passwords")
                    } else if (newPw.length < 8) {
                        snack("New password must be at least 8 characters")
                    } else {
                        val ok = withContext(Dispatchers.IO) {
                            repo.changePassword(userId, currentPw, newPw)
                        }
                        if (ok) {
                            changed = true
                            editPassword1.setText("")
                            editPassword2.setText("")
                            snack("Password updated")
                        } else {
                            snack("Current password is incorrect")
                        }
                    }
                }

                if (changed) snack("Profile updated")
                setEnabled(true)
            }
        }

        // DELETE (no popup): delete immediately and go back
        deleteAccBtn.setOnClickListener {
            setEnabled(false)
            viewLifecycleOwner.lifecycleScope.launch {
                val ok = withContext(Dispatchers.IO) { repo.deleteUser(session.userId()) }
                if (ok) {
                    session.clear()
                    snack("Account deleted")
                    findNavController().popBackStack() // back to previous screen
                } else {
                    snack("Failed to delete account")
                    setEnabled(true)
                }
            }
        }
    }

    private fun setEnabled(enabled: Boolean) {
        deleteAccBtn.isEnabled = enabled
        doneText.isEnabled = enabled
    }

    private fun snack(msg: String) =
        Snackbar.make(requireView(), msg, Snackbar.LENGTH_LONG).show()
}
