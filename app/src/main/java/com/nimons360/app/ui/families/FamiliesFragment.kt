package com.nimons360.app.ui.families

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.nimons360.app.MyApplication
import com.nimons360.app.databinding.FragmentFamiliesBinding
import com.nimons360.app.ui.home.adapter.FamilyAdapter

class FamiliesFragment : Fragment() {

    private var _binding: FragmentFamiliesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: FamiliesViewModel by viewModels {
        FamiliesViewModelFactory(MyApplication.familyRepository)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFamiliesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        viewModel.fetchAllFamilies()
        viewModel.fetchMyFamilies()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerViews()
        setupSearch()
        setupFilters()
        observeViewModel()

        viewModel.fetchAllFamilies()
        viewModel.fetchMyFamilies()
    }

    private fun setupRecyclerViews() {
        val pinnedAdapter = createAdapter()
        binding.rvPinned.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = pinnedAdapter
        }

        val allAdapter = createAdapter()
        binding.rvAllFamilies.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = allAdapter
        }
    }

    private fun createAdapter() = FamilyAdapter(
        onClick = { family ->
            val intent = Intent(requireContext(), FamilyDetailActivity::class.java).apply {
                putExtra(FamilyDetailActivity.EXTRA_FAMILY_ID, family.id)
            }
            startActivity(intent)
        },
        onPinClick = { family ->
            viewModel.togglePin(family)
        },
        isPinned = { id ->
            viewModel.isPinned(id)
        }
    )

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.setSearchQuery(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupFilters() {
        binding.btnFilterAll.setOnClickListener {
            viewModel.setFilterMyFamily(false)
            updateFilterUI(isAll = true)
        }
        binding.btnFilterMyFamily.setOnClickListener {
            viewModel.setFilterMyFamily(true)
            updateFilterUI(isAll = false)
        }
        
        // Initial UI state
        updateFilterUI(isAll = true)
    }

    private fun updateFilterUI(isAll: Boolean) {
        // Simple visual cue: change alpha or style if needed
        binding.btnFilterAll.alpha = if (isAll) 1.0f else 0.5f
        binding.btnFilterMyFamily.alpha = if (isAll) 0.5f else 1.0f
        
        // Per requirement: If "My Family" is selected, we might want to hide "All Families" label
        // but keep Pinned at the top.
        binding.tvAllFamiliesLabel.text = if (isAll) "All Families" else "My Families"
    }

    private fun observeViewModel() {
        viewModel.pinnedList.observe(viewLifecycleOwner) { list ->
            binding.tvPinnedLabel.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
            binding.rvPinned.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
            (binding.rvPinned.adapter as? FamilyAdapter)?.submitList(list)
        }

        viewModel.allFamiliesList.observe(viewLifecycleOwner) { list ->
            (binding.rvAllFamilies.adapter as? FamilyAdapter)?.submitList(list)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
