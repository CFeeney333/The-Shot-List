package ie.setu.theshotlist.activities

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ArrayAdapter
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import ie.setu.theshotlist.R
import ie.setu.theshotlist.adapters.ShotAdapter
import ie.setu.theshotlist.adapters.ShotListener
import ie.setu.theshotlist.databinding.ActivityShotListBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.helpers.*
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.models.ScheduleItemType
import ie.setu.theshotlist.models.SceneModel
import ie.setu.theshotlist.models.ShotModel
import java.util.*
import androidx.core.view.isGone

class ShotListActivity : AppCompatActivity(), ShotListener {

    lateinit var app: MainApp
    private lateinit var binding: ActivityShotListBinding
    private var currentSearchText: String = ""
    private var scene = SceneModel()
    private var project = ProjectModel()
    private var isSelectionMode = false
    private var isListView = true

    override fun onShotClick(shot: ShotModel) {
        if (isSelectionMode) {
            toggleSelection(shot)
        } else {
            val launcherIntent = Intent(this, ShotViewActivity::class.java)
            launcherIntent.putExtra("shot", shot)
            launcherIntent.putExtra("scene", scene)
            launcherIntent.putExtra("project", project)
            getClickResult.launch(launcherIntent)
        }
    }

    override fun onShotLongClick(shot: ShotModel) {
        if (!isSelectionMode) {
            isSelectionMode = true
            invalidateOptionsMenu()
        }
        toggleSelection(shot)
    }

    private fun toggleSelection(shot: ShotModel) {
        val adapter = binding.recyclerView.adapter as ShotAdapter
        adapter.isSelectionMode = true
        adapter.toggleSelection(shot.id)
        updateUI()
    }

    private fun updateUI() {
        val adapter = binding.recyclerView.adapter as? ShotAdapter
        val count = adapter?.selectedShotIds?.size ?: 0
        
        if (isSelectionMode) {
            binding.toolbarTitle.text = getString(R.string.label_selected_count, count)
            binding.toolbarSubtitle.visibility = View.GONE
            binding.statBar.visibility = View.GONE
            binding.toolbar.setNavigationIcon(R.drawable.ic_close)
            binding.toolbar.setNavigationOnClickListener { 
                exitSelectionMode()
            }
        } else {
            binding.toolbarTitle.text = getString(R.string.title_shots)
            binding.toolbarSubtitle.text = getString(R.string.label_scene_stats_subtitle, scene.number)
            binding.toolbarSubtitle.visibility = View.VISIBLE
            
            val shotCount = scene.shots.size
            binding.statBar.text = getString(
                R.string.label_scene_stats_ribbon,
                scene.environment.uppercase(Locale.getDefault()),
                scene.location.name.uppercase(Locale.getDefault()),
                scene.timeOfDay.uppercase(Locale.getDefault()),
                shotCount
            )
            binding.statBar.visibility = View.VISIBLE

            binding.toolbar.setNavigationIcon(R.drawable.ic_back)
            binding.toolbar.setNavigationOnClickListener { 
                onBackPressedDispatcher.onBackPressed()
            }
        }

        invalidateOptionsMenu()
    }

    private fun exitSelectionMode() {
        isSelectionMode = false
        val adapter = binding.recyclerView.adapter as? ShotAdapter
        adapter?.clearSelection()
        adapter?.isSelectionMode = false
        updateUI()
    }

    private fun showDeleteSelectedConfirmationDialog() {
        val adapter = binding.recyclerView.adapter as ShotAdapter
        val selectedIds = adapter.selectedShotIds.toList()
        
        val isScheduled = project.scheduledItems.any { item -> 
            item.type == ScheduleItemType.SCENE && selectedIds.contains(item.shotId)
        }

        val builder = AlertDialog.Builder(this)
        builder.setTitle(R.string.dialog_delete_shots_title)
        
        var message = getString(R.string.dialog_delete_shots_message, selectedIds.size)
        if (isScheduled) {
            message += "\n\n" + getString(R.string.dialog_delete_shots_scheduled_warning)
        }
        builder.setMessage(message)

        builder.setPositiveButton(R.string.dialog_positive_delete) { _, _ ->
            selectedIds.forEach { id ->
                val shotToDelete = scene.shots.find { it.id == id }
                if (shotToDelete != null) {
                    scene.shots.remove(shotToDelete)
                    project.scheduledItems.removeAll { it.shotId == id }
                }
            }
            app.projects.update(project)
            applyFilters()
            exitSelectionMode()
        }
        builder.setNegativeButton(R.string.dialog_negative_cancel, null)
        builder.show()
    }

