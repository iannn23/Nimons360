package com.example.ms1_k03_pet.ui.families

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ms1_k03_pet.data.model.Family
import com.example.ms1_k03_pet.databinding.FragmentFamiliesBinding
import com.example.ms1_k03_pet.utils.TokenManager
import kotlinx.coroutines.launch

class FamiliesFragment : Fragment() {

    private var _binding: FragmentFamiliesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: FamiliesViewModel by viewModels()
    private lateinit var tokenManager: TokenManager
    private lateinit var adapter: FamilyAdapter

    private var currentFilter = "all"
    private var allFamiliesList = listOf<Family>()
    private var myFamiliesList = listOf<Family>()
    private var pinnedIdSet = setOf<Int>()
    private var searchQuery = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFamiliesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        tokenManager = TokenManager(requireContext())

        setupRecyclerView()
        setupFilterButtons()
        setupSearch()
        loadData()
        observeData()
    }

    private fun setupRecyclerView() {
        adapter = FamilyAdapter(
            pinnedIds = pinnedIdSet,
            onItemClick = { family ->
                val intent = Intent(requireContext(), FamilyDetailActivity::class.java)
                intent.putExtra("FAMILY_ID", family.id)
                intent.putExtra("FAMILY_NAME", family.name)
                startActivity(intent)
            },
            onPinClick = { family ->
                viewModel.togglePin(family)
            }
        )
        binding.rvFamilies.layoutManager = LinearLayoutManager(requireContext())
        binding.rvFamilies.adapter = adapter
    }

    private fun setupFilterButtons() {
        binding.btnFilterAll.setOnClickListener {
            currentFilter = "all"
            updateButtonStyles()
            updateList()
        }
        binding.btnFilterMyFamilies.setOnClickListener {
            currentFilter = "mine"
            updateButtonStyles()
            updateList()
        }
    }

    private fun updateButtonStyles() {
        if (currentFilter == "all") {
            binding.btnFilterAll.alpha = 1.0f
            binding.btnFilterMyFamilies.alpha = 0.5f
        } else {
            binding.btnFilterAll.alpha = 0.5f
            binding.btnFilterMyFamilies.alpha = 1.0f
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                searchQuery = s.toString().lowercase()
                updateList()
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun loadData() {
        lifecycleScope.launch {
            val token = tokenManager.getBearerToken()
            viewModel.loadAllFamilies(token)
            viewModel.loadMyFamilies(token)
        }
    }

    private fun observeData() {
        viewModel.allFamilies.observe(viewLifecycleOwner) { families ->
            allFamiliesList = families
            updateList()
        }

        viewModel.myFamilies.observe(viewLifecycleOwner) { families ->
            myFamiliesList = families
            updateList()
        }

        // Observe pinned IDs — ini LiveData biasa, tidak perlu Flow/coroutine
        viewModel.pinnedIds.observe(viewLifecycleOwner) { ids ->
            pinnedIdSet = ids
            // Rebuild adapter dengan pinnedIds terbaru
            adapter = FamilyAdapter(
                pinnedIds = pinnedIdSet,
                onItemClick = { family ->
                    val intent = Intent(requireContext(), FamilyDetailActivity::class.java)
                    intent.putExtra("FAMILY_ID", family.id)
                    intent.putExtra("FAMILY_NAME", family.name)
                    startActivity(intent)
                },
                onPinClick = { family -> viewModel.togglePin(family) }
            )
            binding.rvFamilies.adapter = adapter
            updateList()
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(viewLifecycleOwner) { err ->
            err?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show() }
        }

        viewModel.actionResult.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearActionResult()
            }
        }
    }

    private fun updateList() {
        val sourceList = if (currentFilter == "mine") myFamiliesList else allFamiliesList

        val filtered = if (searchQuery.isEmpty()) sourceList
        else sourceList.filter { it.name.lowercase().contains(searchQuery) }

        // Pinned di atas, sisanya di bawah
        val pinned = filtered.filter { pinnedIdSet.contains(it.id) }
        val others = filtered.filter { !pinnedIdSet.contains(it.id) }
        adapter.submitList(pinned + others)
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}