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
import ie.setu.theshotlist.adapters.CastAdapter
import ie.setu.theshotlist.adapters.CastListener
import ie.setu.theshotlist.databinding.ActivityCastListBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.CastModel
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.helpers.applyProjectTheme

class CastListActivity : AppCompatActivity(), CastListener {

    lateinit var app: MainApp
    private lateinit var binding: ActivityCastListBinding
    private var project = ProjectModel()
    private var isListView = true
    private var isSelectionMode = false
    private var currentSearchText: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCastListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        app = application as MainApp

        if (intent.hasExtra("project_id")) {
            val projectId = intent.getLongExtra("project_id", 0L)
            project = app.projects.findById(projectId)!!
            applyProjectTheme(this, project)
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        val layoutManager = LinearLayoutManager(this)
        binding.recyclerView.layoutManager = layoutManager
        
        loadCast()
        updateUI()

        binding.fab.setOnClickListener {
            val launcherIntent = Intent(this, CastActivity::class.java)
            launcherIntent.putExtra("project", project)
            getResult.launch(launcherIntent)
        }
    }

    private fun loadCast() {
        val filteredCast = if (currentSearchText.isEmpty()) {
            project.cast
        } else {
            project.cast.filter {
                it.scriptName.lowercase().contains(currentSearchText.lowercase()) ||
                it.realName.lowercase().contains(currentSearchText.lowercase())
            }
        }

        val adapter = binding.recyclerView.adapter as? CastAdapter
        if (adapter == null) {
            binding.recyclerView.adapter = CastAdapter(filteredCast, this, isListView).apply {
                this.isSelectionMode = this@CastListActivity.isSelectionMode
            }
        } else {
            binding.recyclerView.adapter = CastAdapter(filteredCast, this, isListView).apply {
                this.isSelectionMode = this@CastListActivity.isSelectionMode
                adapter.selectedCastIds.forEach { this.selectedCastIds.add(it) }
            }
        }
    }

    private fun updateUI() {
        val adapter = binding.recyclerView.adapter as? CastAdapter
        val count = adapter?.selectedCastIds?.size ?: 0

        if (isSelectionMode) {
            binding.toolbarTitle.text = getString(R.string.label_selected_count, count)
            binding.toolbarSubtitle.visibility = View.GONE
            binding.statBar.visibility = View.GONE
            binding.toolbar.setNavigationIcon(R.drawable.ic_close)
            binding.toolbar.setNavigationOnClickListener { 
                exitSelectionMode()
            }
        } else {
            binding.toolbarTitle.text = getString(R.string.title_activity_cast_list)
            binding.toolbarSubtitle.text = project.title
            binding.toolbarSubtitle.visibility = View.VISIBLE
            binding.statBar.text = getString(R.string.label_cast_count, project.cast.size)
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
        val adapter = binding.recyclerView.adapter as? CastAdapter
        adapter?.clearSelection()
        adapter?.isSelectionMode = false
        updateUI()
        loadCast()
    }

    override fun onCastClick(cast: CastModel) {
        if (isSelectionMode) {
            toggleSelection(cast)
        } else {
            val launcherIntent = Intent(this, CastViewActivity::class.java)
            launcherIntent.putExtra("cast", cast)
            launcherIntent.putExtra("project", project)
            getResult.launch(launcherIntent)
        }
    }

    override fun onCastLongClick(cast: CastModel) {
        if (!isSelectionMode) {
            isSelectionMode = true
        }
        toggleSelection(cast)
    }

    private fun toggleSelection(cast: CastModel) {
        val adapter = binding.recyclerView.adapter as CastAdapter
        adapter.isSelectionMode = true
        adapter.toggleSelection(cast.id)
        updateUI()
    }

    private fun showDeleteSelectedConfirmationDialog() {
        val adapter = binding.recyclerView.adapter as CastAdapter
        val selectedIds = adapter.selectedCastIds.toList()
        
        val builder = AlertDialog.Builder(this)
        builder.setTitle(R.string.dialog_delete_cast_title)
        builder.setMessage(getString(R.string.dialog_delete_cast_message, selectedIds.size))
        builder.setPositiveButton(R.string.dialog_positive_delete) { _, _ ->
            selectedIds.forEach { id ->
                val castToDelete = project.cast.find { it.id == id }
                if (castToDelete != null) {
                    project.cast.remove(castToDelete)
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
            val adapter = binding.recyclerView.adapter as? CastAdapter
            val count = adapter?.selectedCastIds?.size ?: 0
            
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
            menuInflater.inflate(R.menu.menu_cast_list, menu)
            menu.findItem(R.id.item_toggle_view)?.setIcon(
                if (isListView) R.drawable.ic_view_card else R.drawable.ic_view_list
            )

            val searchItem = menu.findItem(R.id.item_search_cast)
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
                    loadCast()
                    return true
                }
            })
        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.item_toggle_view -> {
                isListView = !isListView
                loadCast()
                updateUI()
                true
            }
            R.id.item_select_all -> {
                val adapter = binding.recyclerView.adapter as CastAdapter
                adapter.selectAll()
                updateUI()
                true
            }
            R.id.item_delete_selected -> {
                showDeleteSelectedConfirmationDialog()
                true
            }
            R.id.item_edit_selected -> {
                val adapter = binding.recyclerView.adapter as CastAdapter
                val selectedId = adapter.selectedCastIds.firstOrNull()
                if (selectedId != null) {
                    val castToEdit = project.cast.find { it.id == selectedId }
                    if (castToEdit != null) {
                        val launcherIntent = Intent(this, CastActivity::class.java)
                        launcherIntent.putExtra("cast_edit", castToEdit)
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

    override fun onResume() {
        super.onResume()
        if (intent.hasExtra("project_id")) {
            val projectId = intent.getLongExtra("project_id", 0L)
            project = app.projects.findById(projectId)!!
            if (ie.setu.theshotlist.helpers.isThemeChanged(this, project)) {
                recreate()
            } else {
                loadCast()
                updateUI()
            }
        }
    }

    private val getResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            // onResume handles refresh
        }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
