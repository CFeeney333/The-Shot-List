package ie.setu.theshotlist.activities

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import ie.setu.theshotlist.R
import ie.setu.theshotlist.adapters.ShotAdapter
import ie.setu.theshotlist.adapters.ShotListener
import ie.setu.theshotlist.databinding.ActivitySceneBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.models.SceneModel
import ie.setu.theshotlist.models.ShotModel

class SceneActivity : AppCompatActivity(), ShotListener {

    private lateinit var binding: ActivitySceneBinding
    private lateinit var refreshIntentLauncher: ActivityResultLauncher<Intent>
    var scene = SceneModel()
    var project = ProjectModel()
    lateinit var app: MainApp
    private var isEditing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySceneBinding.inflate(layoutInflater)
        setContentView(binding.root)

        app = application as MainApp

        if (intent.hasExtra("project")) {
            project = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra("project", ProjectModel::class.java)!!
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra("project")!!
            }
        }

        if (intent.hasExtra("scene_edit")) {
            scene = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra("scene_edit", SceneModel::class.java)!!
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra("scene_edit")!!
            }
            showViewMode()
        } else {
            showEditMode(false)
        }

        setSupportActionBar(binding.toolbarAdd)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val layoutManager = LinearLayoutManager(this)
        binding.recyclerViewShots.layoutManager = layoutManager

        binding.btnAdd.setOnClickListener {
            saveScene()
        }

        registerRefreshCallback()
    }

    private fun loadShots() {
        binding.recyclerViewShots.adapter = ShotAdapter(scene.shots, this)
    }

    private fun showViewMode() {
        isEditing = false
        binding.sceneDetailsView.visibility = android.view.View.VISIBLE
        binding.sceneEditForm.visibility = android.view.View.GONE
        
        binding.toolbarTitle.text = "SCENE DETAILS"
        binding.toolbarSubtitle.text = scene.name.uppercase()
        
        binding.viewSceneName.text = scene.name
        binding.viewSceneLocation.text = scene.location
        binding.viewSceneDescription.text = scene.description
        
        loadShots()
        
        invalidateOptionsMenu()
    }

    private fun showEditMode(isUpdate: Boolean) {
        isEditing = true
        binding.sceneDetailsView.visibility = android.view.View.GONE
        binding.sceneEditForm.visibility = android.view.View.VISIBLE
        
        if (isUpdate) {
            binding.toolbarTitle.text = "EDIT SCENE"
            binding.toolbarSubtitle.text = scene.name.uppercase()
            binding.sceneName.setText(scene.name)
            binding.sceneLocation.setText(scene.location)
            binding.sceneDescription.setText(scene.description)
            binding.btnAdd.setText(R.string.button_updateScene)
        } else {
            binding.toolbarTitle.text = "NEW SCENE"
            binding.toolbarSubtitle.text = "FOR ${project.title.uppercase()}"
            binding.btnAdd.setText(R.string.button_addScene)
        }
        invalidateOptionsMenu()
    }

    private fun saveScene() {
        scene.name = binding.sceneName.text.toString()
        scene.location = binding.sceneLocation.text.toString()
        scene.description = binding.sceneDescription.text.toString()

        if (scene.name.isNotEmpty()) {
            val isUpdate = intent.hasExtra("scene_edit") || scene.id != 0L
            
            if (isUpdate) {
                val index = project.scenes.indexOfFirst { it.id == scene.id }
                if (index != -1) {
                    project.scenes[index] = scene.copy(shots = project.scenes[index].shots)
                }
            } else {
                scene.id = System.currentTimeMillis()
                val newScene = scene.copy(shots = mutableListOf())
                project.scenes.add(newScene)
            }
            
            app.projects.update(project)
            setResult(RESULT_OK)
            
            if (intent.hasExtra("scene_edit")) {
                showViewMode()
            } else {
                finish()
            }
        } else {
            Snackbar.make(binding.root, R.string.toast_sceneNameEmpty, Snackbar.LENGTH_LONG).show()
        }
    }

    override fun onShotClick(shot: ShotModel) {
        val launcherIntent = Intent(this, ShotActivity::class.java)
        launcherIntent.putExtra("project", project)
        launcherIntent.putExtra("scene", scene)
        launcherIntent.putExtra("shot_edit", shot)
        refreshIntentLauncher.launch(launcherIntent)
    }

    private fun registerRefreshCallback() {
        refreshIntentLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                // When returning from ShotActivity, the project might have changed
                // We need to re-sync our local project and scene references
                app.projects.findAll().find { it.id == project.id }?.let { updatedProject ->
                    project = updatedProject
                    project.scenes.find { it.id == scene.id }?.let { updatedScene ->
                        scene = updatedScene
                    }
                }
                if (!isEditing) showViewMode()
            }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        if (!isEditing) {
            menuInflater.inflate(R.menu.menu_scene_view, menu)
        } else {
            menuInflater.inflate(R.menu.menu_shot, menu)
        }
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.item_add_shot -> {
                val launcherIntent = Intent(this, ShotActivity::class.java)
                launcherIntent.putExtra("project", project)
                launcherIntent.putExtra("scene", scene)
                refreshIntentLauncher.launch(launcherIntent)
            }
            R.id.item_edit_scene -> {
                showEditMode(true)
            }
            R.id.item_delete_scene -> {
                deleteScene()
            }
            R.id.item_cancel -> {
                if (intent.hasExtra("scene_edit")) showViewMode() else finish()
            }
            android.R.id.home -> {
                finish()
            }
        }
        return super.onOptionsItemSelected(item)
    }

    private fun deleteScene() {
        project.scenes.removeIf { it.id == scene.id }
        app.projects.update(project)
        setResult(RESULT_OK)
        finish()
    }
}
