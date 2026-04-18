package com.example.ms1_k03_pet.ui.profile

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.ms1_k03_pet.data.api.RetrofitClient
import com.example.ms1_k03_pet.databinding.ActivityProfileBinding
import com.example.ms1_k03_pet.ui.auth.LoginActivity
import com.example.ms1_k03_pet.utils.TokenManager
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tokenManager = TokenManager(this)

        binding.toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material)
        binding.toolbar.setNavigationOnClickListener { finish() }

        fetchUserProfile()
        setupListeners()
    }

    private fun fetchUserProfile() {
        lifecycleScope.launch {
            val token = tokenManager.getToken()
            if (token == null) {
                redirectToLogin()
                return@launch
            }

            try {
                val response = RetrofitClient.instance.getProfile("Bearer $token")

                if (response.isSuccessful) {
                    val user = response.body()?.data
                    user?.let {
                        binding.tvFullName.text = it.fullName
                        binding.tvEmail.text = it.email
                        binding.tvAvatarInitial.text = it.fullName.take(1).uppercase()
                    }
                } else if (response.code() == 401) {
                    redirectToLogin()
                } else {
                    Toast.makeText(this@ProfileActivity, "Gagal mengambil data", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ProfileActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupListeners() {
        binding.btnLogout.setOnClickListener {
            lifecycleScope.launch {
                tokenManager.clearToken()
                redirectToLogin()
            }
        }

        binding.btnEditName.setOnClickListener {
            Toast.makeText(this, "Fitur edit nama akan datang!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun redirectToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}