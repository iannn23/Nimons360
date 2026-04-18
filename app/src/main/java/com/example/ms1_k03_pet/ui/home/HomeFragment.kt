package com.example.ms1_k03_pet.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.ms1_k03_pet.ui.profile.ProfileActivity

class HomeFragment : Fragment() {

    private val viewModel: HomeViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setContent {
                HomeScreen(
                    viewModel = viewModel,
                    onProfileClick = {
                        startActivity(Intent(requireContext(), ProfileActivity::class.java))
                    },
                    onCreateFamilyClick = {
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadAllData()
    }
}