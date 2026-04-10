package ie.setu.theshotlist.activities

import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ActivitySceneBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.models.SceneModel

class SceneActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySceneBinding
    var scene = SceneModel()
    var project = ProjectModel()
    lateinit var app: MainApp
    var update = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySceneBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarAdd)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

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
            update = true
            scene = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra("scene_edit", SceneModel::class.java)!!
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra("scene_edit")!!
            }
            binding.sceneName.setText(scene.name)
            binding.sceneDescription.setText(scene.description)
            binding.sceneLocation.setText(scene.location)
            binding.btnAdd.setText(R.string.button_updateScene)
            binding.toolbarSubtitle.text = scene.name
        }

        binding.btnAdd.setOnClickListener {
            scene.name = binding.sceneName.text.toString()
            scene.description = binding.sceneDescription.text.toString()
            scene.location = binding.sceneLocation.text.toString()

            if (scene.name.isNotEmpty()) {
                if (update) {
                    app.projects.update(project)
                } else {
                    project.scenes.add(scene.copy())
                    app.projects.update(project)
                }
                setResult(RESULT_OK)
                finish()
            } else {
                Snackbar.make(it, R.string.toast_sceneNameEmpty, Snackbar.LENGTH_LONG).show()
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_shot, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.item_cancel -> {
                finish()
            }
        }
        return super.onOptionsItemSelected(item)
    }
}
