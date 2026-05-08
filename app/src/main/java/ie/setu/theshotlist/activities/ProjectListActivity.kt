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
    private var isSelectionMode = false
    private var isListView = true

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
        if (isSelectionMode) {
            toggleSelection(project)
        } else {
            project.lastOpened = System.currentTimeMillis()
            app.projects.update(project)
            val launcherIntent = Intent(this, ProjectDashboardActivity::class.java)
            launcherIntent.putExtra("project_id", project.id)
            getClickResult.launch(launcherIntent)
        }
    }

    override fun onProjectLongClick(project: ProjectModel) {
        if (!isSelectionMode) {
            isSelectionMode = true
            invalidateOptionsMenu()
        }
        toggleSelection(project)
    }

    private fun toggleSelection(project: ProjectModel) {
        val adapter = binding.recyclerView.adapter as ProjectAdapter
        adapter.isSelectionMode = true
        adapter.toggleSelection(project.id)
        updateUI()
    }

    private fun updateUI() {
        val adapter = binding.recyclerView.adapter as? ProjectAdapter
        val count = adapter?.selectedProjectIds?.size ?: 0
        
        if (isSelectionMode) {
            binding.toolbarTitle.text = getString(R.string.label_selected_count, count)
            binding.toolbarSubtitle.visibility = android.view.View.GONE
            binding.toolbar.setNavigationIcon(R.drawable.ic_close)
            binding.toolbar.setNavigationOnClickListener { 
                exitSelectionMode()
            }
        } else {
            binding.toolbarTitle.text = getString(R.string.title_projects)
            binding.toolbarSubtitle.visibility = android.view.View.VISIBLE
            binding.toolbarSubtitle.text = getString(R.string.app_name)
            binding.toolbar.navigationIcon = null
        }

        invalidateOptionsMenu()
    }

    private fun exitSelectionMode() {
        isSelectionMode = false
        val adapter = binding.recyclerView.adapter as? ProjectAdapter
        adapter?.clearSelection()
        adapter?.isSelectionMode = false
        updateUI()
    }

    private fun showDeleteSelectedConfirmationDialog() {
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
            exitSelectionMode()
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
        binding.recyclerView.adapter = ProjectAdapter(projects, this, isListView)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        if (isSelectionMode) {
            menuInflater.inflate(R.menu.menu_project_selection, menu)
            val adapter = binding.recyclerView.adapter as ProjectAdapter
            val count = adapter.selectedProjectIds.size
            
            menu.findItem(R.id.item_select_all)?.let { item ->
                if (count == adapter.itemCount && count > 0) {
                    item.setIcon(R.drawable.ic_deselect_all)
                } else {
                    item.setIcon(R.drawable.ic_select_all)
                }
            }
            menu.findItem(R.id.item_edit_selected)?.isVisible = count == 1
            menu.findItem(R.id.item_delete_selected)?.isEnabled = count > 0
        } else {
            menuInflater.inflate(R.menu.menu_project_list, menu)

            menu.findItem(R.id.item_toggle_view)?.setIcon(
                if (isListView) R.drawable.ic_view_card else R.drawable.ic_view_list
            )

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
        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.item_select_all -> {
                val adapter = binding.recyclerView.adapter as ProjectAdapter
                adapter.selectAll()
                updateUI()
                true
            }
            R.id.item_delete_selected -> {
                showDeleteSelectedConfirmationDialog()
                true
            }
            R.id.item_edit_selected -> {
                val adapter = binding.recyclerView.adapter as ProjectAdapter
                val selectedId = adapter.selectedProjectIds.firstOrNull()
                if (selectedId != null) {
                    val projectToEdit = app.projects.findAll().find { it.id == selectedId }
                    if (projectToEdit != null) {
                        onProjectEditClick(projectToEdit)
                        exitSelectionMode()
                    }
                }
                true
            }
            R.id.item_toggle_view -> {
                isListView = !isListView
                invalidateOptionsMenu()
                loadProjects()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
