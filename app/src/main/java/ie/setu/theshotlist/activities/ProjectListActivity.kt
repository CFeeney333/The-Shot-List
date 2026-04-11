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
import ie.setu.theshotlist.adapters.ProjectAdapter
import ie.setu.theshotlist.adapters.ProjectListener
import ie.setu.theshotlist.databinding.ActivityProjectListBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.ProjectModel

class ProjectListActivity : AppCompatActivity(), ProjectListener {

    lateinit var app: MainApp
    private lateinit var binding: ActivityProjectListBinding
    private var currentSearchText: String = ""
    private var actionMode: ActionMode? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProjectListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        app = application as MainApp

        val layoutManager = LinearLayoutManager(this)
        binding.recyclerView.layoutManager = layoutManager
        loadProjects()

        binding.fab.setOnClickListener {
            val launcherIntent = Intent(this, ProjectActivity::class.java)
            getResult.launch(launcherIntent)
        }
    }

    override fun onProjectClick(project: ProjectModel) {
        if (actionMode != null) {
            toggleSelection(project)
        } else {
            val launcherIntent = Intent(this, SceneListActivity::class.java)
            launcherIntent.putExtra("project_id", project.id)
            getClickResult.launch(launcherIntent)
        }
    }

    override fun onProjectLongClick(project: ProjectModel) {
        if (actionMode == null) {
            actionMode = startSupportActionMode(actionModeCallback)
        }
        toggleSelection(project)
    }

    private fun toggleSelection(project: ProjectModel) {
        val adapter = binding.recyclerView.adapter as ProjectAdapter
        adapter.isSelectionMode = true
        adapter.toggleSelection(project.id)
        updateActionModeUI()
    }

    private fun updateActionModeUI() {
        val adapter = binding.recyclerView.adapter as ProjectAdapter
        val count = adapter.selectedProjectIds.size
        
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
                    val adapter = binding.recyclerView.adapter as ProjectAdapter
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
            val adapter = binding.recyclerView.adapter as ProjectAdapter
            adapter.clearSelection()
            actionMode = null
        }
    }

    private fun showDeleteSelectedConfirmationDialog(mode: ActionMode) {
        val adapter = binding.recyclerView.adapter as ProjectAdapter
        val selectedIds = adapter.selectedProjectIds.toList()
        
        val builder = AlertDialog.Builder(this)
        builder.setTitle(R.string.dialog_delete_projects_title)
        builder.setMessage(getString(R.string.dialog_delete_projects_message, selectedIds.size))
        builder.setPositiveButton(R.string.dialog_positive_delete) { _, _ ->
            selectedIds.forEach { id ->
                val projectToDelete = app.projects.findAll().find { it.id == id }
                if (projectToDelete != null) {
                    app.projects.delete(projectToDelete)
                }
            }
            loadProjects()
            mode.finish()
        }
        builder.setNegativeButton(R.string.dialog_negative_cancel, null)
        builder.show()
    }

    fun onProjectEditClick(project: ProjectModel) {
        val launcherIntent = Intent(this, ProjectActivity::class.java)
        launcherIntent.putExtra("project_edit", project)
        getResult.launch(launcherIntent)
    }

    private val getResult =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            if (it.resultCode == RESULT_OK) {
                loadProjects()
            }
        }

    private val getClickResult =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            loadProjects()
        }

    private fun loadProjects() {
        val allProjects = app.projects.findAll()
        if (currentSearchText.isEmpty()) {
            showProjects(allProjects)
        } else {
            val filteredProjects = allProjects.filter {
                it.title.lowercase().contains(currentSearchText.lowercase()) ||
                it.description.lowercase().contains(currentSearchText.lowercase())
            }
            showProjects(filteredProjects)
        }
    }

    fun showProjects(projects: List<ProjectModel>) {
        binding.recyclerView.adapter = ProjectAdapter(projects, this)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_project_list, menu)
        val searchItem = menu.findItem(R.id.item_search_projects)
        val searchView = searchItem.actionView as SearchView

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                currentSearchText = newText ?: ""
                loadProjects()
                return true
            }
        })
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.item_deleteAll -> {
                showDeleteAllConfirmationDialog()
            }
        }
        return super.onOptionsItemSelected(item)
    }

    private fun showDeleteAllConfirmationDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle(R.string.dialog_title_delete_all_projects)
        builder.setMessage(R.string.dialog_message_delete_all_projects)
        builder.setPositiveButton(R.string.dialog_positive_delete) { _, _ ->
            app.projects.deleteAll()
            loadProjects()
        }
        builder.setNegativeButton(R.string.dialog_negative_cancel, null)
        builder.show()
    }
}
