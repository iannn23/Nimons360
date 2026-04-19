package com.nimons360.app.ui.map

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.android.gms.location.*
import com.google.android.material.chip.Chip
import com.nimons360.app.MyApplication
import com.nimons360.app.R
import com.nimons360.app.databinding.FragmentMapBinding
import com.nimons360.app.databinding.LayoutMemberInfoBinding
import com.nimons360.app.ui.families.FamiliesViewModel
import com.nimons360.app.ui.families.FamiliesViewModelFactory
import com.nimons360.app.ui.map.model.MemberUIState
import com.nimons360.app.ui.map.viewmodel.MapViewModel
import com.nimons360.app.ui.map.viewmodel.MapViewModelFactory
import android.preference.PreferenceManager
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.infowindow.MarkerInfoWindow
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import android.widget.Toast

class MapFragment : Fragment() {
    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: MapViewModel by viewModels {
        MapViewModelFactory(requireContext(), MyApplication.sessionManager)
    }

    private val familiesViewModel: FamiliesViewModel by viewModels {
        FamiliesViewModelFactory(MyApplication.familyRepository)
    }

    private val markers = mutableMapOf<Int, Marker>()
    private var myLocationOverlay: MyLocationNewOverlay? = null
    private val selectedFamilyIds = mutableSetOf<Int>()
    private var allFamiliesSelected = true

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            setupMap()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        Configuration.getInstance().load(requireContext(), 
            PreferenceManager.getDefaultSharedPreferences(requireContext()))
        _binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        if (checkPermissions()) {
            setupMap()
        } else {
            requestPermissionLauncher.launch(arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ))
        }
        
        setupSearchAndFilter()
        observeViewModel()
        binding.btnMyLocation.setOnClickListener {
            val myLocation = myLocationOverlay?.myLocation
            if (myLocation != null) {
                binding.mapView.controller.animateTo(myLocation)
                binding.mapView.controller.setZoom(17.0)
            } else {
                Toast.makeText(requireContext(), "Mencari lokasi...", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupSearchAndFilter() {
        binding.etSearchMember.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateFamilyChips(s.toString())
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        familiesViewModel.myFamiliesData.observe(viewLifecycleOwner) { _ ->
            updateFamilyChips(binding.etSearchMember.text.toString())
        }
        
        familiesViewModel.fetchMyFamilies()
    }

    private fun updateFamilyChips(query: String = "") {
        val myFamilies = familiesViewModel.myFamiliesData.value ?: emptyList()
        val filteredFamilies = if (query.isEmpty()) {
            myFamilies
        } else {
            myFamilies.filter { it.name.contains(query, ignoreCase = true) }
        }

        binding.chipGroupFamily.removeAllViews()

        if (query.isEmpty()) {
            val allFamiliesChip = Chip(requireContext())
            allFamiliesChip.text = getString(R.string.all_families)
            allFamiliesChip.isCheckable = true
            allFamiliesChip.isCloseIconVisible = false
            allFamiliesChip.isChipIconVisible = false
            allFamiliesChip.isCheckable = false
            
            val bgColor = if (allFamiliesSelected) R.color.primary else R.color.white
            val textColor = if (allFamiliesSelected) R.color.white else R.color.slate_700
            
            allFamiliesChip.setChipBackgroundColorResource(bgColor)
            allFamiliesChip.setTextColor(ContextCompat.getColor(requireContext(), textColor))
            
            allFamiliesChip.setOnClickListener {
                allFamiliesSelected = true
                selectedFamilyIds.clear()
                updateFamilyChips()
                updateMarkers(viewModel.members.value ?: emptyMap())
            }
            binding.chipGroupFamily.addView(allFamiliesChip)
        }

        for (family in filteredFamilies) {
            val chip = Chip(requireContext())
            chip.text = family.name
            chip.isCheckable = false // Use onClick instead of checkable to hide default check icon
            val isSelected = selectedFamilyIds.contains(family.id) && !allFamiliesSelected
            
            val bgColor = if (isSelected) R.color.primary else R.color.white
            val textColor = if (isSelected) R.color.white else R.color.slate_700
            
            chip.setChipBackgroundColorResource(bgColor)
            chip.setTextColor(ContextCompat.getColor(requireContext(), textColor))

            chip.setOnClickListener {
                if (allFamiliesSelected) {
                    allFamiliesSelected = false
                    selectedFamilyIds.clear()
                }
                if (selectedFamilyIds.contains(family.id)) {
                    selectedFamilyIds.remove(family.id)
                    if (selectedFamilyIds.isEmpty()) allFamiliesSelected = true
                } else {
                    selectedFamilyIds.add(family.id)
                }
                updateFamilyChips(binding.etSearchMember.text.toString())
                updateMarkers(viewModel.members.value ?: emptyMap())
            }
            binding.chipGroupFamily.addView(chip)
        }
    }

    private fun searchMember(query: String) {
        val member = viewModel.members.value?.values?.find { 
            it.fullName.contains(query, ignoreCase = true) || it.email.contains(query, ignoreCase = true)
        }
        member?.let {
            val point = GeoPoint(it.latitude, it.longitude)
            binding.mapView.controller.animateTo(point)
            markers[it.userId]?.showInfoWindow()
        }
    }

    private fun setupMap() {
        binding.mapView.setTileSource(TileSourceFactory.MAPNIK)
        binding.mapView.zoomController.setVisibility(CustomZoomButtonsController.Visibility.ALWAYS)
        binding.mapView.setMultiTouchControls(true)
        
        val mapController = binding.mapView.controller
        mapController.setZoom(15.0)
        
        myLocationOverlay = MyLocationNewOverlay(binding.mapView)
        myLocationOverlay?.enableMyLocation()
        binding.mapView.overlays.add(myLocationOverlay)

        startLocationUpdates()
    }

    private fun observeViewModel() {
        viewModel.members.observe(viewLifecycleOwner) { memberMap ->
            updateMarkers(memberMap)
        }
    }

    private fun updateMarkers(memberMap: Map<Int, MemberUIState>) {
        val myFamilies = familiesViewModel.myFamiliesData.value ?: emptyList()
        val visibleUserIds = if (allFamiliesSelected) {
            memberMap.keys
        } else {
            myFamilies.filter { selectedFamilyIds.contains(it.id) }
                .flatMap { it.members?.mapNotNull { m -> m.id } ?: emptyList() }
                .toSet()
        }
        
        // Log to debug why markers might not show
        android.util.Log.d("MapFragment", "MemberMap count: ${memberMap.size}, Visible count: ${visibleUserIds.size}")
        memberMap.keys.forEach { userId ->
            android.util.Log.d("MapFragment", "User in Map: $userId, IsVisible: ${visibleUserIds.contains(userId)}")
        }

        val iterator = markers.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (!memberMap.containsKey(entry.key) || !visibleUserIds.contains(entry.key)) {
                binding.mapView.overlays.remove(entry.value)
                iterator.remove()
            }
        }

        for ((userId, member) in memberMap) {
            if (!visibleUserIds.contains(userId)) continue
            
            val position = GeoPoint(member.latitude, member.longitude)
            var marker = markers[userId]
            
            if (marker == null) {
                marker = Marker(binding.mapView)
                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                marker.icon = ContextCompat.getDrawable(requireContext(), R.drawable.ic_direction_arrow)
                
                marker.infoWindow = object : MarkerInfoWindow(R.layout.layout_member_info, binding.mapView) {
                    override fun onOpen(item: Any?) {
                        val memberData = (item as Marker).relatedObject as MemberUIState
                        val infoBinding = LayoutMemberInfoBinding.bind(view)
                        
                        infoBinding.tvMemberName.text = memberData.fullName
                        infoBinding.tvMemberEmail.text = memberData.email
                        val chargingStatus = if (memberData.isCharging) getString(R.string.charging) else ""
                        infoBinding.tvBattery.text = getString(R.string.battery_status, memberData.batteryLevel, chargingStatus)
                        infoBinding.tvNetwork.text = memberData.internetStatus.uppercase()
                        infoBinding.tvLocation.text = getString(R.string.location_format, memberData.latitude, memberData.longitude)
                    }
                    override fun onClose() {}
                }
                
                binding.mapView.overlays.add(marker)
                markers[userId] = marker
            }

            marker.position = position
            marker.rotation = -member.rotation 
            marker.relatedObject = member
            marker.title = member.fullName
        }
        binding.mapView.invalidate()
    }

    private fun startLocationUpdates() {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000).build()

        try {
            fusedLocationClient.requestLocationUpdates(locationRequest, object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    result.lastLocation?.let {
                        viewModel.onLocationUpdate(it.latitude, it.longitude)
                        if (binding.mapView.mapCenter.latitude == 0.0) {
                            binding.mapView.controller.animateTo(GeoPoint(it.latitude, it.longitude))
                        }
                    }
                }
            }, null)
        } catch (e: SecurityException) { e.printStackTrace() }
    }

    private fun checkPermissions() = ContextCompat.checkSelfPermission(
        requireContext(), Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    override fun onResume() { 
        super.onResume()
        binding.mapView.onResume()
        familiesViewModel.fetchMyFamilies()
        viewModel.connectWebSocket()
    }
    override fun onPause() { super.onPause(); binding.mapView.onPause() }
    override fun onDestroyView() { super.onDestroyView(); binding.mapView.onDetach(); _binding = null }
}
