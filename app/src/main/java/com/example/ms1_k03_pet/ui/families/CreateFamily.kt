package com.example.ms1_k03_pet.ui.families

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.ms1_k03_pet.databinding.ActivityCreateFamilyBinding
import com.example.ms1_k03_pet.utils.TokenManager
import kotlinx.coroutines.launch

class CreateFamilyActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateFamilyBinding
    private val viewModel: FamiliesViewModel by viewModels()
    private lateinit var tokenManager: TokenManager

    private val iconUrls = listOf(
        "https://mad.labpro.hmif.dev/assets/family_icon_1.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_2.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_3.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_4.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_5.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_6.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_7.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_8.png"
    )

    private var selectedIconUrl: String = iconUrls[0]

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateFamilyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tokenManager = TokenManager(this)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        setupIconGrid()
        setupNameCounter()
        setupCreateButton()
        observeData()

        // Load preview icon awal
        binding.ivSelectedIcon.load(selectedIconUrl)
    }

    private fun setupIconGrid() {
        val iconAdapter = IconAdapter(iconUrls, selectedIconUrl) { url ->
            selectedIconUrl = url
            binding.ivSelectedIcon.load(url) { crossfade(true) }
        }
        binding.rvIcons.layoutManager = GridLayoutManager(this, 5)
        binding.rvIcons.adapter = iconAdapter
    }

    private fun setupNameCounter() {
        binding.etFamilyName.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                binding.tvCharCount.text = "${s?.length ?: 0}/40"
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun setupCreateButton() {
        binding.btnCreate.setOnClickListener {
            val name = binding.etFamilyName.text.toString().trim()
            if (name.isEmpty()) {
                Toast.makeText(this, "Nama family tidak boleh kosong", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            lifecycleScope.launch {
                val token = tokenManager.getBearerToken()
                viewModel.createFamily(token, name, selectedIconUrl)
            }
        }
    }

    private fun observeData() {
        viewModel.createdFamily.observe(this) { family ->
            family?.let {
                Toast.makeText(this, "Family berhasil dibuat!", Toast.LENGTH_SHORT).show()
                // Langsung buka detail family yang baru dibuat
                val intent = Intent(this, FamilyDetailActivity::class.java)
                intent.putExtra("FAMILY_ID", it.id)
                intent.putExtra("FAMILY_NAME", it.name)
                startActivity(intent)
                finish()
                viewModel.clearCreatedFamily()
            }
        }

        viewModel.isLoading.observe(this) { loading ->
            binding.btnCreate.isEnabled = !loading
            binding.btnCreate.text = if (loading) "Creating..." else "Create Family"
        }

        viewModel.error.observe(this) { err ->
            err?.let { Toast.makeText(this, it, Toast.LENGTH_SHORT).show() }
        }
    }

    // Adapter untuk grid icon
    inner class IconAdapter(
        private val icons: List<String>,
        private var selected: String,
        private val onSelect: (String) -> Unit
    ) : RecyclerView.Adapter<IconAdapter.IconViewHolder>() {

        inner class IconViewHolder(val imageView: ImageView) : RecyclerView.ViewHolder(imageView)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IconViewHolder {
            val iv = ImageView(parent.context).apply {
                layoutParams = ViewGroup.MarginLayoutParams(120, 120).apply {
                    setMargins(8, 8, 8, 8)
                }
                scaleType = ImageView.ScaleType.CENTER_CROP
                setPadding(4, 4, 4, 4)
            }
            return IconViewHolder(iv)
        }

        override fun onBindViewHolder(holder: IconViewHolder, position: Int) {
            val url = icons[position]
            holder.imageView.load(url) { crossfade(true) }

            // Border jika terpilih
            if (url == selected) {
                holder.imageView.setBackgroundColor(
                    android.graphics.Color.parseColor("#1565C0")
                )
            } else {
                holder.imageView.setBackgroundColor(android.graphics.Color.TRANSPARENT)
            }

            holder.imageView.setOnClickListener {
                selected = url
                onSelect(url)
                notifyDataSetChanged()
            }
        }

        override fun getItemCount() = icons.size
    }
}