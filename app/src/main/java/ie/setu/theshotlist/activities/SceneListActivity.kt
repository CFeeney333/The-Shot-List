package ie.setu.theshotlist.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.view.ActionMode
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

class SceneListActivity : AppCompatActivity(), SceneListener {

    lateinit var app: MainApp
    private lateinit var binding: ActivitySceneListBinding
    private var currentSearchText: String = ""

    private var projectId: Long = 0L
    private var project = ProjectModel()
    private var actionMode: ActionMode? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySceneListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        app = application as MainApp

        if (intent.hasExtra("project_id")) {
            projectId = intent.getLongExtra("project_id", 0L)
            project = app.projects.findById(projectId)!!
        }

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
        if (actionMode != null) {
            toggleSelection(scene)
        } else {
            val launcherIntent = Intent(this, ShotListActivity::class.java)
            launcherIntent.putExtra("project_id", project.id)
            launcherIntent.putExtra("scene_id", scene.id)
            getClickResult.launch(launcherIntent)
        }
    }

    override fun onSceneLongClick(scene: SceneModel) {
        if (actionMode == null) {
            actionMode = startSupportActionMode(actionModeCallback)
        }
        toggleSelection(scene)
    }

    private fun toggleSelection(scene: SceneModel) {
        val adapter = binding.recyclerView.adapter as SceneAdapter
        adapter.isSelectionMode = true
        adapter.toggleSelection(scene.id)
        updateActionModeUI()
    }

    private fun updateActionModeUI() {
        val adapter = binding.recyclerView.adapter as SceneAdapter
        val count = adapter.selectedSceneIds.size
        
        if (count == 0 && adapter.isSelectionMode) {
            actionMode?.title = getString(R.string.label_selected_count, 0)
        } else if (count == 0) {
            actionMode?.finish()
            return
        } else {
            actionMode?.title = getString(R.string.label_selected_count, count)
        }

        actionMode?.menu?.findItem(R.id.item_select_all)?.let { item ->
            if (count == adapter.itemCount && count > 0) {
                item.setIcon(R.drawable.ic_deselect_all)
                item.setTitle(R.string.label_all)
            } else {
                item.setIcon(R.drawable.ic_select_all)
                item.setTitle(R.string.label_all)
            }
        }
        
        actionMode?.menu?.findItem(R.id.item_delete_selected)?.isEnabled = count > 0
    }

    private val actionModeCallback = object : ActionMode.Callback {
        override fun onCreateActionMode(mode: ActionMode, menu: Menu): Boolean {
            supportActionBar?.setDisplayHomeAsUpEnabled(false)
            val inflater = mode.menuInflater
            inflater.inflate(R.menu.menu_project_selection, menu)
            return true
        }

        override fun onPrepareActionMode(mode: ActionMode, menu: Menu): Boolean {
            updateActionModeUI()
            return true
        }

        override fun onActionItemClicked(mode: ActionMode, item: MenuItem): Boolean {
            return when (item.itemId) {
                R.id.item_select_all -> {
                    val adapter = binding.recyclerView.adapter as SceneAdapter
                    adapter.selectAll()
                    updateActionModeUI()
                    true
                }
                R.id.item_delete_selected -> {
                    showDeleteSelectedConfirmationDialog(mode)
                    true
                }
                else -> false
            }
        }

        override fun onDestroyActionMode(mode: ActionMode) {
            supportActionBar?.setDisplayHomeAsUpEnabled(true)
            val adapter = binding.recyclerView.adapter as SceneAdapter
            adapter.clearSelection()
            actionMode = null
        }
    }

    private fun showDeleteSelectedConfirmationDialog(mode: ActionMode) {
        val adapter = binding.recyclerView.adapter as SceneAdapter
        val selectedIds = adapter.selectedSceneIds.toList()
        
        val builder = AlertDialog.Builder(this)
        builder.setTitle(R.string.dialog_delete_scenes_title)
        builder.setMessage(getString(R.string.dialog_delete_scenes_message, selectedIds.size))
        builder.setPositiveButton(R.string.dialog_positive_delete) { _, _ ->
            selectedIds.forEach { id ->
                val sceneToDelete = project.scenes.find { it.id == id }
                if (sceneToDelete != null) {
                    project.scenes.remove(sceneToDelete)
                }
            }
            app.projects.update(project)
            loadScenes()
            mode.finish()
        }
        builder.setNegativeButton(R.string.dialog_negative_cancel, null)
        builder.show()
    }

    private val getResult =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            if (it.resultCode == RESULT_OK) {
                loadScenes()
            }
        }

    private val getClickResult =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            loadScenes()
        }

    override fun onResume() {
        super.onResume()
        refreshProject()
        loadScenes()
    }

    private fun refreshProject() {
        project = app.projects.findById(projectId) ?: ProjectModel()
        updateHeader()
    }

    private fun updateHeader() {
        binding.projectHeaderTitle.text = project.title
        binding.projectHeaderDescription.text = project.description
        
        val sceneCount = project.scenes.size
        val shotCount = project.scenes.sumOf { it.shots.size }
        binding.projectHeaderStats.text = getString(R.string.label_project_stats, sceneCount, shotCount)
    }

    private fun loadScenes() {
        refreshProject()
        val allScenes = project.scenes
        if (currentSearchText.isEmpty()) {
            showScenes(allScenes)
        } else {
            val filteredScenes = allScenes.filter {
                it.name.lowercase().contains(currentSearchText.lowercase()) ||
                it.description.lowercase().contains(currentSearchText.lowercase()) ||
                it.location.lowercase().contains(currentSearchText.lowercase())
            }
            showScenes(filteredScenes)
        }
    }

    fun showScenes(scenes: List<SceneModel>) {
        binding.recyclerView.adapter = SceneAdapter(scenes, this)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_scene_list, menu)
        val searchItem = menu.findItem(R.id.item_search_scenes)
        val searchView = searchItem.actionView as SearchView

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
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.item_edit_project -> {
                val launcherIntent = Intent(this, ProjectActivity::class.java)
                launcherIntent.putExtra("project_edit", project)
                launcherIntent.putExtra("edit_mode", true)
                getResult.launch(launcherIntent)
            }
            R.id.item_deleteAll -> {
                showDeleteAllConfirmationDialog()
            }
            android.R.id.home -> {
                finish()
            }
        }
        return super.onOptionsItemSelected(item)
    }

    private fun showDeleteAllConfirmationDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle(R.string.dialog_title_delete_all_scenes)
        builder.setMessage(R.string.dialog_message_delete_all_scenes)
        builder.setPositiveButton(R.string.dialog_positive_delete) { _, _ ->
            project.scenes.clear()
            app.projects.update(project)
            loadScenes()
        }
        builder.setNegativeButton(R.string.dialog_negative_cancel, null)
        builder.show()
    }
}
