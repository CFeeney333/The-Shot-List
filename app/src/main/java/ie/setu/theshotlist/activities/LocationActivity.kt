package ie.setu.theshotlist.activities

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLocationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        app = application as MainApp

        if (intent.hasExtra("project_id")) {
            val projectId = intent.getLongExtra("project_id", 0L)
            project = app.projects.findById(projectId)!!
        }

        if (intent.hasExtra("location_edit")) {
            edit = true
            location = intent.getParcelableExtra("location_edit")!!
            binding.locationName.setText(location.name)
            binding.locationAddress.setText(location.address)
            binding.btnSaveLocation.setText(R.string.button_saveLocation)
        }

        binding.toolbar.title = getString(R.string.title_activity_location)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        binding.btnSaveLocation.setOnClickListener {
            location.name = binding.locationName.text.toString()
            location.address = binding.locationAddress.text.toString()

            if (location.name.isEmpty()) {
                // Toast or error
            } else {
                if (edit) {
                    val index = project.locations.indexOfFirst { it.id == location.id }
                    project.locations[index] = location.copy()
                } else {
                    location.id = System.currentTimeMillis() // Simple ID generation
                    project.locations.add(location.copy())
                }
                app.projects.update(project)
                setResult(RESULT_OK)
                finish()
            }
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        val loc = LatLng(location.lat, location.lng)
        map.addMarker(MarkerOptions().position(loc).title("Scout Location"))
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(loc, 14f))

        map.setOnMapClickListener { latLng ->
            map.clear()
            map.addMarker(MarkerOptions().position(latLng).title("Scout Location"))
            location.lat = latLng.latitude
            location.lng = latLng.longitude
            // You could reverse geocode here to update address
            binding.locationAddress.setText("${latLng.latitude}, ${latLng.longitude}")
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
