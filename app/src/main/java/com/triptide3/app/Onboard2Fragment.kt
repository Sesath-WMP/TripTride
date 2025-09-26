// ui/onboard/Onboard2Fragment.kt
package com.triptide3.app

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.triptide3.app.databinding.Onboard2Binding

class Onboard2Fragment : Fragment() {
    private var _b: Onboard2Binding? = null
    private val b get() = _b!!
    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?) =
        Onboard2Binding.inflate(i, c, false).also { _b = it }.root
    override fun onViewCreated(v: View, s: Bundle?) {
        b.nectbtn.setOnClickListener { findNavController().navigate(R.id.onboard3Fragment) }
        b.skiptxt.setOnClickListener { findNavController().navigate(R.id.signInFragment) }
    }
    override fun onDestroyView() { _b = null; super.onDestroyView() }
}
