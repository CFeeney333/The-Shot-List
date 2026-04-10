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

class SceneListActivity : AppCompatActivity(), SceneListener {

    lateinit var app: MainApp
    private lateinit var binding: ActivitySceneListBinding
    private var currentSearchText: String = ""

    private var projectId: Long = 0L
    private var project = ProjectModel()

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
        val launcherIntent = Intent(this, ShotListActivity::class.java)
        launcherIntent.putExtra("project_id", project.id)
        launcherIntent.putExtra("scene_id", scene.id)
        getClickResult.launch(launcherIntent)
    }

    override fun onDeleteSceneClick(scene: SceneModel) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle(R.string.dialog_title_delete_scene)
        builder.setMessage(R.string.dialog_message_delete_scene)
        builder.setPositiveButton(R.string.dialog_positive_delete) { _, _ ->
            project.scenes.remove(scene)
            app.projects.update(project)
            loadScenes()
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
        binding.projectHeaderStats.text = "$sceneCount SCENES | $shotCount SHOTS"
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
                getResult.launch(launcherIntent)
            }
            R.id.item_delete_project -> {
                showDeleteProjectConfirmationDialog()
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

    private fun showDeleteProjectConfirmationDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle(R.string.dialog_title_delete_project)
        builder.setMessage(R.string.dialog_message_delete_project)
        builder.setPositiveButton(R.string.dialog_positive_delete) { _, _ ->
            app.projects.delete(project)
            finish()
        }
        builder.setNegativeButton(R.string.dialog_negative_cancel, null)
        builder.show()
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