    private val getClickResult =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            if (it.resultCode == RESULT_OK) {
                refreshData()
                applyFilters()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        app = application as MainApp

        if (intent.hasExtra("project_id")) {
            val projectId = intent.getLongExtra("project_id", 0L)
            project = app.projects.findById(projectId)!!
            val sceneId = intent.getLongExtra("scene_id", 0L)
            scene = project.scenes.find { it.id == sceneId }!!
            applyProjectTheme(this, project)
        }

        super.onCreate(savedInstanceState)
        binding = ActivityShotListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        updateHeader()

        val layoutManager = LinearLayoutManager(this)
        binding.recyclerView.layoutManager = layoutManager
        loadData()

        binding.fab.setOnClickListener {
            val launcherIntent = Intent(this, ShotActivity::class.java)
            launcherIntent.putExtra("scene", scene)
            launcherIntent.putExtra("project", project)
            getResult.launch(launcherIntent)
        }
    }

    override fun onResume() {
        super.onResume()
        refreshData()
        if (ie.setu.theshotlist.helpers.isThemeChanged(this, project)) {
            recreate()
        } else {
            setupFilters()
            applyFilters()
        }
    }

    private fun refreshData() {
        val projectId = intent.getLongExtra("project_id", 0L)
        project = app.projects.findById(projectId)!!
        val sceneId = intent.getLongExtra("scene_id", 0L)
        scene = project.scenes.find { it.id == sceneId }!!
        scene.shots.sortWith(shotSlateComparator)
        updateHeader()
    }

    private fun updateHeader() {
        updateUI()
    }

