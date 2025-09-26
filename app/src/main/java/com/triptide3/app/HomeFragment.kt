// ui/home/HomeFragment.kt
package com.triptide3.app

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.triptide3.app.databinding.HomeBinding


class HomeFragment : Fragment() {
    private var _b: HomeBinding? = null
    private val b get() = _b!!
    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?) =
        HomeBinding.inflate(i, c, false).also { _b = it }.root
    override fun onViewCreated(v: View, s: Bundle?) {
        b.homeprofileicon.setOnClickListener { findNavController().navigate(R.id.profileFragment) }
        b.imageView11.setOnClickListener { findNavController().navigate(R.id.profileFragment) }
    }
    override fun onDestroyView() { _b = null; super.onDestroyView() }
}
