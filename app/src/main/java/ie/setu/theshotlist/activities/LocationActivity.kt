package ie.setu.theshotlist.activities

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.view.MotionEvent
import android.view.inputmethod.EditorInfo
import android.widget.ArrayAdapter
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.snackbar.Snackbar
import com.squareup.picasso.Picasso
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ActivityLocationBinding
import ie.setu.theshotlist.helpers.copyImageToInternalStorage
import ie.setu.theshotlist.helpers.applyProjectTheme
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.LocationModel
import ie.setu.theshotlist.models.ProjectModel
import kotlinx.coroutines.*
import timber.log.Timber
import java.util.*

class LocationActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityLocationBinding
    private lateinit var imageIntentLauncher : ActivityResultLauncher<String>
    private var location = LocationModel()
    private var project = ProjectModel()
    lateinit var app: MainApp
    private lateinit var map: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var edit = false
    private var cameraInitialized = false
    private var searchJob: Job? = null

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
                setCurrentLocation()
            }
        }

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        app = application as MainApp

        // Retrieve Hierarchy
        if (intent.hasExtra("project_id")) {
            val projectId = intent.getLongExtra("project_id", 0L)
            project = app.projects.findById(projectId) ?: ProjectModel()
            applyProjectTheme(this, project)
        }

        super.onCreate(savedInstanceState)
        binding = ActivityLocationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        Timber.i("Location Activity started")

        // Action Toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        // Map setup
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        // Fix for sluggish map panning in ScrollView
        binding.mapOverlay.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    binding.nestedScrollView.requestDisallowInterceptTouchEvent(true)
                    false
                }
                MotionEvent.ACTION_UP -> {
                    binding.nestedScrollView.requestDisallowInterceptTouchEvent(false)
                    true
                }
                else -> false
            }
        }

        setupSearch()

        // Edit Mode Check
        if (intent.hasExtra("location_edit")) {
            edit = true
            location = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra("location_edit", LocationModel::class.java)!!
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra("location_edit")!!
            }
            showEditMode(true)
        } else {
            showEditMode(false)
            checkLocationPermissions()
        }

        binding.btnSaveLocation.setOnClickListener {
            saveLocation()
        }

        binding.btnSelectImage.setOnClickListener {
            imageIntentLauncher.launch("image/*")
        }

        binding.btnClearImage.setOnClickListener {
            location.image = Uri.EMPTY
            binding.locationImage.setImageResource(R.drawable.ic_shot_placeholder)
        }

        registerImagePickerCallback()
    }

    private fun registerImagePickerCallback() {
        imageIntentLauncher =
            registerForActivityResult(ActivityResultContracts.GetContent())
            { uri: Uri? ->
                if (uri != null) {
                    location.image = copyImageToInternalStorage(this, uri)
                    Picasso.get()
                        .load(location.image)
                        .placeholder(R.drawable.ic_shot_placeholder)
                        .into(binding.locationImage)
                }
            }
    }

    private fun setupSearch() {
        val adapter = object : ArrayAdapter<String>(this, android.R.layout.simple_dropdown_item_1line, mutableListOf()) {
            override fun getFilter(): android.widget.Filter {
                return object : android.widget.Filter() {
                    override fun performFiltering(constraint: CharSequence?): FilterResults {
                        val results = FilterResults()
                        // This allows us to bypass prefix filtering
                        // Geocoder results are already "filtered" by the search query
                        if (constraint != null) {
                            results.count = 1 // Dummy count to ensure dropdown shows
                        }
                        return results
                    }
                    override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                        // Just refreshing without standard prefix filtering
                        notifyDataSetChanged()
                    }
                }
            }
        }
        binding.locationAddress.setAdapter(adapter)

        binding.locationAddress.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString()
                if (binding.locationAddress.hasFocus() && query.length >= 3) {
                    performLiveSearch(query, adapter)
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.locationAddress.setOnItemClickListener { parent, _, position, _ ->
            val selectedAddress = parent.getItemAtPosition(position) as String
            searchLocation(selectedAddress)
        }

        binding.locationAddress.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                searchLocation(binding.locationAddress.text.toString())
                true
            } else false
        }

        binding.locationAddressLayout.setEndIconOnClickListener {
            searchLocation(binding.locationAddress.text.toString())
        }
    }

    private fun performLiveSearch(query: String, adapter: ArrayAdapter<String>) {
        searchJob?.cancel()
        searchJob = lifecycleScope.launch {
            delay(500) // Debounce search
            val results = withContext(Dispatchers.IO) {
                try {
                    val geocoder = Geocoder(this@LocationActivity, Locale.getDefault())
                    val addresses = geocoder.getFromLocationName(query, 5)
                    addresses?.map { it.getAddressLine(0) } ?: emptyList()
                } catch (e: Exception) {
                    emptyList<String>()
                }
            }
            adapter.clear()
            adapter.addAll(results)
            adapter.notifyDataSetChanged()
            if (results.isNotEmpty()) {
                binding.locationAddress.showDropDown()
            }
        }
    }

    private fun searchLocation(address: String) {
        if (address.isNotEmpty()) {
            lifecycleScope.launch {
                val foundLocation = withContext(Dispatchers.IO) {
                    try {
                        val geocoder = Geocoder(this@LocationActivity, Locale.getDefault())
                        val addresses = geocoder.getFromLocationName(address, 1)
                        if (addresses != null && addresses.isNotEmpty()) {
                            LatLng(addresses[0].latitude, addresses[0].longitude)
                        } else null
                    } catch (e: Exception) {
                        null
                    }
                }

                if (foundLocation != null) {
                    location.lat = foundLocation.latitude
                    location.lng = foundLocation.longitude
                    updateMarker()
                    map.animateCamera(CameraUpdateFactory.newLatLngZoom(foundLocation, 15f))
                } else {
                    Snackbar.make(binding.root, R.string.toast_location_not_found, Snackbar.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun checkLocationPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            setCurrentLocation()
        } else {
            requestPermissionLauncher.launch(arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ))
        }
    }

    @SuppressLint("MissingPermission")
    private fun setCurrentLocation() {
        fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                location.lat = loc.latitude
                location.lng = loc.longitude
                updateMarker()
                if (::map.isInitialized) {
                    map.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(loc.latitude, loc.longitude), 15f))
                }
            } else {
                // Default to Dublin if location is null
                location.lat = 53.3498
                location.lng = -6.2603
                updateMarker()
            }
        }
    }

    private fun showEditMode(isUpdate: Boolean) {
        if (isUpdate) {
            binding.toolbarTitle.setText(R.string.title_edit_location)
            binding.toolbarSubtitle.text = location.name.uppercase()
            binding.locationName.setText(location.name)
            binding.locationAddress.setText(location.address, false)
            binding.btnSaveLocation.setText(R.string.button_updateLocation)
            if (location.image != Uri.EMPTY) {
                Picasso.get()
                    .load(location.image)
                    .placeholder(R.drawable.ic_shot_placeholder)
                    .into(binding.locationImage)
            }
        } else {
            binding.toolbarTitle.setText(R.string.title_new_location)
            binding.toolbarSubtitle.text = getString(R.string.subtitle_location_details)
            binding.btnSaveLocation.setText(R.string.button_saveLocation)
        }
    }

    private fun saveLocation() {
        location.name = binding.locationName.text.toString()
        location.address = binding.locationAddress.text.toString()

        if (location.name.isNotEmpty()) {
            if (edit) {
                val index = project.locations.indexOfFirst { it.id == location.id }
                if (index != -1) {
                    project.locations[index] = location.copy()
                }
                ie.setu.theshotlist.helpers.syncLocationUpdates(project, location)
            } else {
                location.id = System.currentTimeMillis()
                project.locations.add(location.copy())
            }
            app.projects.update(project)
            setResult(RESULT_OK)
            finish()
        } else {
            Snackbar.make(binding.root, R.string.toast_locationNameEmpty, Snackbar.LENGTH_LONG).show()
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        map.uiSettings.isZoomControlsEnabled = true
        map.uiSettings.isZoomGesturesEnabled = true
        map.uiSettings.isScrollGesturesEnabled = true
        updateMarker()

        map.setOnMapClickListener { latLng ->
            location.lat = latLng.latitude
            location.lng = latLng.longitude
            binding.locationAddress.setText(getString(R.string.label_location_coords, latLng.latitude, latLng.longitude), false)
            updateMarker()
        }

        map.setOnPoiClickListener { poi ->
            location.lat = poi.latLng.latitude
            location.lng = poi.latLng.longitude
            binding.locationAddress.setText(poi.name, false)
            updateMarker()
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(poi.latLng, 15f))
        }

        map.setOnMarkerClickListener { marker ->
            // Try to find the location in our project that matches this marker
            val foundLoc = project.locations.find { 
                it.lat == marker.position.latitude && it.lng == marker.position.longitude 
            }
            if (foundLoc != null) {
                edit = true
                location = foundLoc.copy()
                showEditMode(true)
                updateMarker()
            }
            false // return false to allow default behavior (showing info window)
        }
    }

    private fun updateMarker() {
        if (!::map.isInitialized) return
        map.clear()

        // Add markers for all existing locations in the project
        project.locations.forEach { loc ->
            val pos = LatLng(loc.lat, loc.lng)
            map.addMarker(MarkerOptions()
                .position(pos)
                .title(loc.name)
                .snippet("Scouted Location")
                .alpha(0.6f)) // Make existing ones slightly transparent
        }
        
        // Add/Highlight the current selection marker
        val currentPos = LatLng(location.lat, location.lng)
        map.addMarker(MarkerOptions()
            .position(currentPos)
            .title(if (location.name.isEmpty()) "Selected" else location.name)
            .snippet("Current Selection"))
        
        if (!cameraInitialized) {
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(currentPos, 15f))
            cameraInitialized = true
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_location, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.item_cancel -> {
                finish()
                true
            }
            android.R.id.home -> {
                onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
