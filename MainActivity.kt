package com.example.mobileplaner

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.fragment.NavHostFragment
import com.example.mobileplaner.database.ProfilePrefs
import com.example.mobileplaner.databinding.ActivityMainBinding
import com.example.mobileplaner.view.FirstFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var navHostFragment: NavHostFragment

    // Aynı listener'ı tekrar tekrar eklememek için referansını tutuyoruz
    private var pendingAddDialogListener: NavController.OnDestinationChangedListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        val profilePrefs = ProfilePrefs(this)
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(profilePrefs.getThemeMode())

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        navHostFragment = supportFragmentManager.findFragmentById(R.id.fragmentContainer) as NavHostFragment
        navController = navHostFragment.navController

        navController.addOnDestinationChangedListener { _, destination, _ ->
            if (destination.id == R.id.loginFragment || destination.id == R.id.kayitFragment) {
                binding.bottomNav.visibility = android.view.View.GONE
            } else {
                binding.bottomNav.visibility = android.view.View.VISIBLE
            }
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    if (!isCurrentDestination(R.id.FirstFragment)) {
                        navController.navigate(R.id.FirstFragment)
                    } else {
                        getFirstFragment()?.scrollToToday()
                    }
                    true
                }
                R.id.nav_add -> {
                    if (!isCurrentDestination(R.id.FirstFragment)) {
                        navigateToFirstFragmentThenShowAddDialog()
                    } else {
                        getFirstFragment()?.showAddTaskDialog()
                    }
                    false
                }
                R.id.SecondFragment -> {
                    if (!isCurrentDestination(R.id.SecondFragment)) {
                        navController.navigate(R.id.SecondFragment)
                    }
                    true
                }
                else -> false
            }
        }
    }

    private fun isCurrentDestination(destId: Int): Boolean =
        navController.currentDestination?.id == destId

    private fun getFirstFragment(): FirstFragment? =
        navHostFragment.childFragmentManager.primaryNavigationFragment as? FirstFragment

    private fun navigateToFirstFragmentThenShowAddDialog() {
        // Önceden eklenmiş bekleyen bir listener varsa temizle (leak önlemi)
        pendingAddDialogListener?.let { navController.removeOnDestinationChangedListener(it) }

        val listener = object : NavController.OnDestinationChangedListener {
            override fun onDestinationChanged(
                controller: NavController,
                destination: NavDestination,
                arguments: Bundle?
            ) {
                if (destination.id == R.id.FirstFragment) {
                    getFirstFragment()?.showAddTaskDialog()
                    controller.removeOnDestinationChangedListener(this)
                    pendingAddDialogListener = null
                }
            }
        }
        pendingAddDialogListener = listener
        navController.addOnDestinationChangedListener(listener)
        navController.navigate(R.id.FirstFragment)
    }

    override fun onDestroy() {
        pendingAddDialogListener?.let { navController.removeOnDestinationChangedListener(it) }
        super.onDestroy()
    }
}