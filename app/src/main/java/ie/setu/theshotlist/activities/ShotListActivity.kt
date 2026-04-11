package ie.setu.theshotlist.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.view.ActionMode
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
import ie.setu.theshotlist.models.ProjectModel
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
    private var actionMode: ActionMode? = null

    override fun onShotClick(shot: ShotModel) {
        if (actionMode != null) {
            toggleSelection(shot)
        } else {
            val launcherIntent = Intent(this, ShotActivity::class.java)
            launcherIntent.putExtra("shot_edit", shot)
            launcherIntent.putExtra("scene", scene)
            launcherIntent.putExtra("project", project)
            getClickResult.launch(launcherIntent)
        }
    }

    override fun onShotLongClick(shot: ShotModel) {
        if (actionMode == null) {
            actionMode = startSupportActionMode(actionModeCallback)
        }
        toggleSelection(shot)
    }

    private fun toggleSelection(shot: ShotModel) {
        val adapter = binding.recyclerView.adapter as ShotAdapter
        adapter.isSelectionMode = true
        adapter.toggleSelection(shot.id)
        updateActionModeUI()
    }

    private fun updateActionModeUI() {
        val adapter = binding.recyclerView.adapter as ShotAdapter
        val count = adapter.selectedShotIds.size
        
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
                    val adapter = binding.recyclerView.adapter as ShotAdapter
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
            val adapter = binding.recyclerView.adapter as ShotAdapter
            adapter.clearSelection()
            actionMode = null
        }
    }

    private fun showDeleteSelectedConfirmationDialog(mode: ActionMode) {
        val adapter = binding.recyclerView.adapter as ShotAdapter
        val selectedIds = adapter.selectedShotIds.toList()
        
        val builder = AlertDialog.Builder(this)
        builder.setTitle(R.string.dialog_delete_shots_title)
        builder.setMessage(getString(R.string.dialog_delete_shots_message, selectedIds.size))
        builder.setPositiveButton(R.string.dialog_positive_delete) { _, _ ->
            selectedIds.forEach { id ->
                val shotToDelete = scene.shots.find { it.id == id }
                if (shotToDelete != null) {
                    scene.shots.remove(shotToDelete)
                }
            }
            app.projects.update(project)
            applyFilters()
            mode.finish()
        }
        builder.setNegativeButton(R.string.dialog_negative_cancel, null)
        builder.show()
    }

    private val getClickResult =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            if (it.resultCode == RESULT_OK) {
                applyFilters()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShotListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        app = application as MainApp

        if (intent.hasExtra("project_id")) {
            val projectId = intent.getLongExtra("project_id", 0L)
            project = app.projects.findById(projectId)!!
            val sceneId = intent.getLongExtra("scene_id", 0L)
            scene = project.scenes.find { it.id == sceneId }!!
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        updateHeader()

        val layoutManager = LinearLayoutManager(this)
        binding.recyclerView.layoutManager = layoutManager
        binding.recyclerView.adapter = ShotAdapter(scene.shots, this)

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
        setupFilters()
        applyFilters()
    }

    private fun refreshData() {
        if (intent.hasExtra("project")) {
            project = intent.extras?.getParcelable("project")!!
        } else if (intent.hasExtra("project_id")) {
            val projectId = intent.getLongExtra("project_id", 0L)
            project = app.projects.findById(projectId)!!
        }
        
        val sceneId = intent.getLongExtra("scene_id", 0L)
        scene = project.scenes.find { it.id == sceneId }!!
        updateHeader()
    }

    private fun updateHeader() {
        binding.sceneHeaderName.text = scene.name
        binding.sceneHeaderDescription.text = scene.description
        val shotCount = scene.shots.size
        binding.sceneHeaderLocation.text = getString(R.string.label_sceneLocation, scene.environment.uppercase(), scene.location.uppercase(), scene.timeOfDay.uppercase())
        binding.sceneHeaderStats.text = getString(R.string.label_shotCount, shotCount)
    }

    private fun setupFilters() {
        val allLabel = getString(R.string.label_all)
        val shotSizes = resources.getStringArray(R.array.shot_sizes).toMutableList()
        shotSizes[0] = allLabel
        val sizeAdapter = ArrayAdapter(this, R.layout.shot_dropdown_item, shotSizes)
        binding.spinnerSizeFilter.setAdapter(sizeAdapter)
        // Ensure the text is set without filtering the adapter list
        if (binding.spinnerSizeFilter.text.isEmpty()) {
            binding.spinnerSizeFilter.setText(allLabel, false)
        }
        binding.spinnerSizeFilter.setOnItemClickListener { _, _, _, _ -> applyFilters() }

        val shotMovements = resources.getStringArray(R.array.shot_movements).toMutableList()
        shotMovements[0] = allLabel
        val movementAdapter = ArrayAdapter(this, R.layout.shot_dropdown_item, shotMovements)
        binding.spinnerMovementFilter.setAdapter(movementAdapter)
        // Ensure the text is set without filtering the adapter list
        if (binding.spinnerMovementFilter.text.isEmpty()) {
            binding.spinnerMovementFilter.setText(allLabel, false)
        }
        binding.spinnerMovementFilter.setOnItemClickListener { _, _, _, _ -> applyFilters() }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_shot_list, menu)
        val searchItem = menu.findItem(R.id.item_search)
        val searchView = searchItem.actionView as SearchView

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

        return super.onCreateOptionsMenu(menu)
    }

    private fun applyFilters() {
        val allLabel = getString(R.string.label_all)
        val selectedSize = binding.spinnerSizeFilter.text.toString()
        val selectedMovement = binding.spinnerMovementFilter.text.toString()
        
        val allShots = scene.shots
        val filteredList = ArrayList<ShotModel>()

        for (shot in allShots) {
            val matchesSearch = shot.name.lowercase(Locale.getDefault())
                .contains(currentSearchText.lowercase(Locale.getDefault()))
            
            val matchesSize = selectedSize == allLabel || selectedSize == "-" || selectedSize.isEmpty() || shot.size == selectedSize
            val matchesMovement = selectedMovement == allLabel || selectedMovement == "-" || selectedMovement.isEmpty() || shot.movement == selectedMovement

            if (matchesSearch && matchesSize && matchesMovement) {
                filteredList.add(shot)
            }
        }
        
        (binding.recyclerView.adapter as ShotAdapter).filterList(filteredList)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.item_edit_scene -> {
                val launcherIntent = Intent(this, SceneActivity::class.java)
                launcherIntent.putExtra("scene_edit", scene)
                launcherIntent.putExtra("project", project)
                getResult.launch(launcherIntent)
            }
            R.id.item_delete_scene -> {
                showDeleteSceneConfirmationDialog()
            }
            R.id.item_filter -> {
                toggleFilters()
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

    private fun showDeleteSceneConfirmationDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle(R.string.dialog_title_delete_scene)
        builder.setMessage(R.string.dialog_message_delete_scene)
        builder.setPositiveButton(R.string.dialog_positive_delete) { _, _ ->
            project.scenes.remove(scene)
            app.projects.update(project)
            finish()
        }
        builder.setNegativeButton(R.string.dialog_negative_cancel, null)
        builder.show()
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

    private fun showDeleteAllConfirmationDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle(R.string.dialog_title_delete_all)
        builder.setMessage(R.string.dialog_message_delete_all)
        builder.setPositiveButton(R.string.dialog_positive_delete) { _, _ ->
            scene.shots.clear()
            app.projects.update(project)
            applyFilters()
        }
        builder.setNegativeButton(R.string.dialog_negative_cancel, null)
        builder.show()
    }

    private val getResult =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            if (it.resultCode == RESULT_OK) {
                applyFilters()
            }
        }
}