    private fun setupFilters() {
        val allLabel = getString(R.string.label_all)
        val shotSizes = resources.getStringArray(R.array.shot_sizes).toMutableList()
        shotSizes[0] = allLabel
        val sizeAdapter = ArrayAdapter(this, R.layout.shot_dropdown_item, shotSizes)
        binding.spinnerSizeFilter.setAdapter(sizeAdapter)
        if (binding.spinnerSizeFilter.text.isEmpty()) {
            binding.spinnerSizeFilter.setText(allLabel, false)
        }
        binding.spinnerSizeFilter.setOnItemClickListener { _, _, _, _ -> applyFilters() }

        val shotMovements = resources.getStringArray(R.array.shot_movements).toMutableList()
        shotMovements[0] = allLabel
        val movementAdapter = ArrayAdapter(this, R.layout.shot_dropdown_item, shotMovements)
        binding.spinnerMovementFilter.setAdapter(movementAdapter)
        if (binding.spinnerMovementFilter.text.isEmpty()) {
            binding.spinnerMovementFilter.setText(allLabel, false)
        }
        binding.spinnerMovementFilter.setOnItemClickListener { _, _, _, _ -> applyFilters() }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        if (isSelectionMode) {
            menuInflater.inflate(R.menu.menu_project_selection, menu)
            val adapter = binding.recyclerView.adapter as? ShotAdapter
            val count = adapter?.selectedShotIds?.size ?: 0
            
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
            menuInflater.inflate(R.menu.menu_shot_list, menu)
            
            menu.findItem(R.id.item_toggle_view)?.setIcon(
                if (isListView) R.drawable.ic_view_card else R.drawable.ic_view_list
            )

            val searchItem = menu.findItem(R.id.item_search)
            val searchView = searchItem.actionView as SearchView

            searchItem.setOnActionExpandListener(object : MenuItem.OnActionExpandListener {
                override fun onMenuItemActionExpand(item: MenuItem): Boolean {
                    binding.toolbarTitle.visibility = View.GONE
                    binding.toolbarSubtitle.visibility = View.GONE
                    return true
                }

                override fun onMenuItemActionCollapse(item: MenuItem): Boolean {
                    binding.toolbarTitle.visibility = View.VISIBLE
                    binding.toolbarSubtitle.visibility = View.VISIBLE
                    return true
                }
            })

            searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
                override fun onQueryTextSubmit(query: String?): Boolean {
                    return false
                }

                override fun onQueryTextChange(newText: String?): Boolean {
                    currentSearchText = newText ?: ""
                    applyFilters()
                    return true
                }
            })
        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.item_select_all -> {
                val adapter = binding.recyclerView.adapter as ShotAdapter
                adapter.selectAll()
                updateUI()
                true
            }
            R.id.item_delete_selected -> {
                showDeleteSelectedConfirmationDialog()
                true
            }
            R.id.item_edit_selected -> {
                val adapter = binding.recyclerView.adapter as ShotAdapter
                val selectedId = adapter.selectedShotIds.firstOrNull()
                if (selectedId != null) {
                    val shotToEdit = scene.shots.find { it.id == selectedId }
                    if (shotToEdit != null) {
                        val launcherIntent = Intent(this, ShotActivity::class.java)
                        launcherIntent.putExtra("shot_edit", shotToEdit)
                        launcherIntent.putExtra("scene", scene)
                        launcherIntent.putExtra("project", project)
                        getClickResult.launch(launcherIntent)
                        exitSelectionMode()
                    }
                }
                true
            }
            R.id.item_toggle_view -> {
                isListView = !isListView
                invalidateOptionsMenu()
                applyFilters()
                true
            }
            R.id.item_filter -> {
                toggleFilters()
                true
            }
            android.R.id.home -> {
                if (isSelectionMode) {
                    exitSelectionMode()
                } else {
                    onBackPressedDispatcher.onBackPressed()
                }
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    private fun loadData() {
        refreshData()
        applyFilters()
    }

    private fun applyFilters() {
        val allLabel = getString(R.string.label_all)
        val selectedSize = binding.spinnerSizeFilter.text.toString()
        val selectedMovement = binding.spinnerMovementFilter.text.toString()
        
        // Dynamic Sort: Industry Standard Slate Order
        val allShots = scene.shots.sortedWith(shotSlateComparator)
        val filteredList = ArrayList<ShotModel>()

        for (shot in allShots) {
            val fullShotId = "${scene.number}${shot.name}"
            val matchesSearch = fullShotId.lowercase(Locale.getDefault())
                .contains(currentSearchText.lowercase(Locale.getDefault())) ||
                shot.description.lowercase(Locale.getDefault())
                .contains(currentSearchText.lowercase(Locale.getDefault())) ||
                shot.size.lowercase(Locale.getDefault())
                .contains(currentSearchText.lowercase(Locale.getDefault())) ||
                shot.movement.lowercase(Locale.getDefault())
                .contains(currentSearchText.lowercase(Locale.getDefault()))
            
            val matchesSize = selectedSize == allLabel || selectedSize == "-" || selectedSize.isEmpty() || shot.size == selectedSize
            val matchesMovement = selectedMovement == allLabel || selectedMovement == "-" || selectedMovement.isEmpty() || shot.movement == selectedMovement

            if (matchesSearch && matchesSize && matchesMovement) {
                filteredList.add(shot)
            }
        }
        
        val adapter = binding.recyclerView.adapter as? ShotAdapter
        if (adapter == null) {
            binding.recyclerView.adapter = ShotAdapter(filteredList, this, scene.number, isListView).apply {
                this.isSelectionMode = this@ShotListActivity.isSelectionMode
            }
        } else {
            binding.recyclerView.adapter = ShotAdapter(filteredList, this, scene.number, isListView).apply {
                this.isSelectionMode = this@ShotListActivity.isSelectionMode
                adapter.selectedShotIds.forEach { this.selectedShotIds.add(it) }
            }
        }
    }

    private fun toggleFilters() {
        val allLabel = getString(R.string.label_all)
        if (binding.filterLayout.isGone) {
            binding.filterLayout.visibility = View.VISIBLE
        } else {
            binding.filterLayout.visibility = View.GONE
            binding.spinnerSizeFilter.setText(allLabel, false)
            binding.spinnerMovementFilter.setText(allLabel, false)
            applyFilters()
        }
    }

    private val getResult =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            if (it.resultCode == RESULT_OK) {
                refreshData()
                applyFilters()
            }
        }
}
