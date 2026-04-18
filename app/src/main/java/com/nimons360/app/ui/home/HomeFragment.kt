package com.nimons360.app.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.nimons360.app.MyApplication
import com.nimons360.app.databinding.FragmentHomeBinding
import com.nimons360.app.ui.families.FamilyDetailActivity
import com.nimons360.app.ui.home.adapter.FamilyAdapter
import com.nimons360.app.utils.NetworkResult

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels {
        HomeViewModelFactory(MyApplication.familyRepository)
    }

    override fun onResume() {
        super.onResume()
        viewModel.fetchHomeData()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()

        viewModel.fetchHomeData()
    }

    private fun setupRecyclerView() {
        val myFamiliesAdapter = FamilyAdapter(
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
        binding.rvMyFamilies.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = myFamiliesAdapter
        }

        val discoverFamiliesAdapter = FamilyAdapter(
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
        binding.rvDiscoverFamilies.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = discoverFamiliesAdapter
        }
    }

    private fun observeViewModel() {
        viewModel.myFamilies.observe(viewLifecycleOwner) { result ->
            when (result) {
                is NetworkResult.Success -> {
                    (binding.rvMyFamilies.adapter as? FamilyAdapter)?.submitList(result.data)
                }
                is NetworkResult.Error -> {
                    Toast.makeText(requireContext(), result.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }

        viewModel.discoverFamilies.observe(viewLifecycleOwner) { result ->
            when (result) {
                is NetworkResult.Success -> {
                    (binding.rvDiscoverFamilies.adapter as? FamilyAdapter)?.submitList(result.data)
                }
                is NetworkResult.Error -> {
                    Toast.makeText(requireContext(), result.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }

        viewModel.pinnedIds.observe(viewLifecycleOwner) {
            binding.rvMyFamilies.adapter?.notifyDataSetChanged()
            binding.rvDiscoverFamilies.adapter?.notifyDataSetChanged()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
