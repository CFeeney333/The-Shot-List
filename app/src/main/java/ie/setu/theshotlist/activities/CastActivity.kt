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
import com.squareup.picasso.Picasso
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ActivityCastBinding
import ie.setu.theshotlist.helpers.copyImageToInternalStorage
import ie.setu.theshotlist.helpers.applyProjectTheme
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.CastModel
import ie.setu.theshotlist.models.ProjectModel

class CastActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCastBinding
    private lateinit var imageIntentLauncher : ActivityResultLauncher<String>
    var cast = CastModel()
    var project = ProjectModel()
    lateinit var app: MainApp

    override fun onCreate(savedInstanceState: Bundle?) {
        app = application as MainApp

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
        binding = ActivityCastBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarAdd)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        val genders = resources.getStringArray(R.array.gender_options)
        val genderAdapter = ArrayAdapter(this, R.layout.shot_dropdown_item, genders)
        binding.castGender.setAdapter(genderAdapter)

        if (intent.hasExtra("cast_edit")) {
            cast = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra("cast_edit", CastModel::class.java)!!
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra("cast_edit")!!
            }
            showEditMode(true)
        } else {
            showEditMode(false)
        }

        binding.btnAdd.setOnClickListener {
            saveCast()
        }

        binding.btnSelectImage.setOnClickListener {
            imageIntentLauncher.launch("image/*")
        }

        binding.btnClearImage.setOnClickListener {
            cast.image = Uri.EMPTY
            binding.castImage.setImageResource(R.drawable.ic_shot_placeholder)
        }

        registerImagePickerCallback()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_shot, menu)
        return super.onCreateOptionsMenu(menu)
    }

    private fun showEditMode(isUpdate: Boolean) {
        if (isUpdate) {
            binding.toolbarTitle.setText(R.string.title_edit_cast)
            binding.scriptName.setText(cast.scriptName)
            binding.realName.setText(cast.realName)
            binding.castAge.setText(cast.age.toString())
            binding.castGender.setText(cast.gender, false)
            binding.castHeight.setText(cast.heightCm.toString())
            binding.castPhone.setText(cast.phone)
            binding.castEmail.setText(cast.email)
            binding.btnAdd.setText(R.string.button_updateCast)

            if (cast.image != Uri.EMPTY) {
                Picasso.get()
                    .load(cast.image)
                    .placeholder(R.drawable.ic_shot_placeholder)
                    .into(binding.castImage)
            }
        } else {
            binding.toolbarTitle.setText(R.string.title_new_cast)
            binding.btnAdd.setText(R.string.button_addCast)
        }
    }

    private fun saveCast() {
        cast.scriptName = binding.scriptName.text.toString().trim()
        cast.realName = binding.realName.text.toString().trim()
        cast.age = binding.castAge.text.toString().toIntOrNull() ?: 0
        cast.gender = binding.castGender.text.toString().trim()
        cast.heightCm = binding.castHeight.text.toString().toIntOrNull() ?: 0
        cast.phone = binding.castPhone.text.toString().trim()
        cast.email = binding.castEmail.text.toString().trim()

        if (cast.scriptName.isEmpty()) {
            com.google.android.material.snackbar.Snackbar.make(binding.root, "Please enter a Script Name", com.google.android.material.snackbar.Snackbar.LENGTH_LONG).show()
            return
        }

        val isUpdate = intent.hasExtra("cast_edit")
        
        if (isUpdate) {
            val index = project.cast.indexOfFirst { it.id == cast.id }
            if (index != -1) {
                project.cast[index] = cast.copy()
            }
            ie.setu.theshotlist.helpers.syncCastUpdates(project, cast)
        } else {
            cast.id = System.currentTimeMillis()
            project.cast.add(cast.copy())
        }

        app.projects.update(project)
        setResult(RESULT_OK)
        finish()
    }

    private fun registerImagePickerCallback() {
        imageIntentLauncher =
            registerForActivityResult(ActivityResultContracts.GetContent())
            { uri: Uri? ->
                if (uri != null) {
                    cast.image = copyImageToInternalStorage(this, uri)
                    Picasso.get()
                        .load(cast.image)
                        .placeholder(R.drawable.ic_shot_placeholder)
                        .into(binding.castImage)
                }
            }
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
