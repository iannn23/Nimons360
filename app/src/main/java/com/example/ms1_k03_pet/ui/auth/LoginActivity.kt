package com.example.ms1_k03_pet.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.ms1_k03_pet.databinding.ActivityLoginBinding
import kotlinx.coroutines.launch
import com.example.ms1_k03_pet.utils.TokenManager
import com.example.ms1_k03_pet.MainActivity

import android.view.animation.AnimationUtils
import android.graphics.drawable.AnimationDrawable
import com.example.ms1_k03_pet.R

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels()
    private lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val animationDrawable = binding.root.background as? AnimationDrawable
        animationDrawable?.let {
            it.setEnterFadeDuration(2000)
            it.setExitFadeDuration(4000)
            it.start()
        }

        tokenManager = TokenManager(this)

        // Cek jika sudah login
        lifecycleScope.launch {
            val token = tokenManager.getToken()
            if (token != null) {
                goToMain()
            }
        }

        setupObservers()
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnSignIn.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Email dan password harus diisi", Toast.LENGTH_SHORT).show()
                val shake = AnimationUtils.loadAnimation(this, R.anim.shake)
                binding.etEmail.startAnimation(shake)
                binding.etPassword.startAnimation(shake)
                return@setOnClickListener
            }

            viewModel.login(email, password, tokenManager)
        }
    }

    private fun setupObservers() {
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnSignIn.isEnabled = !isLoading
        }

        viewModel.loginResult.observe(this) { result ->
            result.fold(
                onSuccess = { goToMain() },
                onFailure = { e ->
                    Toast.makeText(this, e.message, Toast.LENGTH_SHORT).show()
                    val shake = AnimationUtils.loadAnimation(this, R.anim.shake)
                    binding.etEmail.startAnimation(shake)
                    binding.etPassword.startAnimation(shake)
                }
            )
        }
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}