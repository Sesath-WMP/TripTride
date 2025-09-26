// app/src/main/java/com/triptide3/app/MainActivity.kt
package com.triptide3.app

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.navigation.createGraph
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.fragment
import androidx.navigation.navOptions
import com.triptide3.app.databinding.ActivityMainBinding

// Fragment classes
import com.triptide3.app.SplashFragment
import com.triptide3.app.Onboard1Fragment
import com.triptide3.app.Onboard2Fragment
import com.triptide3.app.Onboard3Fragment
import com.triptide3.app.SignInFragment
import com.triptide3.app.SignUpFragment
import com.triptide3.app.HomeFragment
import com.triptide3.app.ProfileFragment
import com.triptide3.app.EditProfileFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // Screens that should show the bottom bar
    private val showBottomOn = setOf(
        R.id.homeFragment,
        R.id.profileFragment
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Build nav graph in code
        val navHost = supportFragmentManager.findFragmentById(R.id.nav_host) as NavHostFragment
        val nav = navHost.navController
        nav.graph = nav.createGraph(startDestination = R.id.splashFragment) {
            fragment<SplashFragment>(R.id.splashFragment)
            fragment<Onboard1Fragment>(R.id.onboard1Fragment)
            fragment<Onboard2Fragment>(R.id.onboard2Fragment)
            fragment<Onboard3Fragment>(R.id.onboard3Fragment)
            fragment<SignInFragment>(R.id.signInFragment)
            fragment<SignUpFragment>(R.id.signUpFragment)
            fragment<HomeFragment>(R.id.homeFragment)
            fragment<ProfileFragment>(R.id.profileFragment)
            fragment<EditProfileFragment>(R.id.editProfileFragment)
        }

        // Grab your custom navbar root (inner layout id in navbar_bottom.xml is navbarlayout)
        val barRoot: View = findViewById(R.id.navbarlayout)

        val homeIcon: ImageView = barRoot.findViewById(R.id.homeicon)
        val searchIcon: ImageView = barRoot.findViewById(R.id.searchicon)
        val calendarIcon: ImageView = barRoot.findViewById(R.id.calendaricon)
        val chatIcon: ImageView = barRoot.findViewById(R.id.chaticon)
        val userIcon: ImageView = barRoot.findViewById(R.id.usericon)

        val singleTop = navOptions { launchSingleTop = true }

        homeIcon.setOnClickListener {
            if (nav.currentDestination?.id != R.id.homeFragment) {
                nav.navigate(R.id.homeFragment, null, singleTop)
            }
        }
        userIcon.setOnClickListener {
            if (nav.currentDestination?.id != R.id.profileFragment) {
                nav.navigate(R.id.profileFragment, null, singleTop)
            }
        }
        searchIcon.setOnClickListener { toast("Search – coming soon") }
        calendarIcon.setOnClickListener { toast("Planner – coming soon") }
        chatIcon.setOnClickListener { toast("Chat – coming soon") }

        nav.addOnDestinationChangedListener { _, dest, _ ->
            // Show/hide bar
            barRoot.isVisible = dest.id in showBottomOn

            // Simple selection state
            listOf(homeIcon, searchIcon, calendarIcon, chatIcon, userIcon)
                .forEach { it.imageAlpha = 128 }
            when (dest.id) {
                R.id.homeFragment -> homeIcon.imageAlpha = 255
                R.id.profileFragment -> userIcon.imageAlpha = 255
            }
        }
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
