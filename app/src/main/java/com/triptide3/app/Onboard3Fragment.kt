// ui/onboard/Onboard3Fragment.kt
package com.triptide3.app

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.triptide3.app.databinding.Onboard3Binding

class Onboard3Fragment : Fragment() {
    private var _b: Onboard3Binding? = null
    private val b get() = _b!!
    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?) =
        Onboard3Binding.inflate(i, c, false).also { _b = it }.root
    override fun onViewCreated(v: View, s: Bundle?) {
        b.nectbtn.setOnClickListener { findNavController().navigate(R.id.signInFragment) }
        b.skiptxt.setOnClickListener { findNavController().navigate(R.id.signInFragment) }
    }
    override fun onDestroyView() { _b = null; super.onDestroyView() }
}
