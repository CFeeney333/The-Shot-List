package ie.setu.theshotlist.activities

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.squareup.picasso.Picasso
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ActivityLocationViewBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.LocationModel
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.helpers.applyProjectTheme

class LocationViewActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityLocationViewBinding
    private var location = LocationModel()
    private var project = ProjectModel()
    lateinit var app: MainApp
    private lateinit var map: GoogleMap

    override fun onCreate(savedInstanceState: Bundle?) {
        app = application as MainApp

        if (intent.hasExtra("project_id")) {
            val projectId = intent.getLongExtra("project_id", 0L)
            project = app.projects.findById(projectId) ?: ProjectModel()
            applyProjectTheme(this, project)
        }

        super.onCreate(savedInstanceState)
        binding = ActivityLocationViewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (intent.hasExtra("location")) {
            location = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra("location", LocationModel::class.java)!!
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra("location")!!
            }
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapView) as SupportMapFragment
        mapFragment.getMapAsync(this)

        renderLocation()

        binding.fabEdit.setOnClickListener {
            val launcherIntent = Intent(this, LocationActivity::class.java)
            launcherIntent.putExtra("project_id", project.id)
            launcherIntent.putExtra("location_edit", location)
            getEditResult.launch(launcherIntent)
        }
    }

    private fun renderLocation() {
        binding.locationName.text = location.name
        binding.locationAddress.text = if (location.address.isEmpty()) getString(R.string.label_not_provided) else location.address
        binding.locationCoords.text = getString(R.string.label_location_coords, location.lat, location.lng)

        if (location.image != Uri.EMPTY) {
            Picasso.get()
                .load(location.image)
                .placeholder(R.drawable.ic_shot_placeholder)
                .into(binding.locationImage)
        } else {
            binding.locationImage.setImageResource(R.drawable.ic_shot_placeholder)
        }

        if (::map.isInitialized) {
            updateMap()
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        map.uiSettings.isZoomControlsEnabled = true
        updateMap()
    }

    private fun updateMap() {
        map.clear()
        val loc = LatLng(location.lat, location.lng)
        map.addMarker(MarkerOptions().position(loc).title(location.name))
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(loc, 15f))
    }

    private val getEditResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == RESULT_OK) {
                project = app.projects.findById(project.id)!!
                location = project.locations.find { it.id == location.id }!!
                renderLocation()
                setResult(RESULT_OK)
            }
        }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
