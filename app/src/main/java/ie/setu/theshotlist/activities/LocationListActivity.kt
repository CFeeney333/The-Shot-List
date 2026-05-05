package ie.setu.theshotlist.activities

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import ie.setu.theshotlist.R
import ie.setu.theshotlist.adapters.LocationAdapter
import ie.setu.theshotlist.adapters.LocationListener
import ie.setu.theshotlist.databinding.ActivityLocationListBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.LocationModel
import ie.setu.theshotlist.models.ProjectModel

class LocationListActivity : AppCompatActivity(), LocationListener {

    private lateinit var binding: ActivityLocationListBinding
    private var project = ProjectModel()
    lateinit var app: MainApp
    private var currentSearchText: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLocationListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        app = application as MainApp

        if (intent.hasExtra("project_id")) {
            val projectId = intent.getLongExtra("project_id", 0L)
            project = app.projects.findById(projectId)!!
        }

        binding.toolbarTitle.text = getString(R.string.title_activity_location_list)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        updateHeader()

        val layoutManager = LinearLayoutManager(this)
        binding.recyclerView.layoutManager = layoutManager
        loadLocations()

        binding.fab.setOnClickListener {
            val launcherIntent = Intent(this, LocationActivity::class.java)
            launcherIntent.putExtra("project_id", project.id)
            refreshLauncher.launch(launcherIntent)
        }
    }

    override fun onLocationClick(location: LocationModel) {
        val launcherIntent = Intent(this, LocationActivity::class.java)
        launcherIntent.putExtra("project_id", project.id)
        launcherIntent.putExtra("location_edit", location)
        refreshLauncher.launch(launcherIntent)
    }

    private fun loadLocations() {
        val allLocations = project.locations
        if (currentSearchText.isEmpty()) {
            showLocations(allLocations)
        } else {
            val filteredLocations = allLocations.filter {
                it.name.lowercase().contains(currentSearchText.lowercase()) ||
                it.address.lowercase().contains(currentSearchText.lowercase())
            }
            showLocations(filteredLocations)
        }
    }

    private fun showLocations(locations: List<LocationModel>) {
        binding.recyclerView.adapter = LocationAdapter(locations, this)
    }

    private fun updateHeader() {
        binding.projectHeaderTitle.text = project.title
        binding.projectHeaderDescription.text = project.description
        binding.projectHeaderStats.text = getString(R.string.label_location_count, project.locations.size)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_location_list, menu)
        val searchItem = menu.findItem(R.id.item_search_locations)
        val searchView = searchItem.actionView as SearchView

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                currentSearchText = newText ?: ""
                loadLocations()
                return true
            }
        })
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private val refreshLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            project = app.projects.findById(project.id)!!
            updateHeader()
            loadLocations()
        }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
