package com.nimons360.app.ui.home

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.nimons360.app.MyApplication
import com.nimons360.app.R
import com.nimons360.app.databinding.ActivityHomeBinding
import com.nimons360.app.ui.auth.LoginActivity
import com.nimons360.app.ui.families.CreateFamilyActivity
import com.nimons360.app.ui.families.FamiliesFragment
import com.nimons360.app.ui.home.HomeFragment
import com.nimons360.app.ui.map.MapFragment
import com.nimons360.app.ui.profile.ProfileActivity

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupBottomNavigation()
// ... sisanya tetap sama

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.container, HomeFragment())
                .commit()
        }

        binding.fabAddFamily.setOnClickListener {
            startActivity(Intent(this, CreateFamilyActivity::class.java))
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        
        binding.toolbar.title = "Home"

        binding.ivAvatar.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            val fragment = when (item.itemId) {
                R.id.navigation_home -> {
                    binding.toolbar.title = "Home"
                    binding.fabAddFamily.show()
                    HomeFragment()
                }
                R.id.navigation_map -> {
                    binding.toolbar.title = "Map"
                    binding.fabAddFamily.hide()
                    MapFragment()
                }
                R.id.navigation_families -> {
                    binding.toolbar.title = "Families"
                    binding.fabAddFamily.show()
                    FamiliesFragment()
                }
                else -> null
            }

            fragment?.let {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.container, it)
                    .commit()
                true
            } ?: false
        }
    }

    private fun logout() {
        MyApplication.sessionManager.clearSession()
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}
