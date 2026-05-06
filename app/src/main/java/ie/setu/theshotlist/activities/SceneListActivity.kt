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
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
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
    private var isSelectionMode = false
    private lateinit var itemTouchHelper: ItemTouchHelper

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

        itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(ItemTouchHelper.UP or ItemTouchHelper.DOWN, 0) {
            override fun onMove(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder): Boolean {
                val adapter = recyclerView.adapter as SceneAdapter
                val fromPos = viewHolder.bindingAdapterPosition
                val toPos = target.bindingAdapterPosition
                adapter.onItemMove(fromPos, toPos)
                project.scenes.forEachIndexed { index, s -> s.number = index + 1 }
                app.projects.update(project)
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {}

            override fun clearView(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder) {
                super.clearView(recyclerView, viewHolder)
                project.scenes.forEachIndexed { index, s -> s.number = index + 1 }
                (recyclerView.adapter as? SceneAdapter)?.notifyDataSetChanged()
                app.projects.update(project)
            }

            override fun isLongPressDragEnabled(): Boolean {
                return false
            }
        })
        itemTouchHelper.attachToRecyclerView(binding.recyclerView)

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

    override fun onStartDrag(viewHolder: RecyclerView.ViewHolder) {
        itemTouchHelper.startDrag(viewHolder)
    }

    private fun toggleSelection(scene: SceneModel) {
        val adapter = binding.recyclerView.adapter as SceneAdapter
        adapter.isSelectionMode = true
        adapter.toggleSelection(scene.id)
        updateUI()
    }

    private fun updateUI() {
        val adapter = binding.recyclerView.adapter as SceneAdapter
        val count = adapter.selectedSceneIds.size
        
        if (isSelectionMode) {
            binding.toolbarTitle.text = getString(R.string.label_selected_count, count)
            binding.toolbarSubtitle.visibility = android.view.View.GONE
            binding.toolbar.setNavigationIcon(R.drawable.ic_close)
            binding.toolbar.setNavigationOnClickListener { 
                exitSelectionMode()
            }
        } else {
            binding.toolbarTitle.text = getString(R.string.title_activity_scenes)
            binding.toolbarSubtitle.text = project.title
            binding.toolbarSubtitle.visibility = android.view.View.VISIBLE
            binding.toolbar.setNavigationIcon(R.drawable.ic_back)
            binding.toolbar.setNavigationOnClickListener { 
                finish()
            }
        }

        invalidateOptionsMenu()
    }

    private fun exitSelectionMode() {
        isSelectionMode = false
        val adapter = binding.recyclerView.adapter as SceneAdapter
        adapter.clearSelection()
        adapter.isSelectionMode = false
        updateUI()
    }

    private fun showDeleteSelectedConfirmationDialog() {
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
            project.scenes.forEachIndexed { index, s -> s.number = index + 1 }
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
        binding.toolbarSubtitle.text = project.title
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
                it.description.lowercase().contains(currentSearchText.lowercase()) ||
                it.location.name.lowercase().contains(currentSearchText.lowercase()) ||
                it.environment.lowercase().contains(currentSearchText.lowercase()) ||
                it.timeOfDay.lowercase().contains(currentSearchText.lowercase())
            }
            showScenes(filteredScenes)
        }
    }

    fun showScenes(scenes: List<SceneModel>) {
        binding.recyclerView.adapter = SceneAdapter(scenes, this)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        if (isSelectionMode) {
            menuInflater.inflate(R.menu.menu_project_selection, menu)
            val adapter = binding.recyclerView.adapter as SceneAdapter
            val count = adapter.selectedSceneIds.size
            
            menu.findItem(R.id.item_select_all)?.let { item ->
                if (count == adapter.itemCount && count > 0) {
                    item.setIcon(R.drawable.ic_deselect_all)
                } else {
                    item.setIcon(R.drawable.ic_select_all)
                }
            }
            menu.findItem(R.id.item_delete_selected)?.isEnabled = count > 0
        } else {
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
            R.id.item_edit_project -> {
                val launcherIntent = Intent(this, ProjectActivity::class.java)
                launcherIntent.putExtra("project_edit", project)
                launcherIntent.putExtra("edit_mode", true)
                getResult.launch(launcherIntent)
                true
            }
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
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
