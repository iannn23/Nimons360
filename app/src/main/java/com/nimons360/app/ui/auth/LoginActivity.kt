package com.nimons360.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.nimons360.app.R
import com.nimons360.app.data.remote.retrofit.RetrofitClient
import com.nimons360.app.data.repository.AuthRepository
import com.nimons360.app.ui.base.BaseActivity
import com.nimons360.app.ui.home.HomeActivity
import com.nimons360.app.utils.NetworkResult
import com.nimons360.app.utils.SessionManager

class LoginActivity : BaseActivity() {

    private lateinit var viewModel: LoginViewModel
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        sessionManager = SessionManager(this)
        if (sessionManager.getToken() != null) {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
            return
        }
        
        setContentView(R.layout.activity_login)

        val api = RetrofitClient.api
        val repo = AuthRepository(api)

        viewModel = LoginViewModel(repo)

        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val emailInput = findViewById<EditText>(R.id.etEmail)
        val passwordInput = findViewById<EditText>(R.id.etPassword)

        btnLogin.setOnClickListener {
            if (!isNetworkAvailable()) return@setOnClickListener

            val email = emailInput.text.toString()
            val password = passwordInput.text.toString()

            viewModel.login(email, password)
        }

        viewModel.loginState.observe(this) { result ->
            when (result) {
                is NetworkResult.Loading<*> -> {
                    Toast.makeText(this, "Loading...", Toast.LENGTH_SHORT).show()
                }

                is NetworkResult.Success -> {
                    val token = result.data.token
                    sessionManager.saveToken(token)

                    Toast.makeText(this, "Login success", Toast.LENGTH_SHORT).show()

                    startActivity(Intent(this, HomeActivity::class.java))
                    finish()
                }

                is NetworkResult.Error -> {
                    if (result.message != "OFFLINE_SILENT") {
                        Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}