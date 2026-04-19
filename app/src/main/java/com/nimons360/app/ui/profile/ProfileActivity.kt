package com.nimons360.app.ui.profile

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.nimons360.app.data.remote.retrofit.RetrofitClient
import com.nimons360.app.data.repository.ProfileRepository
import com.nimons360.app.databinding.ActivityProfileBinding
import com.nimons360.app.databinding.BottomSheetEditNameBinding
import com.nimons360.app.ui.auth.LoginActivity
import com.nimons360.app.utils.NetworkResult
import com.nimons360.app.utils.SessionManager
import androidx.appcompat.app.AlertDialog

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private val viewModel: ProfileViewModel by viewModels {
        ProfileViewModelFactory(ProfileRepository(RetrofitClient.api))
    }
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sessionManager = SessionManager(this)

        setupToolbar()
        observeViewModel()
        setupListeners()

        viewModel.getProfile()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    private fun observeViewModel() {
        viewModel.profile.observe(this) { result ->
            when (result) {
                is NetworkResult.Success -> {
                    val user = result.data?.data
                    user?.let {
                        binding.tvFullName.text = it.fullName
                        binding.tvEmail.text = it.email
                        binding.tvAvatarInitial.text = it.fullName.firstOrNull()?.uppercase() ?: "U"
                    }
                }
                is NetworkResult.Error -> {
                    if (result.message != "OFFLINE_SILENT") {
                        Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                    }
                }
                else -> {}
            }
        }

        viewModel.updateResult.observe(this) { result ->
            when (result) {
                is NetworkResult.Success -> {
                    Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show()
                    viewModel.getProfile()
                }
                is NetworkResult.Error -> {
                    if (result.message != "OFFLINE_SILENT") {
                        Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                    }
                }
                else -> {}
            }
        }
    }

    private fun setupListeners() {
        binding.btnLogout.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Konfirmasi Sign Out")
                .setMessage("Apakah Anda yakin ingin keluar dari akun ini?")
                .setPositiveButton("Ya, Keluar") { dialog, _ ->
                    sessionManager.clearSession()
                    val intent = Intent(this, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                    dialog.dismiss()
                }
                .setNegativeButton("Batal") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }

        binding.btnEditName.setOnClickListener {
            showEditNameBottomSheet()
        }
    }

    private fun showEditNameBottomSheet() {
        val dialog = BottomSheetDialog(this)
        val bottomSheetBinding = BottomSheetEditNameBinding.inflate(layoutInflater)
        dialog.setContentView(bottomSheetBinding.root)

        bottomSheetBinding.etNewName.setText(binding.tvFullName.text)

        bottomSheetBinding.btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        bottomSheetBinding.btnSave.setOnClickListener {
            val newName = bottomSheetBinding.etNewName.text.toString()
            if (newName.isNotBlank()) {
                viewModel.updateProfile(newName)
                dialog.dismiss()
            } else {
                Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }
}
