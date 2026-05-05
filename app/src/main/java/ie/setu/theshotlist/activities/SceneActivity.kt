package ie.setu.theshotlist.activities

import android.content.Intent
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
import ie.setu.theshotlist.databinding.ActivitySceneBinding
import ie.setu.theshotlist.helpers.copyImageToInternalStorage
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.LocationModel
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.models.SceneModel

class SceneActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySceneBinding
    private lateinit var imageIntentLauncher : ActivityResultLauncher<String>
    var scene = SceneModel()
    var project = ProjectModel()
    lateinit var app: MainApp
    private lateinit var locationAdapter: ArrayAdapter<String>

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
            showEditMode(true)
        } else {
            showEditMode(false)
        }

        setSupportActionBar(binding.toolbarAdd)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Setup Dropdowns
        val settings = resources.getStringArray(R.array.scene_times)
        val settingAdapter = ArrayAdapter(this, R.layout.shot_dropdown_item, settings)
        binding.sceneTime.setAdapter(settingAdapter)

        val timesOfDay = resources.getStringArray(R.array.scene_times_of_day)
        val timeOfDayAdapter = ArrayAdapter(this, R.layout.shot_dropdown_item, timesOfDay)
        binding.sceneTimeOfDay.setAdapter(timeOfDayAdapter)

        // Setup Location Dropdown (Select Only)
        setupLocationDropdown()

        binding.btnAddLocation.setOnClickListener {
            val launcherIntent = Intent(this, LocationActivity::class.java)
            launcherIntent.putExtra("project_id", project.id)
            locationLauncher.launch(launcherIntent)
        }

        binding.btnAdd.setOnClickListener {
            saveScene()
        }

        binding.btnSelectImage.setOnClickListener {
            imageIntentLauncher.launch("image/*")
        }

        binding.btnClearImage.setOnClickListener {
            scene.image = Uri.EMPTY
            binding.sceneImage.setImageResource(R.drawable.ic_shot_placeholder)
        }

        registerImagePickerCallback()
    }

    private fun registerImagePickerCallback() {
        imageIntentLauncher =
            registerForActivityResult(ActivityResultContracts.GetContent())
            { uri: Uri? ->
                if (uri != null) {
                    scene.image = copyImageToInternalStorage(this, uri)
                    Picasso.get()
                        .load(scene.image)
                        .placeholder(R.drawable.ic_shot_placeholder)
                        .into(binding.sceneImage)
                }
            }
    }

    private fun setupLocationDropdown(selectedName: String? = null) {
        val locations = project.locations
            .map { it.name.uppercase() }
            .distinct()
            .sorted()
        locationAdapter = ArrayAdapter(this, R.layout.shot_dropdown_item, locations)
        binding.sceneLocation.setAdapter(locationAdapter)
        
        if (selectedName != null) {
            binding.sceneLocation.setText(selectedName.uppercase(), false)
        }
    }

    private val locationLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == RESULT_OK) {
                // Refresh project data to get new location
                project = app.projects.findById(project.id) ?: ProjectModel()
                val latestLocation = project.locations.lastOrNull()
                setupLocationDropdown(latestLocation?.name)
            }
        }

    private fun showEditMode(isUpdate: Boolean) {
        if (isUpdate) {
            binding.toolbarTitle.setText(R.string.title_edit_scene)
            binding.toolbarSubtitle.text = getString(R.string.label_scene_num, scene.number.toString())
            binding.sceneNumber.setText(scene.number.toString())
            binding.sceneLocation.setText(scene.location.name)
            binding.sceneTime.setText(scene.environment, false)
            binding.sceneTimeOfDay.setText(scene.timeOfDay, false)
            binding.sceneDescription.setText(scene.description)
            binding.btnAdd.setText(R.string.button_updateScene)
            if (scene.image != Uri.EMPTY) {
                Picasso.get()
                    .load(scene.image)
                    .placeholder(R.drawable.ic_shot_placeholder)
                    .into(binding.sceneImage)
            }
        } else {
            binding.toolbarTitle.setText(R.string.title_new_scene)
            binding.toolbarSubtitle.text = getString(R.string.title_for, project.title.uppercase())
            binding.btnAdd.setText(R.string.button_addScene)
        }
    }

    private fun saveScene() {
        val numStr = binding.sceneNumber.text.toString()
        val manualNumber = if (numStr.isNotEmpty()) numStr.toIntOrNull() ?: 0 else 0
        
        val locationName = binding.sceneLocation.text.toString()
        val existingLocation = project.locations.find { it.name.equals(locationName, ignoreCase = true) }
        
        if (existingLocation != null) {
            scene.location = existingLocation
        } else {
            scene.location = LocationModel(name = locationName)
            if (locationName.isNotEmpty()) {
                project.locations.add(scene.location)
            }
        }

        scene.environment = binding.sceneTime.text.toString()
        scene.timeOfDay = binding.sceneTimeOfDay.text.toString()
        scene.description = binding.sceneDescription.text.toString()

        if (scene.location.name.isEmpty()) {
            Snackbar.make(binding.root, R.string.toast_sceneLocationEmpty, Snackbar.LENGTH_LONG).show()
            return
        }

        if (scene.environment.isEmpty()) {
            Snackbar.make(binding.root, R.string.toast_sceneEnvironmentEmpty, Snackbar.LENGTH_LONG).show()
            return
        }

        if (scene.timeOfDay.isEmpty()) {
            Snackbar.make(binding.root, R.string.toast_sceneTimeOfDayEmpty, Snackbar.LENGTH_LONG).show()
            return
        }

        val isUpdate = intent.hasExtra("scene_edit") || scene.id != 0L
        
        if (isUpdate) {
            val index = project.scenes.indexOfFirst { it.id == scene.id }
            if (index != -1) {
                val oldScene = project.scenes[index]
                if (manualNumber != 0 && manualNumber != oldScene.number) {
                    // Number changed manually, re-insert
                    project.scenes.removeAt(index)
                    insertAndShift(manualNumber, scene.copy(shots = oldScene.shots))
                } else {
                    project.scenes[index] = scene.copy(shots = oldScene.shots)
                }
            }
        } else {
            scene.id = System.currentTimeMillis()
            val newScene = scene.copy(shots = mutableListOf())
            if (manualNumber != 0) {
                insertAndShift(manualNumber, newScene)
            } else {
                newScene.number = project.scenes.size + 1
                project.scenes.add(newScene)
            }
        }
        
        // Final sync of numbers just in case
        recalculateNumbers()
        
        app.projects.update(project)
        setResult(RESULT_OK)
        finish()
    }

    private fun insertAndShift(targetNumber: Int, newScene: SceneModel) {
        val targetIndex = (targetNumber - 1).coerceIn(0, project.scenes.size)
        project.scenes.add(targetIndex, newScene)
    }

    private fun recalculateNumbers() {
        project.scenes.forEachIndexed { index, s ->
            s.number = index + 1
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
