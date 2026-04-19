package com.nimons360.app.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.nimons360.app.MyApplication
import com.nimons360.app.R
import com.nimons360.app.databinding.ActivityHomeBinding
import com.nimons360.app.ui.base.BaseActivity
import com.nimons360.app.ui.auth.LoginActivity
import com.nimons360.app.ui.base.BaseActivity
import com.nimons360.app.ui.families.CreateFamilyActivity
import com.nimons360.app.ui.families.FamiliesFragment
import com.nimons360.app.ui.home.HomeFragment
import com.nimons360.app.ui.map.MapFragment
import com.nimons360.app.ui.profile.ProfileActivity
import com.nimons360.app.ui.profile.ProfileViewModel
import com.nimons360.app.ui.profile.ProfileViewModelFactory
import com.nimons360.app.utils.NetworkResult

class HomeActivity : BaseActivity() {

    private lateinit var binding: ActivityHomeBinding
    private val profileViewModel: ProfileViewModel by viewModels {
        ProfileViewModelFactory(MyApplication.profileRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupBottomNavigation()
        observeProfile()
        
        profileViewModel.getProfile()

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
        
        binding.toolbar.title = "Nimonspedia360"

        binding.ivAvatar.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    private fun observeProfile() {
        profileViewModel.profile.observe(this) { result ->
            if (result is NetworkResult.Success) {
                val user = result.data?.data
                user?.let {
                    binding.ivAvatar.load("https://ui-avatars.com/api/?name=${it.fullName}&background=random") {
                        crossfade(true)
                        placeholder(android.R.drawable.ic_menu_gallery)
                    }
                }
            }
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            val fragment = when (item.itemId) {
                R.id.navigation_home -> {
                    binding.toolbar.visibility = View.VISIBLE
                    binding.toolbar.title = "Nimons360"
                    binding.fabAddFamily.show()
                    HomeFragment()
                }
                R.id.navigation_map -> {
                    binding.toolbar.visibility = View.GONE
                    binding.fabAddFamily.hide()
                    MapFragment()
                }
                R.id.navigation_families -> {
                    binding.toolbar.visibility = View.VISIBLE
                    binding.toolbar.title = "Manage Families"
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
