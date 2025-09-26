// app/src/main/java/com/triptide3/app/ui/splash/SplashFragment.kt
package com.triptide3.app

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.triptide3.app.databinding.SplashBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashFragment : Fragment(R.layout.splash) {
    private var _b: SplashBinding? = null
    private val b get() = _b!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _b = SplashBinding.bind(view)

        // Delay tied to the Fragment's lifecycle (won't run after it's destroyed)
        viewLifecycleOwner.lifecycleScope.launch {
            delay(1200)
            val nav = findNavController()
            // Only navigate if we are still on the splash destination
            if (nav.currentDestination?.id == R.id.splashFragment) {
                nav.navigate(R.id.onboard1Fragment)
            }
        }
    }

    override fun onDestroyView() {
        _b = null
        super.onDestroyView()
    }
}
