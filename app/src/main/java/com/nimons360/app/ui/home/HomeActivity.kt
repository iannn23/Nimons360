package com.nimons360.app.ui.home

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.nimons360.app.MyApplication
import com.nimons360.app.R
import com.nimons360.app.databinding.ActivityHomeBinding
import com.nimons360.app.ui.auth.LoginActivity

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupBottomNavigation()

        binding.fabAddFamily.setOnClickListener {
            Toast.makeText(this, "Create Family Clicked", Toast.LENGTH_SHORT).show()
            // TODO: Start CreateFamilyActivity
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        
        binding.toolbar.title = "Home"

        binding.ivAvatar.setOnClickListener {
            Toast.makeText(this, "Profile Clicked", Toast.LENGTH_SHORT).show()
            // TODO: Start ProfileActivity
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    binding.toolbar.title = "Home"
                    true
                }
                R.id.navigation_map -> {
                    binding.toolbar.title = "Map"
                    true
                }
                R.id.navigation_families -> {
                    binding.toolbar.title = "Families"
                    true
                }
                else -> false
            }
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
