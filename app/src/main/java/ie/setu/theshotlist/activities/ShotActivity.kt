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
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.chip.Chip
import com.squareup.picasso.Picasso
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ActivityShotBinding
import androidx.core.widget.doOnTextChanged
import ie.setu.theshotlist.helpers.*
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
        app = application as MainApp

        // Retrieve Hierarchy
        if (intent.hasExtra("project")) {
            project = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra("project", ProjectModel::class.java)!!
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra("project")!!
            }
            applyProjectTheme(this, project)
        }

        super.onCreate(savedInstanceState)
        binding = ActivityShotBinding.inflate(layoutInflater)
        setContentView(binding.root)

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

        setupSetupIdDropdown()

        binding.switchInsert.setOnCheckedChangeListener { _, _ ->
            updateToolbarCode()
        }

        binding.shotName.doOnTextChanged { _, _, _, _ ->
            updateToolbarCode()
        }

        binding.shotName.setOnClickListener {
            binding.shotName.showDropDown()
        }

        binding.shotName.setOnItemClickListener { _, _, _, _ ->
            updateToolbarCode()
        }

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

        binding.btnAssignCast.setOnClickListener {
            showCastSelectionDialog()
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

    private fun setupSetupIdDropdown() {
        val options = mutableListOf("Master")
        // Standard Industry Letters
        for (char in SLATE_ALPHABET) {
            options.add(char.toString())
        }
        // Common Special Suffixes
        options.addAll(listOf("PU", "SER", "VFX", "SPL"))

        val adapter = ArrayAdapter(this, R.layout.shot_dropdown_item, options)
        binding.shotName.setAdapter(adapter)
    }

    private fun updateToolbarCode() {
        val baseCode = binding.shotName.text.toString().trim()
        val suffix = if (baseCode == "Master" || baseCode.isEmpty()) "" else baseCode.uppercase()
        val insert = if (binding.switchInsert.isChecked) "i" else ""
        binding.toolbarSubtitle.text = getString(R.string.label_shot_id, scene.number, "${suffix}${insert}")
    }

    private fun showEditMode(isUpdate: Boolean) {
        if (isUpdate) {
            binding.toolbarTitle.setText(R.string.title_edit_shot)
            
            // Detect if it was an insert (handle case-insensitively for safety)
            val isInsert = shot.name.endsWith("i", ignoreCase = true)
            binding.switchInsert.isChecked = isInsert
            
            val baseName = if (isInsert) shot.name.dropLast(1) else shot.name
            val dropdownValue = if (baseName.isEmpty()) "Master" else baseName.uppercase()
            binding.shotName.setText(dropdownValue, false)
            
            updateToolbarCode()
            
            binding.shotDescription.setText(shot.description)
            
            // Map code to full label for Size
            val sizeCodes = resources.getStringArray(R.array.shot_size_codes)
            val sizeLabels = resources.getStringArray(R.array.shot_sizes)
            val sizeIndex = sizeCodes.indexOf(shot.size)
            val sizeDisplay = if (sizeIndex != -1) sizeLabels[sizeIndex] else shot.size
            binding.shotSize.setText(sizeDisplay, false)

            // Map stored uppercase to display Title Case for Movement
            val movementLabels = resources.getStringArray(R.array.shot_movements)
            val movementDisplay = movementLabels.find { it.equals(shot.movement, ignoreCase = true) } ?: shot.movement
            binding.shotMovement.setText(movementDisplay, false)

            updateCastChips()
            binding.btnAdd.setText(R.string.button_updateShot)
            
            if (shot.image != Uri.EMPTY) {
                Picasso.get()
                    .load(shot.image)
                    .placeholder(R.drawable.ic_shot_placeholder)
                    .into(binding.shotImage)
            }
        } else {
            binding.toolbarTitle.setText(R.string.title_new_shot)
            val suggestion = suggestNextSuffix()
            binding.shotName.setText(suggestion, false)
            binding.switchInsert.isChecked = false
            updateToolbarCode()
            
            binding.shotSize.setText("-", false)
            binding.shotMovement.setText("-", false)
            binding.btnAdd.setText(R.string.button_addShot)
        }
    }

    private fun suggestNextSuffix(): String {
        if (scene.shots.isEmpty()) return "Master"
        val lastShot = scene.shots.sortedWith(shotSlateComparator).last()
        return getNextSlateSuffix(lastShot.name)
    }

    private fun showCastSelectionDialog() {
        val castNames = project.cast.map { it.scriptName }.toTypedArray()
        val checkedItems = BooleanArray(project.cast.size) { index ->
            shot.cast.any { it.id == project.cast[index].id }
        }

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.title_assign_cast)
            .setMultiChoiceItems(castNames, checkedItems) { _, which, isChecked ->
                checkedItems[which] = isChecked
            }
            .setPositiveButton("OK") { _, _ ->
                shot.cast.clear()
                for (i in checkedItems.indices) {
                    if (checkedItems[i]) {
                        shot.cast.add(project.cast[i])
                    }
                }
                updateCastChips()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateCastChips() {
        binding.castChips.removeAllViews()
        shot.cast.forEach { castMember ->
            val chip = Chip(this).apply {
                text = castMember.scriptName
                isCheckable = false
                isCloseIconVisible = true
                setOnCloseIconClickListener {
                    shot.cast.remove(castMember)
                    updateCastChips()
                }
            }
            binding.castChips.addView(chip)
        }
    }

    private fun saveShot() {
        val baseSuffix = binding.shotName.text.toString().trim()
        val suffix = if (baseSuffix.equals("Master", ignoreCase = true) || baseSuffix.isEmpty()) "" else baseSuffix.uppercase()
        val insert = if (binding.switchInsert.isChecked) "i" else ""
        
        shot.name = "${suffix}${insert}"
        shot.description = binding.shotDescription.text.toString()
        
        // Map label back to code for Size
        val sizeLabels = resources.getStringArray(R.array.shot_sizes)
        val sizeCodes = resources.getStringArray(R.array.shot_size_codes)
        val selectedSize = binding.shotSize.text.toString()
        val sizeIndex = sizeLabels.indexOf(selectedSize)
        shot.size = if (sizeIndex != -1) sizeCodes[sizeIndex] else selectedSize

        // Map movement back to uppercase
        shot.movement = binding.shotMovement.text.toString().uppercase()

        val isUpdate = intent.hasExtra("shot_edit") || shot.id != 0L
        
        val sceneFromProject = project.scenes.find { it.id == scene.id }!!
        val duplicate = sceneFromProject.shots.find { it.name.equals(shot.name, ignoreCase = true) }
        
        if (duplicate != null && (!isUpdate || duplicate.id != shot.id)) {
            Snackbar.make(binding.root, "Setup ID ${scene.number}${shot.name} already exists!", Snackbar.LENGTH_LONG).show()
            return
        }

        if (isUpdate) {
            val index = sceneFromProject.shots.indexOfFirst { it.id == shot.id }
            if (index != -1) {
                val oldShot = sceneFromProject.shots[index]
                sceneFromProject.shots[index] = shot.copy()
            }
        } else {
            shot.id = System.currentTimeMillis()
            sceneFromProject.shots.add(shot.copy())
        }

        app.projects.update(project)
        setResult(RESULT_OK)
        finish()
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
