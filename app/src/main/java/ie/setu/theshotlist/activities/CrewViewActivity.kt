package ie.setu.theshotlist.activities

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ActivityCrewViewBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.CrewModel
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.helpers.applyProjectTheme

class CrewViewActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCrewViewBinding
    private var crew = CrewModel()
    private var project = ProjectModel()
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
        binding = ActivityCrewViewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (intent.hasExtra("crew")) {
            crew = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra("crew", CrewModel::class.java)!!
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra("crew")!!
            }
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        renderCrew()

        binding.fabEdit.setOnClickListener {
            val launcherIntent = Intent(this, CrewActivity::class.java)
            launcherIntent.putExtra("crew_edit", crew)
            launcherIntent.putExtra("project", project)
            getEditResult.launch(launcherIntent)
        }
    }

    private fun renderCrew() {
        binding.crewName.text = crew.name
        binding.crewRole.text = crew.role
        binding.crewPhone.text = if (crew.phone.isEmpty()) getString(R.string.label_not_provided) else crew.phone
        binding.crewEmail.text = if (crew.email.isEmpty()) getString(R.string.label_not_provided) else crew.email
    }

    private val getEditResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == RESULT_OK) {
                project = app.projects.findById(project.id)!!
                crew = project.crew.find { it.id == crew.id }!!
                renderCrew()
                setResult(RESULT_OK)
            }
        }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
