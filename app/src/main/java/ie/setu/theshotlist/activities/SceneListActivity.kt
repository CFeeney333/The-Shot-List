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
import com.google.android.material.snackbar.Snackbar
import ie.setu.theshotlist.models.ScheduleItemModel
import ie.setu.theshotlist.models.ScheduleItemType
import ie.setu.theshotlist.models.ShootDayModel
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
                finish()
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
        updateUI()
    }

    private fun loadScenes() {
        refreshProject()
        val allScenes = project.scenes.sortedBy { it.number }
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
        binding.recyclerView.adapter = SceneAdapter(scenes, this, isListView)
    }

    private fun showDayPickerDialog() {
        val adapter = binding.recyclerView.adapter as? SceneAdapter ?: return
        val selectedIds = adapter.selectedSceneIds.toList()
        if (selectedIds.isEmpty()) return

        if (project.schedule.isEmpty()) {
            Snackbar.make(binding.root, "No shoot days created yet. Go to Schedule to add one.", Snackbar.LENGTH_LONG).show()
            return
        }

        val dayStrings = project.schedule.mapIndexed { index, day ->
            val sdf = java.text.SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            "Day ${index + 1} - ${sdf.format(day.date)}"
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle(R.string.title_select_day)
            .setItems(dayStrings) { _, which ->
                val targetDay = project.schedule[which]
                scheduleScenes(selectedIds, targetDay)
            }
            .setNegativeButton(R.string.dialog_negative_cancel, null)
            .show()
    }

    private fun scheduleScenes(sceneIds: List<Long>, targetDay: ShootDayModel) {
        var timestamp = System.currentTimeMillis()
        sceneIds.forEach { sceneId ->
            val scene = project.scenes.find { it.id == sceneId }
            scene?.shots?.forEach { shot ->
                val newItem = ScheduleItemModel(
                    id = timestamp++,
                    shootDayId = targetDay.id,
                    type = ScheduleItemType.SCENE,
                    sceneId = sceneId,
                    shotId = shot.id
                )
                project.scheduledItems.add(newItem)
            }
        }
        app.projects.update(project)
        exitSelectionMode()
        Snackbar.make(binding.root, "Scheduled ${sceneIds.size} scenes for Day ${project.schedule.indexOf(targetDay) + 1}", Snackbar.LENGTH_LONG).show()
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
            menu.findItem(R.id.item_schedule_selected)?.let {
                it.isVisible = true
                it.isEnabled = count > 0
            }
        } else {
            menuInflater.inflate(R.menu.menu_scene_list, menu)
            
            menu.findItem(R.id.item_toggle_view)?.setIcon(
                if (isListView) R.drawable.ic_view_card else R.drawable.ic_view_list
            )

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
            R.id.item_schedule_selected -> {
                showDayPickerDialog()
                true
            }
            R.id.item_toggle_view -> {
                isListView = !isListView
                invalidateOptionsMenu()
                loadScenes()
                true
            }
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
