package com.example.ms1_k03_pet.ui.families

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ms1_k03_pet.data.api.RetrofitClient
import com.example.ms1_k03_pet.data.local.AppDatabase
import com.example.ms1_k03_pet.data.model.Family
import com.example.ms1_k03_pet.data.repository.FamilyRepository
import com.example.ms1_k03_pet.databinding.FragmentFamiliesBinding
import com.example.ms1_k03_pet.utils.TokenManager
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class FamiliesFragment : Fragment() {

    private var _binding: FragmentFamiliesBinding? = null
    private val binding get() = _binding!!

    private lateinit var tokenManager: TokenManager
    private lateinit var pinnedAdapter: FamilyAdapter
    private lateinit var discoverAdapter: FamilyAdapter

    private val viewModel: FamiliesViewModel by viewModels {
        val api = RetrofitClient.instance
        val dao = AppDatabase.getDatabase(requireContext()).pinnedFamilyDao()
        FamiliesViewModelFactory(FamilyRepository(api, dao))
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFamiliesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        tokenManager = TokenManager(requireContext())

        setupRecyclerViews()
        observeViewModel()

        viewLifecycleOwner.lifecycleScope.launch {
            val token = tokenManager.getBearerToken()
            viewModel.fetchFamilies(token, "discover")
        }

        binding.fabAddFamily.setOnClickListener {
            startActivity(Intent(requireContext(), CreateFamilyActivity::class.java))
        }
    }

    private fun setupRecyclerViews() {
        pinnedAdapter = FamilyAdapter(
            onFamilyClick = { navigateToDetail(it.id) },
            onPinClick = { viewModel.togglePin(it) },
            isPinnedSection = true
        )
        binding.rvPinnedFamilies.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = pinnedAdapter
        }

        discoverAdapter = FamilyAdapter(
            onFamilyClick = { navigateToDetail(it.id) },
            onPinClick = { viewModel.togglePin(it) },
            isPinnedSection = false
        )
        binding.rvDiscoverFamilies.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = discoverAdapter
        }
    }

    private fun observeViewModel() {
        viewModel.pinnedFamilies.observe(viewLifecycleOwner) { pinnedList ->
            val mappedList = pinnedList.map {
                Family(id = it.id, name = it.name, iconUrl = it.iconUrl, isMember = true, familyCode = null, members = null)
            }
            pinnedAdapter.submitList(mappedList)

            binding.tvEmptyPinned.visibility = if (mappedList.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.families.observe(viewLifecycleOwner) { families ->
            discoverAdapter.submitList(families)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
        viewModel.error.observe(viewLifecycleOwner) { error ->
            if (!error.isNullOrEmpty()) Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
        }
    }

    private fun navigateToDetail(familyId: Int) {
        val intent = Intent(requireContext(), FamilyDetailActivity::class.java)
        intent.putExtra("FAMILY_ID", familyId)
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}