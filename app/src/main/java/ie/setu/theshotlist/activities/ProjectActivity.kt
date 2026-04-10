package ie.setu.theshotlist.activities

import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ActivityProjectBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.ProjectModel

class ProjectActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProjectBinding
    var project = ProjectModel()
    lateinit var app: MainApp
    var edit = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityProjectBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        app = application as MainApp

        if (intent.hasExtra("project_edit")) {
            edit = true
            project = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra("project_edit", ProjectModel::class.java)!!
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra("project_edit")!!
            }
            binding.projectTitle.setText(project.title)
            binding.projectDescription.setText(project.description)
            binding.btnAdd.setText(R.string.button_updateProject)
            binding.toolbarTitle.text = getString(R.string.title_edit_project)
            binding.toolbarSubtitle.text = project.title
        }

        binding.btnAdd.setOnClickListener {
            project.title = binding.projectTitle.text.toString()
            project.description = binding.projectDescription.text.toString()
            if (project.title.isEmpty()) {
                Snackbar.make(it, R.string.toast_projectTitleEmpty, Snackbar.LENGTH_LONG)
                    .show()
            } else {
                if (edit) {
                    app.projects.update(project.copy())
                } else {
                    app.projects.create(project.copy())
                }
                setResult(RESULT_OK)
                finish()
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_shot, menu) // Reusing shot menu for cancel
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
