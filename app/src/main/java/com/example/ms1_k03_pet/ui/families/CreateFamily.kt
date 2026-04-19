package com.example.ms1_k03_pet.ui.families

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.ms1_k03_pet.data.api.RetrofitClient
import com.example.ms1_k03_pet.data.local.AppDatabase
import com.example.ms1_k03_pet.data.repository.FamilyRepository
import com.example.ms1_k03_pet.databinding.ActivityCreateFamilyBinding
import com.example.ms1_k03_pet.utils.TokenManager
import kotlinx.coroutines.launch

class CreateFamilyActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateFamilyBinding
    private lateinit var tokenManager: TokenManager
    private lateinit var repository: FamilyRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateFamilyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tokenManager = TokenManager(this)

        val api = RetrofitClient.instance
        val dao = AppDatabase.getDatabase(this).pinnedFamilyDao()
        repository = FamilyRepository(api, dao)

        // Setup Toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.btnCreate.setOnClickListener {
            val name = binding.etFamilyName.text.toString().trim()
            // Jika ada fitur upload foto, masukkan linknya di sini. Sementara kita pakai default.
            val iconUrl = "https://ui-avatars.com/api/?name=${name}&background=random"

            if (name.isNotEmpty()) {
                submitCreateFamily(name, iconUrl)
            } else {
                Toast.makeText(this, "Nama keluarga tidak boleh kosong!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun submitCreateFamily(name: String, iconUrl: String) {
        lifecycleScope.launch {
            binding.progressBar.visibility = View.VISIBLE
            binding.btnCreate.isEnabled = false

            try {
                val token = tokenManager.getBearerToken()
                val response = repository.createFamily(token, name, iconUrl)

                if (response.isSuccessful) {
                    Toast.makeText(this@CreateFamilyActivity, "Keluarga berhasil dibuat!", Toast.LENGTH_SHORT).show()
                    finish() // Langsung kembali ke halaman sebelumnya
                } else {
                    Toast.makeText(this@CreateFamilyActivity, "Gagal membuat keluarga", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@CreateFamilyActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
                binding.btnCreate.isEnabled = true
            }
        }
    }
}