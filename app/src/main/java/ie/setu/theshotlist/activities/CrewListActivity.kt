package ie.setu.theshotlist.activities

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import ie.setu.theshotlist.R
import ie.setu.theshotlist.adapters.CrewAdapter
import ie.setu.theshotlist.adapters.CrewListener
import ie.setu.theshotlist.databinding.ActivityCrewListBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.CrewModel
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.helpers.applyProjectTheme

class CrewListActivity : AppCompatActivity(), CrewListener {

    lateinit var app: MainApp
    private lateinit var binding: ActivityCrewListBinding
    private var project = ProjectModel()
    private var isSelectionMode = false
    private var currentSearchText: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        app = application as MainApp

        if (intent.hasExtra("project_id")) {
            val projectId = intent.getLongExtra("project_id", 0L)
            project = app.projects.findById(projectId)!!
            applyProjectTheme(this, project)
        }

        super.onCreate(savedInstanceState)
        binding = ActivityCrewListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        val layoutManager = LinearLayoutManager(this)
        binding.recyclerView.layoutManager = layoutManager
        
        loadCrew()
        updateUI()

        binding.fab.setOnClickListener {
            val launcherIntent = Intent(this, CrewActivity::class.java)
            launcherIntent.putExtra("project", project)
            getResult.launch(launcherIntent)
        }
    }

    private fun loadCrew() {
        val filteredCrew = if (currentSearchText.isEmpty()) {
            project.crew
        } else {
            project.crew.filter {
                it.name.lowercase().contains(currentSearchText.lowercase()) ||
                it.role.lowercase().contains(currentSearchText.lowercase())
            }
        }
        
        val adapter = binding.recyclerView.adapter as? CrewAdapter
        if (adapter == null) {
            binding.recyclerView.adapter = CrewAdapter(filteredCrew, this).apply {
                this.isSelectionMode = this@CrewListActivity.isSelectionMode
            }
        } else {
            binding.recyclerView.adapter = CrewAdapter(filteredCrew, this).apply {
                this.isSelectionMode = this@CrewListActivity.isSelectionMode
                adapter.selectedCrewIds.forEach { this.selectedCrewIds.add(it) }
            }
        }
    }

    private fun updateUI() {
        val adapter = binding.recyclerView.adapter as? CrewAdapter
        val count = adapter?.selectedCrewIds?.size ?: 0

        if (isSelectionMode) {
            binding.toolbarTitle.text = getString(R.string.label_selected_count, count)
            binding.toolbarSubtitle.visibility = View.GONE
            binding.statBar.visibility = View.GONE
            binding.toolbar.setNavigationIcon(R.drawable.ic_close)
            binding.toolbar.setNavigationOnClickListener { 
                exitSelectionMode()
            }
        } else {
            binding.toolbarTitle.text = getString(R.string.title_activity_crew_list)
            binding.toolbarSubtitle.text = project.title
            binding.toolbarSubtitle.visibility = View.VISIBLE
            binding.statBar.text = getString(R.string.label_crew_count, project.crew.size)
            binding.statBar.visibility = View.VISIBLE
            binding.toolbar.setNavigationIcon(R.drawable.ic_back)
            binding.toolbar.setNavigationOnClickListener { 
                finish()
            }
        }
        
        invalidateOptionsMenu()
    }

    private fun exitSelectionMode() {
        isSelectionMode = false
        val adapter = binding.recyclerView.adapter as? CrewAdapter
        adapter?.clearSelection()
        adapter?.isSelectionMode = false
        updateUI()
        loadCrew()
    }

    override fun onCrewClick(crew: CrewModel) {
        if (isSelectionMode) {
            toggleSelection(crew)
        } else {
            val launcherIntent = Intent(this, CrewViewActivity::class.java)
            launcherIntent.putExtra("crew", crew)
            launcherIntent.putExtra("project", project)
            getResult.launch(launcherIntent)
        }
    }

    override fun onCrewLongClick(crew: CrewModel) {
        if (!isSelectionMode) {
            isSelectionMode = true
        }
        toggleSelection(crew)
    }

    private fun toggleSelection(crew: CrewModel) {
        val adapter = binding.recyclerView.adapter as CrewAdapter
        adapter.isSelectionMode = true
        adapter.toggleSelection(crew.id)
        updateUI()
    }

    private fun showDeleteSelectedConfirmationDialog() {
        val adapter = binding.recyclerView.adapter as CrewAdapter
        val selectedIds = adapter.selectedCrewIds.toList()
        
        val builder = AlertDialog.Builder(this)
        builder.setTitle(R.string.dialog_delete_crew_title)
        builder.setMessage(getString(R.string.dialog_delete_crew_message, selectedIds.size))
        builder.setPositiveButton(R.string.dialog_positive_delete) { _, _ ->
            selectedIds.forEach { id ->
                val crewToDelete = project.crew.find { it.id == id }
                if (crewToDelete != null) {
                    project.crew.remove(crewToDelete)
                }
            }
            app.projects.update(project)
            exitSelectionMode()
        }
        builder.setNegativeButton(R.string.dialog_negative_cancel, null)
        builder.show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        if (isSelectionMode) {
            menuInflater.inflate(R.menu.menu_project_selection, menu)
            val adapter = binding.recyclerView.adapter as? CrewAdapter
            val count = adapter?.selectedCrewIds?.size ?: 0
            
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
            menuInflater.inflate(R.menu.menu_crew_list, menu)

            val searchItem = menu.findItem(R.id.item_search_crew)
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
                    loadCrew()
                    return true
                }
            })
        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.item_select_all -> {
                val adapter = binding.recyclerView.adapter as CrewAdapter
                adapter.selectAll()
                updateUI()
                true
            }
            R.id.item_delete_selected -> {
                showDeleteSelectedConfirmationDialog()
                true
            }
            R.id.item_edit_selected -> {
                val adapter = binding.recyclerView.adapter as CrewAdapter
                val selectedId = adapter.selectedCrewIds.firstOrNull()
                if (selectedId != null) {
                    val crewToEdit = project.crew.find { it.id == selectedId }
                    if (crewToEdit != null) {
                        val launcherIntent = Intent(this, CrewActivity::class.java)
                        launcherIntent.putExtra("crew_edit", crewToEdit)
                        launcherIntent.putExtra("project", project)
                        getResult.launch(launcherIntent)
                        exitSelectionMode()
                    }
                }
                true
            }
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private val getResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == RESULT_OK) {
                project = app.projects.findById(project.id)!!
                loadCrew()
                updateUI()
            }
        }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
