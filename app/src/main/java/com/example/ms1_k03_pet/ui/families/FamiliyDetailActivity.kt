package com.example.ms1_k03_pet.ui.families

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.ms1_k03_pet.data.model.Family
import com.example.ms1_k03_pet.data.model.FamilyMember
import com.example.ms1_k03_pet.databinding.ActivityFamilyDetailBinding
import com.example.ms1_k03_pet.databinding.ItemMemberBinding
import com.example.ms1_k03_pet.utils.TokenManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class FamilyDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFamilyDetailBinding
    private val viewModel: FamiliesViewModel by viewModels()
    private lateinit var tokenManager: TokenManager

    private var familyId: Int = -1
    private var currentFamily: Family? = null
    private var currentUserEmail: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFamilyDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tokenManager = TokenManager(this)
        familyId = intent.getIntExtra("FAMILY_ID", -1)

        // Setup toolbar back button
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        setupRecyclerView()
        loadDetail()
        observeData()
    }

    private fun setupRecyclerView() {
        binding.rvMembers.layoutManager = LinearLayoutManager(this)
    }

    private fun loadDetail() {
        if (familyId == -1) return
        lifecycleScope.launch {
            val token = tokenManager.getBearerToken()
            viewModel.loadFamilyDetail(token, familyId)
        }
    }

    private fun observeData() {
        viewModel.familyDetail.observe(this) { family ->
            family?.let { renderDetail(it) }
        }

        viewModel.isLoading.observe(this) { loading ->
            // Bisa tambah ProgressBar di layout jika diinginkan
        }

        viewModel.actionResult.observe(this) { msg ->
            msg?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                viewModel.clearActionResult()
                // Refresh setelah join/leave
                loadDetail()
            }
        }

        viewModel.error.observe(this) { err ->
            err?.let { Toast.makeText(this, it, Toast.LENGTH_SHORT).show() }
        }
    }

    private fun renderDetail(family: Family) {
        currentFamily = family
        supportActionBar?.title = family.name

        // Load icon
        binding.ivFamilyIcon.load(family.iconUrl) {
            crossfade(true)
            placeholder(android.R.drawable.ic_menu_gallery)
        }

        binding.tvFamilyName.text = family.name
        val memberCount = family.members?.size ?: 0
        binding.tvMemberCount.text = "$memberCount members"

        val isMember = family.isMember == true

        if (isMember) {
            // Tampil family code
            binding.layoutFamilyCode.visibility = View.VISIBLE
            binding.tvFamilyCode.text = family.familyCode ?: "-"
            binding.tvNotMember.visibility = View.GONE

            // Tombol copy code
            binding.btnCopyCode.setOnClickListener {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("Family Code", family.familyCode)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(this, "Kode disalin!", Toast.LENGTH_SHORT).show()
            }

            // Tombol Leave
            binding.btnJoinLeave.text = "Leave Family"
            binding.btnJoinLeave.backgroundTintList =
                android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#F44336"))
            binding.btnJoinLeave.setOnClickListener { showLeaveDialog(family) }

        } else {
            // Belum member
            binding.layoutFamilyCode.visibility = View.GONE
            binding.tvNotMember.visibility = View.VISIBLE

            // Tombol Join
            binding.btnJoinLeave.text = "Join Family"
            binding.btnJoinLeave.backgroundTintList =
                android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#1565C0"))
            binding.btnJoinLeave.setOnClickListener { showJoinDialog(family) }
        }

        // Render member list
        val members = family.members ?: emptyList()
        binding.rvMembers.adapter = MemberAdapter(members, currentUserEmail, isMember)
    }

    // --- Dialog JOIN ---
    private fun showJoinDialog(family: Family) {
        val dialogView = layoutInflater.inflate(android.R.layout.simple_list_item_1, null)
        val input = TextInputEditText(this).apply {
            hint = "Family Code (6 karakter)"
            maxLines = 1
            setPadding(48, 32, 48, 32)
        }

        MaterialAlertDialogBuilder(this)
            .setTitle("Join Family")
            .setIcon(android.R.drawable.ic_menu_add)
            .setMessage("Masukkan kode family untuk bergabung ke ${family.name}")
            .setView(input)
            .setPositiveButton("Join") { _, _ ->
                val code = input.text.toString().trim()
                if (code.length != 6) {
                    Toast.makeText(this, "Kode harus 6 karakter", Toast.LENGTH_SHORT).show()
                } else {
                    lifecycleScope.launch {
                        val token = tokenManager.getBearerToken()
                        viewModel.joinFamily(token, family.id, code)
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // --- Dialog LEAVE ---
    private fun showLeaveDialog(family: Family) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Leave Family")
            .setIcon(android.R.drawable.ic_menu_close_clear_cancel)
            .setMessage("Apakah kamu yakin ingin keluar dari ${family.name}?")
            .setPositiveButton("Leave") { _, _ ->
                lifecycleScope.launch {
                    val token = tokenManager.getBearerToken()
                    viewModel.leaveFamily(token, family.id)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // --- Inner Adapter untuk member list ---
    inner class MemberAdapter(
        private val members: List<FamilyMember>,
        private val currentEmail: String,
        private val isMember: Boolean
    ) : RecyclerView.Adapter<MemberAdapter.MemberViewHolder>() {

        inner class MemberViewHolder(val binding: ItemMemberBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MemberViewHolder {
            val b = ItemMemberBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return MemberViewHolder(b)
        }

        override fun onBindViewHolder(holder: MemberViewHolder, position: Int) {
            val member = members[position]
            with(holder.binding) {
                tvMemberName.text = member.fullName
                tvMemberEmail.text = member.email

                // Inisial avatar
                val initial = member.fullName.firstOrNull()?.uppercase() ?: "?"
                tvAvatar.text = initial

                // Warna avatar random berdasarkan posisi
                val colors = listOf("#1565C0", "#E53935", "#2E7D32", "#F57F17", "#6A1B9A")
                tvAvatar.setBackgroundColor(
                    android.graphics.Color.parseColor(colors[position % colors.size])
                )

                // Badge "You"
                if (member.email == currentEmail) {
                    tvYouBadge.visibility = View.VISIBLE
                } else {
                    tvYouBadge.visibility = View.GONE
                }

                // Blur kalau bukan member
                if (!isMember) {
                    tvMemberName.text = "••••••••••"
                    tvMemberEmail.text = "••••@••••.com"
                }
            }
        }

        override fun getItemCount() = members.size
    }
}