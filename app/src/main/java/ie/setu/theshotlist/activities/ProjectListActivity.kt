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
import ie.setu.theshotlist.adapters.ProjectAdapter
import ie.setu.theshotlist.adapters.ProjectListener
import ie.setu.theshotlist.databinding.ActivityProjectListBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.ProjectModel

class ProjectListActivity : AppCompatActivity(), ProjectListener {

    lateinit var app: MainApp
    private lateinit var binding: ActivityProjectListBinding
    private var currentSearchText: String = ""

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
        val launcherIntent = Intent(this, SceneListActivity::class.java)
        launcherIntent.putExtra("project_id", project.id)
        getClickResult.launch(launcherIntent)
    }

    override fun onDeleteProjectClick(project: ProjectModel) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle(R.string.dialog_title_delete_project)
        builder.setMessage(R.string.dialog_message_delete_project)
        builder.setPositiveButton(R.string.dialog_positive_delete) { _, _ ->
            app.projects.delete(project)
            loadProjects()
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
