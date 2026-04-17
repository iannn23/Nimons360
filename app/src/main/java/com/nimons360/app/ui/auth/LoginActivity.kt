package com.nimons360.app.ui.auth

import AuthRepository
import SessionManager
import com.nimons360.app.data.remote.retrofit.RetrofitClient

class LoginActivity : AppCompatActivity() {

    private lateinit var viewModel: LoginViewModel
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        sessionManager = SessionManager(this)

        val api = RetrofitClient.apiService
        val repo = AuthRepository(api)

        viewModel = LoginViewModel(repo)

        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val emailInput = findViewById<EditText>(R.id.etEmail)
        val passwordInput = findViewById<EditText>(R.id.etPassword)

        btnLogin.setOnClickListener {
            val email = emailInput.text.toString()
            val password = passwordInput.text.toString()

            viewModel.login(email, password)
        }

        viewModel.loginState.observe(this) { result ->
            when (result) {
                is NetworkResult.Loading -> {
                    Toast.makeText(this, "Loading...", Toast.LENGTH_SHORT).show()
                }

                is NetworkResult.Success -> {
                    val token = result.data.data.token
                    sessionManager.saveToken(token)

                    Toast.makeText(this, "Login success", Toast.LENGTH_SHORT).show()

                    startActivity(Intent(this, HomeActivity::class.java))
                    finish()
                }

                is NetworkResult.Error -> {
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}