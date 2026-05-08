package ie.setu.theshotlist.activities

import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.squareup.picasso.Picasso
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ActivityProjectBinding
import ie.setu.theshotlist.helpers.copyImageToInternalStorage
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.ProjectModel

class ProjectActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProjectBinding
    private lateinit var imageIntentLauncher : ActivityResultLauncher<String>
    var project = ProjectModel()
    lateinit var app: MainApp
    private var isEditing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityProjectBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        app = application as MainApp

        if (intent.hasExtra("project_edit")) {
            project = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra("project_edit", ProjectModel::class.java)!!
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra("project_edit")!!
            }
            showEditMode(true)
        } else {
            showEditMode(false)
        }

        binding.btnAdd.setOnClickListener {
            saveProject()
        }

        binding.btnSelectImage.setOnClickListener {
            imageIntentLauncher.launch("image/*")
        }

        binding.btnClearImage.setOnClickListener {
            project.image = Uri.EMPTY
            binding.projectImage.setImageResource(R.drawable.ic_shot_placeholder)
        }

        registerImagePickerCallback()
    }

    private fun registerImagePickerCallback() {
        imageIntentLauncher =
            registerForActivityResult(ActivityResultContracts.GetContent())
            { uri: Uri? ->
                if (uri != null) {
                    project.image = copyImageToInternalStorage(this, uri)
                    Picasso.get()
                        .load(project.image)
                        .placeholder(R.drawable.ic_shot_placeholder)
                        .into(binding.projectImage)
                }
            }
    }

    private fun showEditMode(isUpdate: Boolean) {
        isEditing = true
        binding.projectEditForm.visibility = android.view.View.VISIBLE
        
        if (isUpdate) {
            binding.toolbarTitle.text = "EDIT PROJECT"
            binding.toolbarSubtitle.text = project.title.uppercase()
            binding.projectTitle.setText(project.title)
            binding.projectDescription.setText(project.description)
            binding.btnAdd.setText(R.string.button_updateProject)
            if (project.image != Uri.EMPTY) {
                Picasso.get()
                    .load(project.image)
                    .placeholder(R.drawable.ic_shot_placeholder)
                    .into(binding.projectImage)
            }
        } else {
            binding.toolbarTitle.text = "NEW PROJECT"
            binding.toolbarSubtitle.text = "PRODUCTION SLATE"
            binding.btnAdd.setText(R.string.button_addProject)
        }
        invalidateOptionsMenu()
    }

    private fun saveProject() {
        project.title = binding.projectTitle.text.toString()
        project.description = binding.projectDescription.text.toString()
        project.lastOpened = System.currentTimeMillis()

        if (project.title.isNotEmpty()) {
            if (intent.hasExtra("project_edit")) {
                app.projects.update(project.copy())
            } else {
                app.projects.create(project.copy())
            }
            setResult(RESULT_OK)
            finish()
        } else {
            Snackbar.make(binding.root, R.string.toast_projectTitleEmpty, Snackbar.LENGTH_LONG).show()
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

    private fun deleteProject() {
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_title_delete_project)
            .setMessage(R.string.dialog_message_delete_project)
            .setPositiveButton(R.string.dialog_positive_delete) { _, _ ->
                app.projects.delete(project)
                setResult(RESULT_OK)
                finish()
            }
            .setNegativeButton(R.string.dialog_negative_cancel, null)
            .show()
    }
}
