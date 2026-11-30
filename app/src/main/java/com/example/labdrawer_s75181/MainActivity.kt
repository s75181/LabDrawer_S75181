package com.example.labdrawer_s75181

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.core.view.GravityCompat
import com.example.labdrawer_s75181.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var toggle: ActionBarDrawerToggle
    private var currentTitle = "Home"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Set toolbar
        setSupportActionBar(binding.toolbar)

        // 2. Connect hamburger icon to drawer
        toggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            binding.toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )

        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        // 3. Handle drawer menu clicks
        binding.navView.setNavigationItemSelectedListener { item ->

            when (item.itemId) {
                R.id.nav_home -> showPage("Home")
                R.id.nav_profile -> showPage("Profile")
                R.id.nav_about -> showPage("About")
                R.id.nav_settings -> showPage("Settings")
                R.id.nav_logout -> {
                    AlertDialog.Builder(this)
                        .setTitle("Logout")
                        .setMessage("Are you sure you want to logout?")
                        .setPositiveButton("Yes") { _, _ ->
                            finish()
                        }
                        .setNegativeButton("No", null)
                        .show()

                    return@setNavigationItemSelectedListener false
                }
            }

            binding.drawerLayout.closeDrawer(GravityCompat.START)

            true
        }

        // 4. Show Home or restore title after rotation
        if (savedInstanceState == null) {

            showPage("Home")
            binding.navView.setCheckedItem(R.id.nav_home)

        } else {

            currentTitle = savedInstanceState.getString("TITLE") ?: "Home"
            supportActionBar?.title = currentTitle
        }

        // 5. Handle Back button
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {

                override fun handleOnBackPressed() {

                    if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {

                        binding.drawerLayout.closeDrawer(GravityCompat.START)

                    } else {

                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        )
    }

    // Display selected page
    private fun showPage(title: String) {

        currentTitle = title
        supportActionBar?.title = title

        supportFragmentManager.beginTransaction()
            .replace(
                R.id.fragmentContainer,
                PageFragment.newInstance(title)
            )
            .commit()
    }

    // Save current page when screen rotates
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)

        outState.putString("TITLE", currentTitle)
    }
}
