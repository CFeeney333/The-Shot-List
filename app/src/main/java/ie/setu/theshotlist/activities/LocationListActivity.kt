package ie.setu.theshotlist.activities

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLocationListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        app = application as MainApp

        if (intent.hasExtra("project_id")) {
            val projectId = intent.getLongExtra("project_id", 0L)
            project = app.projects.findById(projectId)!!
        }

        binding.toolbar.title = getString(R.string.title_activity_location_list)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val layoutManager = LinearLayoutManager(this)
        binding.recyclerView.layoutManager = layoutManager
        updateUI()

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

    private fun updateUI() {
        binding.recyclerView.adapter = LocationAdapter(project.locations, this)
    }

    private val refreshLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            project = app.projects.findById(project.id)!!
            updateUI()
        }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
