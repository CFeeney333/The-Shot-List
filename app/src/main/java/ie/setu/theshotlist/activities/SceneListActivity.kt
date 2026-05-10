package ie.setu.theshotlist.activities

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.appcompat.widget.SearchView
import ie.setu.theshotlist.R
import ie.setu.theshotlist.adapters.SceneAdapter
import ie.setu.theshotlist.adapters.SceneListener
import ie.setu.theshotlist.databinding.ActivitySceneListBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.models.SceneModel
import ie.setu.theshotlist.models.ScheduleItemType
import ie.setu.theshotlist.helpers.applyProjectTheme
import java.util.Locale

class SceneListActivity : AppCompatActivity(), SceneListener {

    lateinit var app: MainApp
    private lateinit var binding: ActivitySceneListBinding
    private var currentSearchText: String = ""

    private var projectId: Long = 0L
    private var project = ProjectModel()
    private var isSelectionMode = false
    private var isListView = true

    override fun onCreate(savedInstanceState: Bundle?) {
        app = application as MainApp

        if (intent.hasExtra("project_id")) {
            projectId = intent.getLongExtra("project_id", 0L)
            project = app.projects.findById(projectId)!!
            applyProjectTheme(this, project)
        }

        super.onCreate(savedInstanceState)
        binding = ActivitySceneListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        updateHeader()

        val layoutManager = LinearLayoutManager(this)
        binding.recyclerView.layoutManager = layoutManager
        loadScenes()

        binding.fab.setOnClickListener {
            val launcherIntent = Intent(this, SceneActivity::class.java)
            launcherIntent.putExtra("project", project)
            getResult.launch(launcherIntent)
        }
    }

    override fun onSceneClick(scene: SceneModel) {
        if (isSelectionMode) {
            toggleSelection(scene)
        } else {
            val launcherIntent = Intent(this, ShotListActivity::class.java)
            launcherIntent.putExtra("project_id", project.id)
            launcherIntent.putExtra("scene_id", scene.id)
            getClickResult.launch(launcherIntent)
        }
    }

    override fun onSceneLongClick(scene: SceneModel) {
        if (!isSelectionMode) {
            isSelectionMode = true
            invalidateOptionsMenu()
        }
        toggleSelection(scene)
    }

    private fun toggleSelection(scene: SceneModel) {
        val adapter = binding.recyclerView.adapter as SceneAdapter
        adapter.isSelectionMode = true
        adapter.toggleSelection(scene.id)
        updateUI()
    }

    private fun updateUI() {
        val adapter = binding.recyclerView.adapter as? SceneAdapter
        val count = adapter?.selectedSceneIds?.size ?: 0
        
        if (isSelectionMode) {
            binding.toolbarTitle.text = getString(R.string.label_selected_count, count)
            binding.toolbarSubtitle.visibility = android.view.View.GONE
            binding.statBar.visibility = android.view.View.GONE
            binding.toolbar.setNavigationIcon(R.drawable.ic_close)
            binding.toolbar.setNavigationOnClickListener { 
                exitSelectionMode()
            }
        } else {
            binding.toolbarTitle.text = getString(R.string.title_activity_scenes)
            binding.toolbarSubtitle.text = project.title
            binding.toolbarSubtitle.visibility = android.view.View.VISIBLE
            
            val sceneCount = project.scenes.size
            val shotCount = project.scenes.sumOf { it.shots.size }
            binding.statBar.text = getString(R.string.label_project_stats_ribbon, sceneCount, shotCount)
            binding.statBar.visibility = android.view.View.VISIBLE

            binding.toolbar.setNavigationIcon(R.drawable.ic_back)
            binding.toolbar.setNavigationOnClickListener { 
                onBackPressedDispatcher.onBackPressed()
            }
        }

        invalidateOptionsMenu()
    }

    private fun exitSelectionMode() {
        isSelectionMode = false
        val adapter = binding.recyclerView.adapter as? SceneAdapter
        adapter?.clearSelection()
        adapter?.isSelectionMode = false
        updateUI()
    }

    private fun showDeleteSelectedConfirmationDialog() {
        val adapter = binding.recyclerView.adapter as SceneAdapter
        val selectedIds = adapter.selectedSceneIds.toList()
        
        val isScheduled = project.scheduledItems.any { item -> 
            item.type == ScheduleItemType.SCENE && selectedIds.contains(item.sceneId)
        }

        val builder = AlertDialog.Builder(this)
        builder.setTitle(R.string.dialog_delete_scenes_title)
        
        var message = getString(R.string.dialog_delete_scenes_message, selectedIds.size)
        if (isScheduled) {
            message += "\n\n" + getString(R.string.dialog_delete_scenes_scheduled_warning)
        }
        builder.setMessage(message)

        builder.setPositiveButton(R.string.dialog_positive_delete) { _, _ ->
            selectedIds.forEach { id ->
                val sceneToDelete = project.scenes.find { it.id == id }
                if (sceneToDelete != null) {
                    project.scenes.remove(sceneToDelete)
                    project.scheduledItems.removeAll { it.sceneId == id }
                }
            }
            app.projects.update(project)
            loadScenes()
            exitSelectionMode()
        }
        builder.setNegativeButton(R.string.dialog_negative_cancel, null)
        builder.show()
    }

