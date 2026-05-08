package ie.setu.theshotlist.activities

import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ActivityCrewBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.CrewModel
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.helpers.applyProjectTheme

class CrewActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCrewBinding
    var crew = CrewModel()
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
        binding = ActivityCrewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarAdd)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        if (intent.hasExtra("crew_edit")) {
            crew = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra("crew_edit", CrewModel::class.java)!!
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra("crew_edit")!!
            }
            showEditMode(true)
        } else {
            showEditMode(false)
        }

        binding.btnAdd.setOnClickListener {
            saveCrew()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_shot, menu)
        return super.onCreateOptionsMenu(menu)
    }

    private fun showEditMode(isUpdate: Boolean) {
        if (isUpdate) {
            binding.toolbarTitle.setText(R.string.title_edit_crew)
            binding.crewName.setText(crew.name)
            binding.crewRole.setText(crew.role)
            binding.crewPhone.setText(crew.phone)
            binding.crewEmail.setText(crew.email)
            binding.btnAdd.setText(R.string.button_updateCrew)
        } else {
            binding.toolbarTitle.setText(R.string.title_new_crew)
            binding.btnAdd.setText(R.string.button_addCrew)
        }
    }

    private fun saveCrew() {
        crew.name = binding.crewName.text.toString().trim()
        crew.role = binding.crewRole.text.toString().trim()
        crew.phone = binding.crewPhone.text.toString().trim()
        crew.email = binding.crewEmail.text.toString().trim()

        if (crew.name.isEmpty()) {
            Snackbar.make(binding.root, "Please enter a Name", Snackbar.LENGTH_LONG).show()
            return
        }

        val isUpdate = intent.hasExtra("crew_edit")
        
        if (isUpdate) {
            val index = project.crew.indexOfFirst { it.id == crew.id }
            if (index != -1) {
                project.crew[index] = crew.copy()
            }
        } else {
            crew.id = System.currentTimeMillis()
            project.crew.add(crew.copy())
        }

        app.projects.update(project)
        setResult(RESULT_OK)
        finish()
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
