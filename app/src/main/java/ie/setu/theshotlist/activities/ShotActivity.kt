package ie.setu.theshotlist.activities

import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ActivityShotBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.models.SceneModel
import ie.setu.theshotlist.models.ShotModel

class ShotActivity : AppCompatActivity() {

    private lateinit var binding: ActivityShotBinding
    var shot = ShotModel()
    var scene = SceneModel()
    var project = ProjectModel()
    lateinit var app: MainApp
    private var isEditing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShotBinding.inflate(layoutInflater)
        setContentView(binding.root)

        app = application as MainApp

        // Retrieve Hierarchy
        if (intent.hasExtra("project")) {
            project = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra("project", ProjectModel::class.java)!!
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra("project")!!
            }
        }

        if (intent.hasExtra("scene")) {
            scene = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra("scene", SceneModel::class.java)!!
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra("scene")!!
            }
        }

        // Action Toolbar
        setSupportActionBar(binding.toolbarAdd)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        // Setup Dropdowns
        val shotSizes = resources.getStringArray(R.array.shot_sizes)
        val sizeAdapter = ArrayAdapter(this, R.layout.shot_dropdown_item, shotSizes)
        binding.shotSize.setAdapter(sizeAdapter)

        val shotMovements = resources.getStringArray(R.array.shot_movements)
        val movementAdapter = ArrayAdapter(this, R.layout.shot_dropdown_item, shotMovements)
        binding.shotMovement.setAdapter(movementAdapter)

        if (intent.hasExtra("shot_edit")) {
            shot = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra("shot_edit", ShotModel::class.java)!!
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra("shot_edit")!!
            }
            showViewMode()
        } else {
            showEditMode(false)
        }

        binding.btnAdd.setOnClickListener {
            saveShot()
        }
    }

    private fun showViewMode() {
        isEditing = false
        binding.shotDetailsView.visibility = android.view.View.VISIBLE
        binding.shotEditForm.visibility = android.view.View.GONE
        
        binding.toolbarTitle.text = "SHOT DETAILS"
        binding.toolbarSubtitle.text = shot.name.uppercase()
        
        binding.viewShotName.text = shot.name
        binding.viewShotDescription.text = shot.description
        binding.viewShotSize.text = shot.size
        binding.viewShotMovement.text = shot.movement
        
        invalidateOptionsMenu()
    }

    private fun showEditMode(isUpdate: Boolean) {
        isEditing = true
        binding.shotDetailsView.visibility = android.view.View.GONE
        binding.shotEditForm.visibility = android.view.View.VISIBLE
        
        if (isUpdate) {
            binding.toolbarTitle.text = "EDIT SHOT"
            binding.toolbarSubtitle.text = shot.name.uppercase()
            binding.shotName.setText(shot.name)
            binding.shotDescription.setText(shot.description)
            binding.shotSize.setText(shot.size, false)
            binding.shotMovement.setText(shot.movement, false)
            binding.btnAdd.setText(R.string.button_updateShot)
        } else {
            binding.toolbarTitle.text = "NEW SHOT"
            binding.toolbarSubtitle.text = "FOR ${scene.name.uppercase()}"
            binding.shotSize.setText("-", false)
            binding.shotMovement.setText("-", false)
            binding.btnAdd.setText(R.string.button_addShot)
        }
        invalidateOptionsMenu()
    }

    private fun saveShot() {
        shot.name = binding.shotName.text.toString()
        shot.description = binding.shotDescription.text.toString()
        shot.size = binding.shotSize.text.toString()
        shot.movement = binding.shotMovement.text.toString()

        if (shot.name.isNotEmpty()) {
            val isUpdate = intent.hasExtra("shot_edit") || shot.id != 0L
            
            // 1. Ensure the scene object we are modifying is the actual one from the project
            val sceneFromProject = project.scenes.find { it.id == scene.id } ?: scene

            if (isUpdate) {
                val index = sceneFromProject.shots.indexOfFirst { it.id == shot.id }
                if (index != -1) {
                    sceneFromProject.shots[index] = shot.copy()
                }
            } else {
                shot.id = System.currentTimeMillis()
                sceneFromProject.shots.add(shot.copy())
            }

            // 2. The project is already holding a reference to sceneFromProject, 
            // but we call update to trigger serialization
            app.projects.update(project)

            setResult(RESULT_OK)
            if (intent.hasExtra("shot_edit")) {
                showViewMode()
            } else {
                finish()
            }
        } else {
            Snackbar.make(binding.root, R.string.toast_shotNameEmpty, Snackbar.LENGTH_LONG).show()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        if (!isEditing) {
            menuInflater.inflate(R.menu.menu_shot_view, menu)
        } else {
            menuInflater.inflate(R.menu.menu_shot, menu)
        }
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.item_edit_shot -> {
                showEditMode(true)
            }
            R.id.item_delete_shot -> {
                deleteShot()
            }
            R.id.item_cancel -> {
                if (intent.hasExtra("shot_edit")) showViewMode() else finish()
            }
            android.R.id.home -> {
                finish()
            }
        }
        return super.onOptionsItemSelected(item)
    }

    private fun deleteShot() {
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_title_delete_shot)
            .setMessage(R.string.dialog_message_delete_shot)
            .setPositiveButton(R.string.dialog_positive_delete) { _, _ ->
                // 1. Find the scene in the project using ID
                val sceneFromProject = project.scenes.find { it.id == scene.id }
                
                if (sceneFromProject != null) {
                    // 2. Remove the shot from THAT scene
                    sceneFromProject.shots.removeIf { it.id == shot.id }
                    
                    // 3. Save the project
                    app.projects.update(project)
                }

                setResult(RESULT_OK)
                finish()
            }
            .setNegativeButton(R.string.dialog_negative_cancel, null)
            .show()
    }
}
