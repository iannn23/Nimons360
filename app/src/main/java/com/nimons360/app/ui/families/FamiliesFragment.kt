package com.nimons360.app.ui.families

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import com.nimons360.app.MyApplication
import com.nimons360.app.databinding.FragmentFamiliesBinding
import com.nimons360.app.ui.home.adapter.FamilyAdapter
import com.nimons360.app.utils.NetworkResult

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

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupTabs()
        setupFab()
        observeViewModel()

        viewModel.fetchAllFamilies()
        viewModel.fetchMyFamilies()
    }

    private fun setupRecyclerView() {
        val adapter = FamilyAdapter(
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
                viewModel.pinnedIds.value?.contains(id) == true
            }
        )
        binding.rvFamilies.apply {
            layoutManager = LinearLayoutManager(requireContext())
            this.adapter = adapter
        }
    }

    private fun setupTabs() {
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                tab?.let {
                    viewModel.setFilter(it.text.toString())
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun setupFab() {
        binding.fabAdd.setOnClickListener {
            startActivity(Intent(requireContext(), CreateFamilyActivity::class.java))
        }
    }

    private fun observeViewModel() {
        viewModel.families.observe(viewLifecycleOwner) { result ->
            when (result) {
                is NetworkResult.Success -> {
                    (binding.rvFamilies.adapter as? FamilyAdapter)?.submitList(result.data)
                }
                is NetworkResult.Error -> {
                    Toast.makeText(requireContext(), result.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }

        viewModel.pinnedIds.observe(viewLifecycleOwner) {
            binding.rvFamilies.adapter?.notifyDataSetChanged()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
