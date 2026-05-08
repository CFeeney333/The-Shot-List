package ie.setu.theshotlist.activities

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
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
import ie.setu.theshotlist.helpers.applyProjectTheme

class LocationListActivity : AppCompatActivity(), LocationListener {

    private lateinit var binding: ActivityLocationListBinding
    private var project = ProjectModel()
    lateinit var app: MainApp
    private var currentSearchText: String = ""
    private var isSelectionMode = false
    private var isListView = true

    override fun onCreate(savedInstanceState: Bundle?) {
        app = application as MainApp

        if (intent.hasExtra("project_id")) {
            val projectId = intent.getLongExtra("project_id", 0L)
            project = app.projects.findById(projectId)!!
            applyProjectTheme(this, project)
        }

        super.onCreate(savedInstanceState)
        binding = ActivityLocationListBinding.inflate(layoutInflater)
        setContentView(binding.root)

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
        if (isSelectionMode) {
            toggleSelection(location)
        } else {
            val launcherIntent = Intent(this, LocationViewActivity::class.java)
            launcherIntent.putExtra("project_id", project.id)
            launcherIntent.putExtra("location", location)
            refreshLauncher.launch(launcherIntent)
        }
    }

    override fun onLocationLongClick(location: LocationModel) {
        if (!isSelectionMode) {
            isSelectionMode = true
            invalidateOptionsMenu()
        }
        toggleSelection(location)
    }

    private fun toggleSelection(location: LocationModel) {
        val adapter = binding.recyclerView.adapter as LocationAdapter
        adapter.isSelectionMode = true
        adapter.toggleSelection(location.id)
        updateUI()
    }

    private fun updateUI() {
        val adapter = binding.recyclerView.adapter as? LocationAdapter
        val count = adapter?.selectedLocationIds?.size ?: 0
        
        if (isSelectionMode) {
            binding.toolbarTitle.text = getString(R.string.label_selected_count, count)
            binding.toolbarSubtitle.visibility = android.view.View.GONE
            binding.statBar.visibility = android.view.View.GONE
            binding.toolbar.setNavigationIcon(R.drawable.ic_close)
            binding.toolbar.setNavigationOnClickListener { 
                exitSelectionMode()
            }
        } else {
            binding.toolbarTitle.text = getString(R.string.title_activity_location_list)
            binding.toolbarSubtitle.text = project.title
            binding.toolbarSubtitle.visibility = android.view.View.VISIBLE
            
            val locationCount = project.locations.size
            binding.statBar.text = getString(R.string.label_location_stats_ribbon, locationCount)
            binding.statBar.visibility = android.view.View.VISIBLE
            
            binding.toolbar.setNavigationIcon(R.drawable.ic_back)
            binding.toolbar.setNavigationOnClickListener { 
                finish()
            }
        }

        invalidateOptionsMenu()
    }

    private fun exitSelectionMode() {
        isSelectionMode = false
        val adapter = binding.recyclerView.adapter as? LocationAdapter
        adapter?.clearSelection()
        adapter?.isSelectionMode = false
        updateUI()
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
        binding.recyclerView.adapter = LocationAdapter(locations, this, isListView)
    }

    private fun updateHeader() {
        updateUI()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        if (isSelectionMode) {
            menuInflater.inflate(R.menu.menu_project_selection, menu)
            val adapter = binding.recyclerView.adapter as? LocationAdapter
            val count = adapter?.selectedLocationIds?.size ?: 0
            
            menu.findItem(R.id.item_select_all)?.let { item ->
                if (count == adapter?.itemCount && count > 0) {
                    item.setIcon(R.drawable.ic_deselect_all)
                } else {
                    item.setIcon(R.drawable.ic_select_all)
                }
            }
            menu.findItem(R.id.item_edit_selected)?.isVisible = count == 1
            menu.findItem(R.id.item_delete_selected)?.isEnabled = count > 0
        } else {
            menuInflater.inflate(R.menu.menu_location_list, menu)

            menu.findItem(R.id.item_toggle_view)?.setIcon(
                if (isListView) R.drawable.ic_view_card else R.drawable.ic_view_list
            )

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
        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.item_select_all -> {
                val adapter = binding.recyclerView.adapter as? LocationAdapter
                adapter?.selectAll()
                updateUI()
                true
            }
            R.id.item_delete_selected -> {
                showDeleteSelectedConfirmationDialog()
                true
            }
            R.id.item_edit_selected -> {
                val adapter = binding.recyclerView.adapter as LocationAdapter
                val selectedId = adapter.selectedLocationIds.firstOrNull()
                if (selectedId != null) {
                    val locToEdit = project.locations.find { it.id == selectedId }
                    if (locToEdit != null) {
                        val launcherIntent = Intent(this, LocationActivity::class.java)
                        launcherIntent.putExtra("project_id", project.id)
                        launcherIntent.putExtra("location_edit", locToEdit)
                        refreshLauncher.launch(launcherIntent)
                        exitSelectionMode()
                    }
                }
                true
            }
            R.id.item_toggle_view -> {
                isListView = !isListView
                invalidateOptionsMenu()
                loadLocations()
                true
            }
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showDeleteSelectedConfirmationDialog() {
        val adapter = binding.recyclerView.adapter as? LocationAdapter
        val selectedIds = adapter?.selectedLocationIds?.toList() ?: emptyList()
        
        val builder = AlertDialog.Builder(this)
        builder.setTitle(R.string.dialog_delete_location_title)
        builder.setMessage(getString(R.string.dialog_delete_location_message, selectedIds.size))
        builder.setPositiveButton(R.string.dialog_positive_delete) { _, _ ->
            selectedIds.forEach { id ->
                val locationToDelete = project.locations.find { it.id == id }
                if (locationToDelete != null) {
                    project.locations.remove(locationToDelete)
                }
            }
            app.projects.update(project)
            loadLocations()
            updateHeader()
            exitSelectionMode()
        }
        builder.setNegativeButton(R.string.dialog_negative_cancel, null)
        builder.show()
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
