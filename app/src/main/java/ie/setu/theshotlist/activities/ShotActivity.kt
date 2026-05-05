package ie.setu.theshotlist.activities

import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.squareup.picasso.Picasso
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ActivityShotBinding
import ie.setu.theshotlist.helpers.copyImageToInternalStorage
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.models.SceneModel
import ie.setu.theshotlist.models.ShotModel

class ShotActivity : AppCompatActivity() {

    private lateinit var binding: ActivityShotBinding
    private lateinit var imageIntentLauncher : ActivityResultLauncher<String>
    var shot = ShotModel()
    var scene = SceneModel()
    var project = ProjectModel()
    lateinit var app: MainApp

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
            showEditMode(true)
        } else {
            showEditMode(false)
        }

        binding.btnAdd.setOnClickListener {
            saveShot()
        }

        binding.btnSelectImage.setOnClickListener {
            imageIntentLauncher.launch("image/*")
        }

        binding.btnClearImage.setOnClickListener {
            shot.image = Uri.EMPTY
            binding.shotImage.setImageResource(R.drawable.ic_shot_placeholder)
        }

        registerImagePickerCallback()
    }

    private fun registerImagePickerCallback() {
        imageIntentLauncher =
            registerForActivityResult(ActivityResultContracts.GetContent())
            { uri: Uri? ->
                if (uri != null) {
                    shot.image = copyImageToInternalStorage(this, uri)
                    Picasso.get()
                        .load(shot.image)
                        .placeholder(R.drawable.ic_shot_placeholder)
                        .into(binding.shotImage)
                }
            }
    }

    private fun showEditMode(isUpdate: Boolean) {
        if (isUpdate) {
            binding.toolbarTitle.setText(R.string.title_edit_shot)
            binding.toolbarSubtitle.text = shot.name.uppercase()
            binding.shotName.setText(shot.name)
            binding.shotDescription.setText(shot.description)
            binding.shotSize.setText(shot.size, false)
            binding.shotMovement.setText(shot.movement, false)
            binding.btnAdd.setText(R.string.button_updateShot)
            if (shot.image != Uri.EMPTY) {
                Picasso.get()
                    .load(shot.image)
                    .placeholder(R.drawable.ic_shot_placeholder)
                    .into(binding.shotImage)
            }
        } else {
            binding.toolbarTitle.setText(R.string.title_new_shot)
            val contextText = "SCENE #${scene.number}"
            binding.toolbarSubtitle.text = getString(R.string.title_for, contextText.uppercase())
            binding.shotSize.setText("-", false)
            binding.shotMovement.setText("-", false)
            binding.btnAdd.setText(R.string.button_addShot)
        }
    }

    private fun saveShot() {
        shot.name = binding.shotName.text.toString()
        shot.description = binding.shotDescription.text.toString()
        shot.size = binding.shotSize.text.toString()
        shot.movement = binding.shotMovement.text.toString()

        if (shot.name.isNotEmpty()) {
            val isUpdate = intent.hasExtra("shot_edit") || shot.id != 0L
            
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

            app.projects.update(project)

            setResult(RESULT_OK)
            finish()
        } else {
            Snackbar.make(binding.root, R.string.toast_shotNameEmpty, Snackbar.LENGTH_LONG).show()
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
            android.R.id.home -> {
                finish()
            }
        }
        return super.onOptionsItemSelected(item)
    }
}
