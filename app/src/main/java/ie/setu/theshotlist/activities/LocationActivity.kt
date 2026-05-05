package ie.setu.theshotlist.activities

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.MotionEvent
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.snackbar.Snackbar
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ActivityLocationBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.LocationModel
import ie.setu.theshotlist.models.ProjectModel
import timber.log.Timber

class LocationActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityLocationBinding
    private var location = LocationModel()
    private var project = ProjectModel()
    lateinit var app: MainApp
    private lateinit var map: GoogleMap
    private var edit = false
    private var cameraInitialized = false

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLocationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        app = application as MainApp
        Timber.i("Location Activity started")

        // Retrieve Hierarchy
        if (intent.hasExtra("project_id")) {
            val projectId = intent.getLongExtra("project_id", 0L)
            project = app.projects.findById(projectId) ?: ProjectModel()
        }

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
        }

        binding.btnSaveLocation.setOnClickListener {
            saveLocation()
        }
    }

    private fun showEditMode(isUpdate: Boolean) {
        if (isUpdate) {
            binding.toolbarTitle.setText(R.string.title_edit_location)
            binding.toolbarSubtitle.text = location.name.uppercase()
            binding.locationName.setText(location.name)
            binding.locationAddress.setText(location.address)
            binding.btnSaveLocation.setText(R.string.button_updateLocation)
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
            binding.locationAddress.setText("${latLng.latitude}, ${latLng.longitude}")
            updateMarker()
        }
    }

    private fun updateMarker() {
        if (!::map.isInitialized) return
        map.clear()
        
        // Add current selection marker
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