    private val getResult =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            if (it.resultCode == RESULT_OK) {
                refreshProject()
                loadScenes()
            }
        }

    private val getClickResult =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            refreshProject()
            loadScenes()
        }

    override fun onResume() {
        super.onResume()
        refreshProject()
        if (ie.setu.theshotlist.helpers.isThemeChanged(this, project)) {
            recreate()
        } else {
            loadScenes()
        }
    }

    private fun refreshProject() {
        project = app.projects.findById(projectId) ?: ProjectModel()
        updateHeader()
    }

    private fun updateHeader() {
        updateUI()
    }

    private fun loadScenes() {
        val allScenes = project.scenes.sortedBy { it.number }
        val filteredScenes = if (currentSearchText.isEmpty()) {
            allScenes
        } else {
            allScenes.filter {
                "Scene ${it.number}".lowercase().contains(currentSearchText.lowercase()) ||
                it.description.lowercase().contains(currentSearchText.lowercase()) ||
                it.location.name.lowercase().contains(currentSearchText.lowercase()) ||
                it.environment.lowercase().contains(currentSearchText.lowercase()) ||
                it.timeOfDay.lowercase().contains(currentSearchText.lowercase())
            }
        }

        val adapter = binding.recyclerView.adapter as? SceneAdapter
        if (adapter == null) {
            binding.recyclerView.adapter = SceneAdapter(filteredScenes, this, isListView).apply {
                this.isSelectionMode = this@SceneListActivity.isSelectionMode
            }
        } else {
            binding.recyclerView.adapter = SceneAdapter(filteredScenes, this, isListView).apply {
                this.isSelectionMode = this@SceneListActivity.isSelectionMode
                adapter.selectedSceneIds.forEach { this.selectedSceneIds.add(it) }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        if (isSelectionMode) {
            menuInflater.inflate(R.menu.menu_project_selection, menu)
            val adapter = binding.recyclerView.adapter as? SceneAdapter
            val count = adapter?.selectedSceneIds?.size ?: 0
            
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
            menuInflater.inflate(R.menu.menu_scene_list, menu)
            
            menu.findItem(R.id.item_toggle_view)?.setIcon(
                if (isListView) R.drawable.ic_view_card else R.drawable.ic_view_list
            )

            val searchItem = menu.findItem(R.id.item_search_scenes)
            val searchView = searchItem.actionView as SearchView

            searchItem.setOnActionExpandListener(object : MenuItem.OnActionExpandListener {
                override fun onMenuItemActionExpand(item: MenuItem): Boolean {
                    binding.toolbarTitle.visibility = android.view.View.GONE
                    binding.toolbarSubtitle.visibility = android.view.View.GONE
                    return true
                }

                override fun onMenuItemActionCollapse(item: MenuItem): Boolean {
                    binding.toolbarTitle.visibility = android.view.View.VISIBLE
                    binding.toolbarSubtitle.visibility = android.view.View.VISIBLE
                    return true
                }
            })

            searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
                override fun onQueryTextSubmit(query: String?): Boolean {
                    return false
                }

                override fun onQueryTextChange(newText: String?): Boolean {
                    currentSearchText = newText ?: ""
                    loadScenes()
                    return true
                }
            })
        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.item_select_all -> {
                val adapter = binding.recyclerView.adapter as SceneAdapter
                adapter.selectAll()
                updateUI()
                true
            }
            R.id.item_delete_selected -> {
                showDeleteSelectedConfirmationDialog()
                true
            }
            R.id.item_edit_selected -> {
                val adapter = binding.recyclerView.adapter as SceneAdapter
                val selectedId = adapter.selectedSceneIds.firstOrNull()
                if (selectedId != null) {
                    val sceneToEdit = project.scenes.find { it.id == selectedId }
                    if (sceneToEdit != null) {
                        val launcherIntent = Intent(this, SceneActivity::class.java)
                        launcherIntent.putExtra("scene_edit", sceneToEdit)
                        launcherIntent.putExtra("project", project)
                        getResult.launch(launcherIntent)
                        exitSelectionMode()
                    }
                }
                true
            }
            R.id.item_toggle_view -> {
                isListView = !isListView
                invalidateOptionsMenu()
                loadScenes()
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
}
