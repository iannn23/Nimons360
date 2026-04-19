package com.nimons360.app.ui.families

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.nimons360.app.MyApplication
import com.nimons360.app.ui.base.BaseActivity
import com.nimons360.app.databinding.ActivityCreateFamilyBinding
import com.nimons360.app.utils.NetworkResult
import androidx.recyclerview.widget.GridLayoutManager

class CreateFamilyActivity : BaseActivity() {
    private lateinit var binding: ActivityCreateFamilyBinding
    private val viewModel: FamilyViewModel by viewModels {
        FamilyViewModelFactory(MyApplication.familyRepository)
    }
    
    private var selectedIconUrl: String? = null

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateFamilyBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupToolbar()
        setupIconList()
        observeViewModel()

        binding.btnCreate.setOnClickListener {
            val name = binding.etFamilyName.text.toString()
            if (name.isBlank()) {
                Toast.makeText(this, "Please enter family name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (selectedIconUrl == null) {
                Toast.makeText(this, "Please select an icon", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.createFamily(name, selectedIconUrl!!)
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar) // I noticed we need a toolbar in layout
        supportActionBar?.title = "Create Family"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    private fun setupIconList() {
        val adapter = IconAdapter(iconUrls) { url ->
            selectedIconUrl = url
        }
        binding.rvIcons.apply {
            layoutManager = GridLayoutManager(this@CreateFamilyActivity, 4)
            this.adapter = adapter
        }
    }

    private fun observeViewModel() {
        viewModel.createFamilyResult.observe(this) { result ->
            when (result) {
                is NetworkResult.Success -> {
                    Toast.makeText(this, "Family created successfully", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, FamilyDetailActivity::class.java).apply {
                        putExtra(FamilyDetailActivity.EXTRA_FAMILY_ID, result.data?.id)
                    }
                    startActivity(intent)
                    finish()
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

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
