package com.nimons360.app.ui.families

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.nimons360.app.MyApplication
import com.nimons360.app.data.repository.FamilyRepository
import com.nimons360.app.ui.base.BaseActivity
import com.nimons360.app.databinding.ActivityFamilyDetailBinding
import com.nimons360.app.databinding.DialogJoinFamilyBinding
import com.nimons360.app.utils.NetworkResult

class FamilyDetailActivity : BaseActivity() {
    private lateinit var binding: ActivityFamilyDetailBinding
    private val viewModel: FamilyViewModel by viewModels {
        FamilyViewModelFactory(MyApplication.familyRepository)
    }
    private lateinit var memberAdapter: MemberAdapter
    private var currentFamilyId: Int = -1

    private var familyName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFamilyDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        currentFamilyId = intent.getIntExtra(EXTRA_FAMILY_ID, -1)
        
        setupToolbar()
        setupRecyclerView()
        observeViewModel()

        viewModel.getFamilyDetail(currentFamilyId)
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    private fun setupRecyclerView() {
        memberAdapter = MemberAdapter()
        binding.rvMembers.apply {
            layoutManager = LinearLayoutManager(this@FamilyDetailActivity)
            adapter = memberAdapter
        }
    }

    private fun observeViewModel() {
        viewModel.familyDetail.observe(this) { result ->
            when (result) {
                is NetworkResult.Success -> {
                    val family = result.data!!
                    familyName = family.name
                    binding.tvFamilyName.text = family.name
                    binding.ivFamilyIcon.load(family.iconUrl)
                    
                    if (family.isMember == true) {
                        binding.llFamilyCode.visibility = View.VISIBLE
                        binding.tvFamilyCode.text = family.familyCode
                        binding.btnAction.text = "Leave Family"
                        binding.btnCopyCode.setOnClickListener {
                            copyToClipboard(family.familyCode ?: "")
                        }
                    } else {
                        binding.llFamilyCode.visibility = View.GONE
                        binding.btnAction.text = "Join Family"
                    }

                    family.members?.let { memberAdapter.submitList(it) }
                    
                    binding.btnAction.setOnClickListener {
                        if (family.isMember == true) {
                            showLeaveConfirmation()
                        } else {
                            showJoinDialog()
                        }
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

        viewModel.joinResult.observe(this) { result ->
            if (result is NetworkResult.Success) {
                Toast.makeText(this, "Successfully joined", Toast.LENGTH_SHORT).show()
                viewModel.getFamilyDetail(currentFamilyId)
            } else if (result is NetworkResult.Error) {
                if (result.message != "OFFLINE_SILENT") {
                    val errorMessage = if (result.message?.contains("403") == true) {
                        "Gagal bergabung: Kode salah atau anggota keluarga sudah penuh."
                    } else {
                        result.message ?: "Terjadi kesalahan saat bergabung."
                    }
                    Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
                }
            }
        }

        viewModel.leaveResult.observe(this) { result ->
            if (result is NetworkResult.Success) {
                Toast.makeText(this, "Successfully left", Toast.LENGTH_SHORT).show()
                finish()
            } else if (result is NetworkResult.Error) {
                if (result.message != "OFFLINE_SILENT") {
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Family Code", text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(this, "Code copied to clipboard", Toast.LENGTH_SHORT).show()
    }

    private fun showJoinDialog() {
        val dialogBinding = DialogJoinFamilyBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .create()

        dialogBinding.btnJoin.setOnClickListener {
            val code = dialogBinding.etFamilyCode.text.toString()
            if (code.length == 6) {
                viewModel.joinFamily(currentFamilyId, code)
                dialog.dismiss()
            } else {
                Toast.makeText(this, "Code must be 6 characters", Toast.LENGTH_SHORT).show()
            }
        }
        dialog.show()
    }

    private fun showLeaveConfirmation() {
        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Leave Family")
            .setMessage("Are you sure you want to leave $familyName?")
            .setPositiveButton("Leave") { _, _ ->
                viewModel.leaveFamily(currentFamilyId)
            }
            .setNegativeButton("Cancel", null)
            .create()

        dialog.show()

        // Set Leave button color to red
        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
            ?.setTextColor(android.graphics.Color.RED)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    companion object {
        const val EXTRA_FAMILY_ID = "extra_family_id"
    }
}
